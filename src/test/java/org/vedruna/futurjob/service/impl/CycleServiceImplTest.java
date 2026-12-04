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
import org.vedruna.futurjob.persistance.model.CycleEntity;
import org.vedruna.futurjob.persistance.repository.CycleRepository;

@ExtendWith(MockitoExtension.class)
class CycleServiceImplTest {

  @Mock private CycleRepository repository;

  @InjectMocks private CycleServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<CycleEntity> expected = List.of(new CycleEntity(), new CycleEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllCycles());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    CycleEntity entity = new CycleEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    Optional<CycleEntity> result = service.getCycleById(1);

    assertTrue(result.isPresent());
    assertSame(entity, result.get());
  }

  @Test
  void getById_returnsEmptyWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertTrue(service.getCycleById(99).isEmpty());
  }

  @Test
  void create_savesAndReturnsEntity() {
    CycleEntity entity = new CycleEntity();
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createCycle(entity));
    verify(repository).save(entity);
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    CycleEntity existing = new CycleEntity();
    existing.setName("Old");
    CycleEntity incoming = new CycleEntity();
    incoming.setName("New");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.save(existing)).thenReturn(existing);

    CycleEntity result = service.updateCycle(1, incoming);

    assertSame(existing, result);
    assertEquals("New", existing.getName());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    CycleEntity incoming = new CycleEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    NoSuchElementException ex =
        assertThrows(NoSuchElementException.class, () -> service.updateCycle(99, incoming));

    assertEquals("Cycle not found", ex.getMessage());
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesById() {
    service.deleteCycle(1);

    verify(repository).deleteById(1);
  }
}
