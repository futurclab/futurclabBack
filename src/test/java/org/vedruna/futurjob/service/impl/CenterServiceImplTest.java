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
import org.vedruna.futurjob.persistance.model.CenterEntity;
import org.vedruna.futurjob.persistance.repository.CenterRepository;

@ExtendWith(MockitoExtension.class)
class CenterServiceImplTest {

  @Mock private CenterRepository repository;

  @InjectMocks private CenterServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<CenterEntity> expected = List.of(new CenterEntity(), new CenterEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllCenters());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    CenterEntity entity = new CenterEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    Optional<CenterEntity> result = service.getCenterById(1);

    assertTrue(result.isPresent());
    assertSame(entity, result.get());
  }

  @Test
  void getById_returnsEmptyWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertTrue(service.getCenterById(99).isEmpty());
  }

  @Test
  void create_savesAndReturnsEntity() {
    CenterEntity entity = new CenterEntity();
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createCenter(entity));
    verify(repository).save(entity);
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    CenterEntity existing = new CenterEntity();
    existing.setName("Old");
    CenterEntity incoming = new CenterEntity();
    incoming.setName("New");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.save(existing)).thenReturn(existing);

    CenterEntity result = service.updateCenter(1, incoming);

    assertSame(existing, result);
    assertEquals("New", existing.getName());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    CenterEntity incoming = new CenterEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    NoSuchElementException ex =
        assertThrows(NoSuchElementException.class, () -> service.updateCenter(99, incoming));

    assertEquals("Center not found", ex.getMessage());
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesById() {
    service.deleteCenter(1);

    verify(repository).deleteById(1);
  }
}
