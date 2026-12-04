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
import org.vedruna.futurjob.persistance.model.BranchEntity;
import org.vedruna.futurjob.persistance.repository.BranchRepository;

@ExtendWith(MockitoExtension.class)
class BranchServiceImplTest {

  @Mock private BranchRepository repository;

  @InjectMocks private BranchServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<BranchEntity> expected = List.of(new BranchEntity(), new BranchEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllBranches());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    BranchEntity entity = new BranchEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    Optional<BranchEntity> result = service.getBranchById(1);

    assertTrue(result.isPresent());
    assertSame(entity, result.get());
  }

  @Test
  void getById_returnsEmptyWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertTrue(service.getBranchById(99).isEmpty());
  }

  @Test
  void create_savesAndReturnsEntity() {
    BranchEntity entity = new BranchEntity();
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createBranch(entity));
    verify(repository).save(entity);
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    BranchEntity existing = new BranchEntity();
    existing.setName("Old");
    BranchEntity incoming = new BranchEntity();
    incoming.setName("New");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.save(existing)).thenReturn(existing);

    BranchEntity result = service.updateBranch(1, incoming);

    assertSame(existing, result);
    assertEquals("New", existing.getName());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    BranchEntity incoming = new BranchEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    NoSuchElementException ex =
        assertThrows(NoSuchElementException.class, () -> service.updateBranch(99, incoming));

    assertEquals("Branch not found", ex.getMessage());
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesById() {
    service.deleteBranch(1);

    verify(repository).deleteById(1);
  }
}
