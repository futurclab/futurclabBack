package org.vedruna.futurjob.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.jsonwebtoken.JwtException;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.vedruna.futurjob.controller.dto.authdto.AuthResponseDto;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.InvalidPasswordException;
import org.vedruna.futurjob.persistance.exception.InvalidRefreshTokenException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.RolEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.persistance.repository.RolRepository;
import org.vedruna.futurjob.persistance.repository.UserRepository;
import org.vedruna.futurjob.service.LoginAttemptService;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

  @Mock private UserRepository userRepo;

  @Mock private RolRepository rolRepo;

  @Mock private JwtServiceImpl jwtService;

  @Mock private PasswordEncoder passwordEncoder;

  @Mock private AuthenticationManager authenticationManager;

  @Mock private UserDetailsService userDetailsService;

  @Mock private LoginAttemptService loginAttemptService;

  @InjectMocks private AuthServiceImpl authService;

  /**
   * Crea un usuario válido para las pruebas de autenticación y renovación de tokens.
   *
   * @param username nombre de usuario.
   * @return usuario habilitado, desbloqueado y con fechas vigentes.
   */
  private UserEntity createValidUser(String username) {
    UserEntity userEntity = new UserEntity();

    userEntity.setUserId(1);
    userEntity.setUsername(username);
    userEntity.setIsEnabled(true);
    userEntity.setIsLocked(false);
    userEntity.setCreateDate(LocalDate.now());
    userEntity.setAccountExpirationDate(LocalDate.now().plusYears(1));
    userEntity.setCredentialsExpirationDate(LocalDate.now().plusYears(1));

    return userEntity;
  }

  @Test
  void testLogin_success() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("testuser");
    inputUser.setPassword("plainPassword");

    UserEntity dbUser = new UserEntity();
    dbUser.setUserId(1);
    dbUser.setUsername("testuser");

    when(userRepo.findByUsername("testuser")).thenReturn(Optional.of(dbUser));
    when(jwtService.generateAccessToken(dbUser)).thenReturn("access-token-abc");
    when(jwtService.getAccessTokenExpiresIn()).thenReturn(3600L);
    when(jwtService.generateRefreshToken(dbUser)).thenReturn("refresh-token-xyz");

    AuthResponseDto response = authService.login(inputUser);

    assertNotNull(response);
    assertEquals("access-token-abc", response.getAccessToken());
    assertEquals(3600L, response.getExpiresIn());
    assertEquals("refresh-token-xyz", response.getRefreshToken());

    verify(authenticationManager)
        .authenticate(new UsernamePasswordAuthenticationToken("testuser", "plainPassword"));
    verify(userRepo).findByUsername("testuser");
  }

  @Test
  void testLogin_userNotFoundInDb() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("nonexistent");
    inputUser.setPassword("password");

    when(userRepo.findByUsername("nonexistent")).thenReturn(Optional.empty());

    NoSuchElementException ex =
        assertThrows(NoSuchElementException.class, () -> authService.login(inputUser));

    assertEquals("User not found", ex.getMessage());

    verify(authenticationManager)
        .authenticate(new UsernamePasswordAuthenticationToken("nonexistent", "password"));
  }

  @Test
  void testRegister_success() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("newuser");
    inputUser.setPassword("rawPassword");

    RolEntity defaultRole = new RolEntity();
    defaultRole.setRolId(2);
    defaultRole.setRolName("USER");

    when(rolRepo.findByRolName("USER")).thenReturn(Optional.of(defaultRole));
    when(passwordEncoder.encode("rawPassword")).thenReturn("encodedPassword");
    when(userRepo.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

    UserEntity savedUser = authService.register(inputUser);

    assertNotNull(savedUser);
    assertEquals("encodedPassword", savedUser.getPassword());
    assertEquals(defaultRole, savedUser.getUserRol());
    assertFalse(savedUser.getIsLocked());
    assertTrue(savedUser.getIsEnabled());
    assertNotNull(savedUser.getCreateDate());
    assertNotNull(savedUser.getAccountExpirationDate());
    assertNotNull(savedUser.getCredentialsExpirationDate());

    verify(rolRepo).findByRolName("USER");
    verify(passwordEncoder).encode("rawPassword");
    verify(userRepo).save(inputUser);
  }

  @Test
  void testRegister_roleNotFound() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("newuser");

    when(rolRepo.findByRolName("USER")).thenReturn(Optional.empty());

    ResourceNotFoundException ex =
        assertThrows(ResourceNotFoundException.class, () -> authService.register(inputUser));

    assertEquals("Rol 'USER' no encontrado", ex.getMessage());
  }

  @Test
  void testRegister_usernameAlreadyExists() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("john");

    when(userRepo.existsByUsername("john")).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> authService.register(inputUser));

    verify(userRepo, never()).save(any());
  }

  @Test
  void testRegister_emailAlreadyExists() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("john");
    inputUser.setEmail("john@mail.com");

    when(userRepo.existsByUsername("john")).thenReturn(false);
    when(userRepo.existsByEmail("john@mail.com")).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> authService.register(inputUser));

    verify(userRepo, never()).save(any());
  }

  @Test
  void testRefreshToken_success() {
    String refreshToken = "valid-refresh-token";
    String username = "john";

    UserEntity userEntity = createValidUser(username);

    when(jwtService.getUsernameFromRefreshToken(refreshToken)).thenReturn(username);
    when(userDetailsService.loadUserByUsername(username)).thenReturn(userEntity);
    when(jwtService.isRefreshTokenValid(refreshToken, userEntity)).thenReturn(true);
    when(jwtService.generateAccessToken(userEntity)).thenReturn("new-access-token");
    when(jwtService.getAccessTokenExpiresIn()).thenReturn(3600L);

    AuthResponseDto response = authService.refreshToken(refreshToken);

    assertNotNull(response);
    assertEquals("new-access-token", response.getAccessToken());
    assertEquals(3600L, response.getExpiresIn());
    assertEquals(refreshToken, response.getRefreshToken());

    verify(jwtService).isRefreshTokenValid(refreshToken, userEntity);
    verify(jwtService).generateAccessToken(userEntity);
  }

  @Test
  void testRefreshToken_invalidJwtException() {
    String refreshToken = "corrupted-token";

    when(jwtService.getUsernameFromRefreshToken(refreshToken))
        .thenThrow(new JwtException("Token is malformed"));

    InvalidRefreshTokenException ex =
        assertThrows(
            InvalidRefreshTokenException.class, () -> authService.refreshToken(refreshToken));

    assertTrue(ex.getMessage().contains("Refresh Token inválido"));

    verify(userDetailsService, never()).loadUserByUsername(any());
  }

  @Test
  void testRefreshToken_tokenNotValidForUser() {
    String refreshToken = "expired-token";
    String username = "john";

    UserEntity userEntity = createValidUser(username);

    when(jwtService.getUsernameFromRefreshToken(refreshToken)).thenReturn(username);
    when(userDetailsService.loadUserByUsername(username)).thenReturn(userEntity);
    when(jwtService.isRefreshTokenValid(refreshToken, userEntity)).thenReturn(false);

    InvalidRefreshTokenException ex =
        assertThrows(
            InvalidRefreshTokenException.class, () -> authService.refreshToken(refreshToken));

    assertTrue(ex.getMessage().contains("Refresh Token expirado o no válido para el usuario."));

    verify(jwtService, never()).generateAccessToken(any(UserEntity.class));
  }

  @Test
  void testRefreshToken_lockedAccount() {
    String refreshToken = "valid-refresh-token";
    String username = "john";

    UserEntity userEntity = createValidUser(username);
    userEntity.setIsLocked(true);

    when(jwtService.getUsernameFromRefreshToken(refreshToken)).thenReturn(username);
    when(userDetailsService.loadUserByUsername(username)).thenReturn(userEntity);

    InvalidRefreshTokenException ex =
        assertThrows(
            InvalidRefreshTokenException.class, () -> authService.refreshToken(refreshToken));

    assertTrue(ex.getMessage().contains("La cuenta está bloqueada"));

    verify(jwtService, never()).isRefreshTokenValid(any(), any());
    verify(jwtService, never()).generateAccessToken(any(UserEntity.class));
  }

  @Test
  void testChangePassword_success() {
    UserEntity user = createValidUser("testuser");
    user.setPassword("oldHash");

    when(userRepo.findById(1)).thenReturn(Optional.of(user));
    when(passwordEncoder.matches("oldPass1234", "oldHash")).thenReturn(true);
    when(passwordEncoder.encode("newPass1234")).thenReturn("newHash");

    authService.changePassword(user, "oldPass1234", "newPass1234");

    assertEquals("newHash", user.getPassword());
    assertTrue(user.getCredentialsExpirationDate().isAfter(LocalDate.now().plusMonths(11)));
    verify(userRepo).save(user);
  }

  @Test
  void testChangePassword_wrongCurrentPassword() {
    UserEntity user = createValidUser("testuser");
    user.setPassword("oldHash");

    when(userRepo.findById(1)).thenReturn(Optional.of(user));
    when(passwordEncoder.matches("wrong", "oldHash")).thenReturn(false);

    assertThrows(
        InvalidPasswordException.class,
        () -> authService.changePassword(user, "wrong", "newPass1234"));

    verify(userRepo, never()).save(any());
  }

  @Test
  void testChangePassword_sameAsCurrent() {
    UserEntity user = createValidUser("testuser");
    user.setPassword("oldHash");

    when(userRepo.findById(1)).thenReturn(Optional.of(user));
    when(passwordEncoder.matches("samePass123", "oldHash")).thenReturn(true);

    assertThrows(
        InvalidPasswordException.class,
        () -> authService.changePassword(user, "samePass123", "samePass123"));

    verify(userRepo, never()).save(any());
  }

  @Test
  void testChangePassword_userNotFound() {
    UserEntity user = createValidUser("ghost");

    when(userRepo.findById(1)).thenReturn(Optional.empty());

    assertThrows(
        NoSuchElementException.class,
        () -> authService.changePassword(user, "oldPass1234", "newPass1234"));

    verify(userRepo, never()).save(any());
  }

  @Test
  void testLogin_success_resetsFailedAttempts() {
    UserEntity input = new UserEntity();
    input.setUsername("testuser");
    input.setPassword("plain");

    UserEntity dbUser = createValidUser("testuser");

    when(userRepo.findByUsername("testuser")).thenReturn(Optional.of(dbUser));
    when(jwtService.generateAccessToken(dbUser)).thenReturn("access");
    when(jwtService.generateRefreshToken(dbUser)).thenReturn("refresh");

    authService.login(input);

    verify(loginAttemptService).reset("testuser");
    verify(loginAttemptService, never()).registerFailure(any());
  }

  @Test
  void testLogin_badCredentials_firstFailure_doesNotLock() {
    UserEntity input = new UserEntity();
    input.setUsername("testuser");
    input.setPassword("wrong");

    when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));
    when(loginAttemptService.registerFailure("testuser")).thenReturn(1);

    assertThrows(BadCredentialsException.class, () -> authService.login(input));

    verify(userRepo, never()).save(any());
    verify(loginAttemptService, never()).reset(any());
  }

  @Test
  void testLogin_badCredentials_thirdFailure_locksAccount() {
    UserEntity input = new UserEntity();
    input.setUsername("testuser");
    input.setPassword("wrong");

    UserEntity dbUser = createValidUser("testuser");

    when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));
    when(loginAttemptService.registerFailure("testuser")).thenReturn(3);
    when(userRepo.findByUsername("testuser")).thenReturn(Optional.of(dbUser));

    assertThrows(BadCredentialsException.class, () -> authService.login(input));

    assertTrue(dbUser.getIsLocked());
    verify(userRepo).save(dbUser);
    verify(loginAttemptService).reset("testuser");
  }

  @Test
  void testLogin_badCredentials_unknownUser_doesNotLockAnything() {
    UserEntity input = new UserEntity();
    input.setUsername("fantasma");
    input.setPassword("wrong");

    when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));
    when(loginAttemptService.registerFailure("fantasma")).thenReturn(3);
    when(userRepo.findByUsername("fantasma")).thenReturn(Optional.empty());

    assertThrows(BadCredentialsException.class, () -> authService.login(input));

    verify(userRepo, never()).save(any());
  }
}
