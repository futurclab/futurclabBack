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
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;
import org.vedruna.futurjob.persistance.repository.CompanyProfileRepository;

@ExtendWith(MockitoExtension.class)
class CompanyProfileServiceImplTest {

  @Mock private CompanyProfileRepository repository;

  @InjectMocks private CompanyProfileServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<CompanyProfileEntity> expected =
        List.of(new CompanyProfileEntity(), new CompanyProfileEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllCompanyProfiles());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    CompanyProfileEntity entity = new CompanyProfileEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    Optional<CompanyProfileEntity> result = service.getCompanyProfileById(1);

    assertTrue(result.isPresent());
    assertSame(entity, result.get());
  }

  @Test
  void getById_returnsEmptyWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertTrue(service.getCompanyProfileById(99).isEmpty());
  }

  @Test
  void create_savesAndReturnsEntity() {
    CompanyProfileEntity entity = new CompanyProfileEntity();
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createCompanyProfile(entity));
    verify(repository).save(entity);
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    CompanyProfileEntity existing = new CompanyProfileEntity();
    existing.setName("Old");
    CompanyProfileEntity incoming = new CompanyProfileEntity();
    incoming.setName("New");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.save(existing)).thenReturn(existing);

    CompanyProfileEntity result = service.updateCompanyProfile(1, incoming);

    assertSame(existing, result);
    assertEquals("New", existing.getName());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    CompanyProfileEntity incoming = new CompanyProfileEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    NoSuchElementException ex =
        assertThrows(
            NoSuchElementException.class, () -> service.updateCompanyProfile(99, incoming));

    assertEquals("Company profile not found", ex.getMessage());
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesById() {
    service.deleteCompanyProfile(1);

    verify(repository).deleteById(1);
  }
}
