package org.vedruna.futurjob.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.InvalidOperationException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;
import org.vedruna.futurjob.persistance.model.OfferEntity;
import org.vedruna.futurjob.persistance.model.RolEntity;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.persistance.repository.ApplicationRepository;
import org.vedruna.futurjob.persistance.repository.OfferRepository;
import org.vedruna.futurjob.persistance.repository.StudentProfileRepository;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceImplTest {

  @Mock private ApplicationRepository repository;

  @Mock private OfferRepository offerRepository;

  @Mock private StudentProfileRepository studentProfileRepository;

  @InjectMocks private ApplicationServiceImpl service;

  private void stubRelations() {
    when(offerRepository.findById(1)).thenReturn(Optional.of(new OfferEntity()));
    when(studentProfileRepository.findById(2)).thenReturn(Optional.of(new StudentProfileEntity()));
  }

  private ApplicationEntity filled() {
    ApplicationEntity entity = new ApplicationEntity();
    entity.setApplicationDate(LocalDate.of(2026, 2, 1));
    entity.setStatus("PENDIENTE");
    entity.setMessage("Me interesa mucho esta oferta");
    return entity;
  }

  @Test
  void getAll_returnsAllEntities() {
    List<ApplicationEntity> expected = List.of(new ApplicationEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllApplications());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    ApplicationEntity entity = new ApplicationEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getApplicationById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getApplicationById(99));
  }

  @Test
  void create_assignsRelationsAndSaves() {
    ApplicationEntity entity = filled();
    stubRelations();
    when(repository.save(entity)).thenReturn(entity);

    ApplicationEntity result = service.createApplication(entity, 1, 2);

    assertSame(entity, result);
    assertNotNull(entity.getOffer());
    assertNotNull(entity.getStudent());
    verify(repository).save(entity);
  }

  @Test
  void create_throwsWhenAlreadyExists() {
    ApplicationEntity other = new ApplicationEntity();
    other.setApplicationId(99);
    when(repository.findByOfferOfferIdAndStudentStudentProfileId(1, 2))
        .thenReturn(Optional.of(other));

    assertThrows(DuplicateResourceException.class, () -> service.createApplication(filled(), 1, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenOfferDoesNotExist() {
    when(offerRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.createApplication(filled(), 1, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenStudentProfileDoesNotExist() {
    when(offerRepository.findById(1)).thenReturn(Optional.of(new OfferEntity()));
    when(studentProfileRepository.findById(2)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.createApplication(filled(), 1, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsAndRelationsIntoExistingEntity() {
    ApplicationEntity existing = new ApplicationEntity();
    existing.setApplicationId(10);
    ApplicationEntity incoming = filled();
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(repository.findByOfferOfferIdAndStudentStudentProfileId(1, 2))
        .thenReturn(Optional.of(existing));
    stubRelations();
    when(repository.save(existing)).thenReturn(existing);

    ApplicationEntity result = service.updateApplication(10, incoming, 1, 2);

    assertSame(existing, result);
    assertEquals(LocalDate.of(2026, 2, 1), existing.getApplicationDate());
    assertEquals("PENDIENTE", existing.getStatus());
    assertEquals("Me interesa mucho esta oferta", existing.getMessage());
    assertNotNull(existing.getOffer());
    assertNotNull(existing.getStudent());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class, () -> service.updateApplication(99, filled(), 1, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenAnotherEntityAlreadyExists() {
    ApplicationEntity existing = new ApplicationEntity();
    existing.setApplicationId(10);
    ApplicationEntity other = new ApplicationEntity();
    other.setApplicationId(99);
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(repository.findByOfferOfferIdAndStudentStudentProfileId(1, 2))
        .thenReturn(Optional.of(other));

    assertThrows(
        DuplicateResourceException.class, () -> service.updateApplication(10, filled(), 1, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    ApplicationEntity entity = new ApplicationEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteApplication(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteApplication(99));
    verify(repository, never()).delete(any());
  }

  // ----------------------- Lógica de negocio: postularse -----------------------

  private UserEntity user(Integer id, String roleName) {
    RolEntity rol = new RolEntity();
    rol.setRolName(roleName);
    UserEntity user = new UserEntity();
    user.setUserId(id);
    user.setUsername("user" + id);
    user.setUserRol(rol);
    return user;
  }

  private OfferEntity offer(String status, String moderation, Integer ownerUserId) {
    UserEntity owner = new UserEntity();
    owner.setUserId(ownerUserId);
    CompanyProfileEntity company = new CompanyProfileEntity();
    company.setUser(owner);
    OfferEntity offer = new OfferEntity();
    offer.setOfferId(1);
    offer.setStatus(status);
    offer.setModerationStatus(moderation);
    offer.setCompany(company);
    return offer;
  }

  private StudentProfileEntity student(Integer id) {
    StudentProfileEntity student = new StudentProfileEntity();
    student.setStudentProfileId(id);
    return student;
  }

  @Test
  void applyToOffer_createsPendingApplicationForTheLoggedStudent() {
    UserEntity user = user(10, "USER");
    OfferEntity offer = offer("ABIERTA", "APROBADA", 99);
    StudentProfileEntity student = student(2);
    when(studentProfileRepository.findByUserUserId(10)).thenReturn(Optional.of(student));
    when(offerRepository.findById(1)).thenReturn(Optional.of(offer));
    when(repository.findByOfferOfferIdAndStudentStudentProfileId(1, 2))
        .thenReturn(Optional.empty());
    when(repository.save(any(ApplicationEntity.class))).thenAnswer(inv -> inv.getArgument(0));

    ApplicationEntity result = service.applyToOffer(user, 1, "Hola, me interesa");

    assertEquals("PENDIENTE", result.getStatus());
    assertEquals(LocalDate.now(), result.getApplicationDate());
    assertEquals("Hola, me interesa", result.getMessage());
    assertSame(offer, result.getOffer());
    assertSame(student, result.getStudent());
  }

  @Test
  void applyToOffer_throwsWhenUserHasNoStudentProfile() {
    when(studentProfileRepository.findByUserUserId(10)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class, () -> service.applyToOffer(user(10, "USER"), 1, "msg"));

    verify(repository, never()).save(any());
  }

  @Test
  void applyToOffer_throwsWhenOfferNotFound() {
    when(studentProfileRepository.findByUserUserId(10)).thenReturn(Optional.of(student(2)));
    when(offerRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class, () -> service.applyToOffer(user(10, "USER"), 1, "msg"));
  }

  @Test
  void applyToOffer_throwsWhenOfferIsNotOpen() {
    when(studentProfileRepository.findByUserUserId(10)).thenReturn(Optional.of(student(2)));
    when(offerRepository.findById(1)).thenReturn(Optional.of(offer("CERRADA", "APROBADA", 99)));

    assertThrows(
        InvalidOperationException.class, () -> service.applyToOffer(user(10, "USER"), 1, "msg"));

    verify(repository, never()).save(any());
  }

  @Test
  void applyToOffer_throwsWhenOfferIsNotApproved() {
    when(studentProfileRepository.findByUserUserId(10)).thenReturn(Optional.of(student(2)));
    when(offerRepository.findById(1)).thenReturn(Optional.of(offer("ABIERTA", "PENDIENTE", 99)));

    assertThrows(
        InvalidOperationException.class, () -> service.applyToOffer(user(10, "USER"), 1, "msg"));
  }

  @Test
  void applyToOffer_throwsWhenAlreadyApplied() {
    when(studentProfileRepository.findByUserUserId(10)).thenReturn(Optional.of(student(2)));
    when(offerRepository.findById(1)).thenReturn(Optional.of(offer("ABIERTA", "APROBADA", 99)));
    ApplicationEntity existing = new ApplicationEntity();
    existing.setApplicationId(5);
    when(repository.findByOfferOfferIdAndStudentStudentProfileId(1, 2))
        .thenReturn(Optional.of(existing));

    assertThrows(
        DuplicateResourceException.class, () -> service.applyToOffer(user(10, "USER"), 1, "msg"));

    verify(repository, never()).save(any());
  }

  // ------------------- Lógica de negocio: responder una solicitud -------------------

  private ApplicationEntity pendingApplicationOwnedBy(Integer ownerUserId) {
    ApplicationEntity application = new ApplicationEntity();
    application.setApplicationId(7);
    application.setStatus("PENDIENTE");
    application.setOffer(offer("ABIERTA", "APROBADA", ownerUserId));
    return application;
  }

  @Test
  void respondToApplication_ownerCompanyCanAccept() {
    ApplicationEntity application = pendingApplicationOwnedBy(50);
    when(repository.findById(7)).thenReturn(Optional.of(application));
    when(repository.save(application)).thenReturn(application);

    ApplicationEntity result = service.respondToApplication(user(50, "COMPANY"), 7, "ACEPTADA");

    assertEquals("ACEPTADA", result.getStatus());
  }

  @Test
  void respondToApplication_adminCanRejectAnyApplication() {
    ApplicationEntity application = pendingApplicationOwnedBy(50);
    when(repository.findById(7)).thenReturn(Optional.of(application));
    when(repository.save(application)).thenReturn(application);

    ApplicationEntity result = service.respondToApplication(user(1, "ADMIN"), 7, "RECHAZADA");

    assertEquals("RECHAZADA", result.getStatus());
  }

  @Test
  void respondToApplication_throwsWhenUserIsNotTheOwner() {
    when(repository.findById(7)).thenReturn(Optional.of(pendingApplicationOwnedBy(50)));

    assertThrows(
        AccessDeniedException.class,
        () -> service.respondToApplication(user(60, "COMPANY"), 7, "ACEPTADA"));

    verify(repository, never()).save(any());
  }

  @Test
  void respondToApplication_throwsWhenAlreadyAnswered() {
    ApplicationEntity application = pendingApplicationOwnedBy(50);
    application.setStatus("ACEPTADA");
    when(repository.findById(7)).thenReturn(Optional.of(application));

    assertThrows(
        InvalidOperationException.class,
        () -> service.respondToApplication(user(50, "COMPANY"), 7, "RECHAZADA"));

    verify(repository, never()).save(any());
  }

  @Test
  void respondToApplication_throwsWhenNewStatusIsNotValid() {
    when(repository.findById(7)).thenReturn(Optional.of(pendingApplicationOwnedBy(50)));

    assertThrows(
        InvalidOperationException.class,
        () -> service.respondToApplication(user(50, "COMPANY"), 7, "PENDIENTE"));
  }

  @Test
  void respondToApplication_throwsWhenApplicationNotFound() {
    when(repository.findById(7)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> service.respondToApplication(user(50, "COMPANY"), 7, "ACEPTADA"));
  }
}
