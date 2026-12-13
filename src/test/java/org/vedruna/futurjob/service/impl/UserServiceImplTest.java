package org.vedruna.futurjob.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.RolEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.persistance.repository.RolRepository;
import org.vedruna.futurjob.persistance.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

  @Mock private UserRepository repository;

  @Mock private RolRepository rolRepository;

  @Mock private PasswordEncoder passwordEncoder;

  @InjectMocks private UserServiceImpl service;

  private UserEntity incoming(String password) {
    UserEntity user = new UserEntity();
    user.setUsername("john");
    user.setEmail("john@example.com");
    user.setPassword(password);
    user.setIsLocked(true);
    user.setIsEnabled(false);
    user.setAccountExpirationDate(LocalDate.of(2030, 1, 1));
    user.setCredentialsExpirationDate(LocalDate.of(2029, 1, 1));
    return user;
  }

  private UserEntity existing() {
    UserEntity user = new UserEntity();
    user.setUserId(10);
    user.setUsername("old");
    user.setPassword("oldEncoded");
    return user;
  }

  private UserEntity other() {
    UserEntity other = new UserEntity();
    other.setUserId(99);
    return other;
  }

  @Test
  void getAll_returnsAllEntities() {
    List<UserEntity> expected = List.of(new UserEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllUsers());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    UserEntity entity = new UserEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getUserById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getUserById(99));
  }

  @Test
  void create_encodesPasswordAssignsDefaultsAndSaves() {
    UserEntity user = incoming("rawPassword");
    RolEntity rol = new RolEntity();
    when(rolRepository.findById(2)).thenReturn(Optional.of(rol));
    when(passwordEncoder.encode("rawPassword")).thenReturn("encoded");
    when(repository.save(user)).thenReturn(user);

    UserEntity result = service.createUser(user, 2);

    assertSame(user, result);
    assertEquals("encoded", user.getPassword());
    assertSame(rol, user.getUserRol());
    assertFalse(user.getIsLocked());
    assertTrue(user.getIsEnabled());
    assertNotNull(user.getCreateDate());
    assertNotNull(user.getAccountExpirationDate());
    assertNotNull(user.getCredentialsExpirationDate());
    verify(repository).save(user);
  }

  @Test
  void create_throwsWhenUsernameAlreadyExists() {
    UserEntity user = incoming("rawPassword");
    when(repository.existsByUsername("john")).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.createUser(user, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenEmailAlreadyExists() {
    UserEntity user = incoming("rawPassword");
    when(repository.existsByEmail("john@example.com")).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.createUser(user, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenRolDoesNotExist() {
    UserEntity user = incoming("rawPassword");
    when(rolRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.createUser(user, 99));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsAndEncodesNewPassword() {
    UserEntity existing = existing();
    UserEntity incoming = incoming("newPassword");
    RolEntity rol = new RolEntity();
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(repository.findByUsername("john")).thenReturn(Optional.of(existing));
    when(rolRepository.findById(2)).thenReturn(Optional.of(rol));
    when(passwordEncoder.encode("newPassword")).thenReturn("newEncoded");
    when(repository.save(existing)).thenReturn(existing);

    UserEntity result = service.updateUser(10, incoming, 2);

    assertSame(existing, result);
    assertEquals("john", existing.getUsername());
    assertEquals("john@example.com", existing.getEmail());
    assertEquals("newEncoded", existing.getPassword());
    assertTrue(existing.getIsLocked());
    assertFalse(existing.getIsEnabled());
    assertEquals(LocalDate.of(2030, 1, 1), existing.getAccountExpirationDate());
    assertEquals(LocalDate.of(2029, 1, 1), existing.getCredentialsExpirationDate());
    assertSame(rol, existing.getUserRol());
    verify(repository).save(existing);
  }

  @Test
  void update_keepsCurrentPasswordWhenNullPassword() {
    UserEntity existing = existing();
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(rolRepository.findById(2)).thenReturn(Optional.of(new RolEntity()));
    when(repository.save(existing)).thenReturn(existing);

    service.updateUser(10, incoming(null), 2);

    assertEquals("oldEncoded", existing.getPassword());
    verify(passwordEncoder, never()).encode(any());
  }

  @Test
  void update_keepsCurrentPasswordWhenBlankPassword() {
    UserEntity existing = existing();
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(rolRepository.findById(2)).thenReturn(Optional.of(new RolEntity()));
    when(repository.save(existing)).thenReturn(existing);

    service.updateUser(10, incoming("   "), 2);

    assertEquals("oldEncoded", existing.getPassword());
    verify(passwordEncoder, never()).encode(any());
  }

  @Test
  void update_throwsWhenUserDoesNotExist() {
    UserEntity incoming = incoming("newPassword");
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.updateUser(99, incoming, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenUsernameBelongsToAnotherUser() {
    UserEntity incoming = incoming("newPassword");
    when(repository.findById(10)).thenReturn(Optional.of(existing()));
    when(repository.findByUsername("john")).thenReturn(Optional.of(other()));

    assertThrows(DuplicateResourceException.class, () -> service.updateUser(10, incoming, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenEmailBelongsToAnotherUser() {
    UserEntity incoming = incoming("newPassword");
    when(repository.findById(10)).thenReturn(Optional.of(existing()));
    when(repository.findByEmail("john@example.com")).thenReturn(Optional.of(other()));

    assertThrows(DuplicateResourceException.class, () -> service.updateUser(10, incoming, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenRolDoesNotExist() {
    UserEntity incoming = incoming("newPassword");
    when(repository.findById(10)).thenReturn(Optional.of(existing()));
    when(rolRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.updateUser(10, incoming, 99));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    UserEntity entity = new UserEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteUser(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteUser(99));
    verify(repository, never()).delete(any());
  }
}
