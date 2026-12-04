package org.vedruna.futurjob.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;
import org.vedruna.futurjob.persistance.repository.ApplicationRepository;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceImplTest {

  @Mock private ApplicationRepository repository;

  @InjectMocks private ApplicationServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<ApplicationEntity> expected = List.of(new ApplicationEntity(), new ApplicationEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllApplications());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    ApplicationEntity entity = new ApplicationEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    Optional<ApplicationEntity> result = service.getApplicationById(1);

    assertTrue(result.isPresent());
    assertSame(entity, result.get());
  }

  @Test
  void getById_returnsEmptyWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertTrue(service.getApplicationById(99).isEmpty());
  }

  @Test
  void create_savesAndReturnsEntity() {
    ApplicationEntity entity = new ApplicationEntity();
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createApplication(entity));
    verify(repository).save(entity);
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    ApplicationEntity existing = new ApplicationEntity();
    existing.setStatus("PENDING");
    ApplicationEntity incoming = new ApplicationEntity();
    incoming.setStatus("ACCEPTED");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.save(existing)).thenReturn(existing);

    ApplicationEntity result = service.updateApplication(1, incoming);

    assertSame(existing, result);
    assertEquals("ACCEPTED", existing.getStatus());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    ApplicationEntity incoming = new ApplicationEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    NoSuchElementException ex =
        assertThrows(NoSuchElementException.class, () -> service.updateApplication(99, incoming));

    assertEquals("Application not found", ex.getMessage());
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesById() {
    service.deleteApplication(1);

    verify(repository).deleteById(1);
  }
}
