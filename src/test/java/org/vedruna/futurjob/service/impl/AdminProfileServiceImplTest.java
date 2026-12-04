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
import org.vedruna.futurjob.persistance.model.AdminProfileEntity;
import org.vedruna.futurjob.persistance.repository.AdminProfileRepository;

@ExtendWith(MockitoExtension.class)
class AdminProfileServiceImplTest {

  @Mock private AdminProfileRepository repository;

  @InjectMocks private AdminProfileServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<AdminProfileEntity> expected = List.of(new AdminProfileEntity(), new AdminProfileEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllAdminProfiles());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    AdminProfileEntity entity = new AdminProfileEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    Optional<AdminProfileEntity> result = service.getAdminProfileById(1);

    assertTrue(result.isPresent());
    assertSame(entity, result.get());
  }

  @Test
  void getById_returnsEmptyWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertTrue(service.getAdminProfileById(99).isEmpty());
  }

  @Test
  void create_savesAndReturnsEntity() {
    AdminProfileEntity entity = new AdminProfileEntity();
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createAdminProfile(entity));
    verify(repository).save(entity);
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    AdminProfileEntity existing = new AdminProfileEntity();
    existing.setName("Old");
    AdminProfileEntity incoming = new AdminProfileEntity();
    incoming.setName("New");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.save(existing)).thenReturn(existing);

    AdminProfileEntity result = service.updateAdminProfile(1, incoming);

    assertSame(existing, result);
    assertEquals("New", existing.getName());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    AdminProfileEntity incoming = new AdminProfileEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    NoSuchElementException ex =
        assertThrows(NoSuchElementException.class, () -> service.updateAdminProfile(99, incoming));

    assertEquals("Admin profile not found", ex.getMessage());
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesById() {
    service.deleteAdminProfile(1);

    verify(repository).deleteById(1);
  }
}
