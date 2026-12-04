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
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;
import org.vedruna.futurjob.persistance.repository.StudentProfileRepository;

@ExtendWith(MockitoExtension.class)
class StudentProfileServiceImplTest {

  @Mock private StudentProfileRepository repository;

  @InjectMocks private StudentProfileServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<StudentProfileEntity> expected =
        List.of(new StudentProfileEntity(), new StudentProfileEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllStudentProfiles());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    StudentProfileEntity entity = new StudentProfileEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    Optional<StudentProfileEntity> result = service.getStudentProfileById(1);

    assertTrue(result.isPresent());
    assertSame(entity, result.get());
  }

  @Test
  void getById_returnsEmptyWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertTrue(service.getStudentProfileById(99).isEmpty());
  }

  @Test
  void create_savesAndReturnsEntity() {
    StudentProfileEntity entity = new StudentProfileEntity();
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createStudentProfile(entity));
    verify(repository).save(entity);
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    StudentProfileEntity existing = new StudentProfileEntity();
    existing.setName("Old");
    StudentProfileEntity incoming = new StudentProfileEntity();
    incoming.setName("New");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.save(existing)).thenReturn(existing);

    StudentProfileEntity result = service.updateStudentProfile(1, incoming);

    assertSame(existing, result);
    assertEquals("New", existing.getName());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    StudentProfileEntity incoming = new StudentProfileEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    NoSuchElementException ex =
        assertThrows(
            NoSuchElementException.class, () -> service.updateStudentProfile(99, incoming));

    assertEquals("Student profile not found", ex.getMessage());
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesById() {
    service.deleteStudentProfile(1);

    verify(repository).deleteById(1);
  }
}
