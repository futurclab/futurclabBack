package org.vedruna.futurjob.service.impl;

import io.jsonwebtoken.JwtException;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.controller.dto.authdto.AuthResponseDto;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.InvalidPasswordException;
import org.vedruna.futurjob.persistance.exception.InvalidRefreshTokenException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.exception.UserNotFoundException;
import org.vedruna.futurjob.persistance.model.RolEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.persistance.repository.RolRepository;
import org.vedruna.futurjob.persistance.repository.UserRepository;
import org.vedruna.futurjob.service.AuthService;
import org.vedruna.futurjob.service.LoginAttemptService;

/** Servicio encargado del registro de usuarios, autenticación y renovación de tokens JWT. */
@Slf4j
@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

  /** Número de intentos de login fallidos seguidos a partir del cual se bloquea la cuenta. */
  public static final int MAX_FAILED_LOGIN_ATTEMPTS = 3;

  /** Repositorio para consultar y guardar usuarios. */
  private final UserRepository userRepo;

  /** Repositorio para consultar los roles disponibles. */
  private final RolRepository rolRepo;

  /** Servicio encargado de generar y validar tokens JWT. */
  private final JwtServiceImpl jwtService;

  /** Codificador de contraseñas BCrypt. */
  private final PasswordEncoder passwordEncoder;

  /** Gestor de autenticación de Spring Security. */
  private final AuthenticationManager authenticationManager;

  /** Servicio encargado de cargar los detalles de un usuario. */
  private final UserDetailsService userDetailsService;

  /** Servicio que guarda en caché los intentos de login fallidos. */
  private final LoginAttemptService loginAttemptService;

  /**
   * Autentica un usuario mediante sus credenciales y genera sus tokens.
   *
   * @param user entidad que contiene el nombre de usuario y la contraseña.
   * @return respuesta con Access Token y Refresh Token.
   * @throws UserNotFoundException si no se encuentra el usuario autenticado.
   * @throws BadCredentialsException si las credenciales no son correctas. Cada fallo se cuenta en
   *     caché y, al llegar a {@value #MAX_FAILED_LOGIN_ATTEMPTS}, la cuenta queda bloqueada.
   */
  public AuthResponseDto login(UserEntity user) {

    log.info("Intento de login del usuario '{}'", user.getUsername());

    try {
      authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));
    } catch (BadCredentialsException e) {
      registerFailedLogin(user.getUsername());
      throw e;
    }

    loginAttemptService.reset(user.getUsername());

    UserEntity userEntity =
        userRepo.findByUsername(user.getUsername()).orElseThrow(UserNotFoundException::new);

    String accessToken = jwtService.generateAccessToken(userEntity);

    log.info("Login correcto del usuario '{}'", user.getUsername());

    return new AuthResponseDto(
        accessToken,
        jwtService.getAccessTokenExpiresIn(),
        jwtService.generateRefreshToken(userEntity),
        null);
  }

  /**
   * Registra un usuario nuevo con el rol USER y una contraseña codificada.
   *
   * @param user entidad con los datos del usuario que se va a registrar.
   * @return usuario guardado en la base de datos.
   * @throws DuplicateResourceException si el username o email ya existen.
   * @throws ResourceNotFoundException si no existe el rol USER.
   */
  public UserEntity register(UserEntity user) {

    log.info("Registrando al usuario '{}'", user.getUsername());

    if (userRepo.existsByUsername(user.getUsername())) {
      throw new DuplicateResourceException("Usuario", "username", user.getUsername());
    }

    if (userRepo.existsByEmail(user.getEmail())) {
      throw new DuplicateResourceException("Usuario", "email", user.getEmail());
    }

    RolEntity rol =
        rolRepo
            .findByRolName("USER")
            .orElseThrow(() -> new ResourceNotFoundException("Rol 'USER' no encontrado"));

    LocalDate now = LocalDate.now();

    user.setPassword(passwordEncoder.encode(user.getPassword()));
    user.setCreateDate(now);
    user.setAccountExpirationDate(now.plusYears(2));
    user.setIsLocked(false);
    user.setCredentialsExpirationDate(now.plusYears(1));
    user.setIsEnabled(true);
    user.setUserRol(rol);

    UserEntity saved = userRepo.save(user);

    log.info("Usuario '{}' registrado con id {}", saved.getUsername(), saved.getUserId());

    return saved;
  }

  /**
   * Renueva el Access Token utilizando un Refresh Token válido.
   *
   * <p>Comprueba la firma, expiración, identidad y estado de la cuenta antes de generar el nuevo
   * Access Token.
   *
   * @param refreshToken Refresh Token enviado por el cliente.
   * @return respuesta con un nuevo Access Token y el Refresh Token actual.
   * @throws InvalidRefreshTokenException si el token no es válido o la cuenta no puede utilizar el
   *     servicio.
   */
  public AuthResponseDto refreshToken(String refreshToken) {

    final String username;

    try {
      username = jwtService.getUsernameFromRefreshToken(refreshToken);

    } catch (JwtException e) {
      log.warn("Refresh token inválido: {}", e.getMessage());

      throw new InvalidRefreshTokenException("Refresh Token inválido", e);
    }

    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

    boolean accountIsValid =
        userDetails.isEnabled()
            && userDetails.isAccountNonLocked()
            && userDetails.isAccountNonExpired()
            && userDetails.isCredentialsNonExpired();

    if (!accountIsValid) {
      log.warn("Renovación rechazada: la cuenta del usuario '{}' no está activa", username);

      throw new InvalidRefreshTokenException("La cuenta está bloqueada, deshabilitada o caducada.");
    }

    if (!jwtService.isRefreshTokenValid(refreshToken, userDetails)) {
      log.warn("Refresh token expirado o no válido para el usuario '{}'", username);

      throw new InvalidRefreshTokenException("Refresh Token expirado o no válido para el usuario.");
    }

    UserEntity userEntity = (UserEntity) userDetails;

    String newAccessToken = jwtService.generateAccessToken(userEntity);

    log.info("Access token renovado para el usuario '{}'", username);

    return AuthResponseDto.builder()
        .accessToken(newAccessToken)
        .expiresIn(jwtService.getAccessTokenExpiresIn())
        .refreshToken(refreshToken)
        .build();
  }

  /**
   * Cambia la contraseña del usuario autenticado.
   *
   * <p>Recarga el usuario desde la base de datos, comprueba que la contraseña actual coincide con
   * el hash BCrypt almacenado y que la nueva es distinta. Guarda la nueva cifrada con BCrypt y
   * renueva la fecha de expiración de las credenciales.
   *
   * @param user usuario autenticado que solicita el cambio.
   * @param currentPassword contraseña actual en texto plano.
   * @param newPassword contraseña nueva en texto plano.
   * @throws UserNotFoundException si el usuario ya no existe.
   * @throws InvalidPasswordException si la contraseña actual no coincide o la nueva es igual a la
   *     actual.
   */
  @Override
  public void changePassword(UserEntity user, String currentPassword, String newPassword) {

    log.info("Solicitado cambio de contraseña del usuario '{}'", user.getUsername());

    UserEntity stored = userRepo.findById(user.getUserId()).orElseThrow(UserNotFoundException::new);

    if (!passwordEncoder.matches(currentPassword, stored.getPassword())) {
      log.warn(
          "Cambio de contraseña rechazado: contraseña actual incorrecta ('{}')",
          stored.getUsername());

      throw new InvalidPasswordException("La contraseña actual no es correcta.");
    }

    if (currentPassword.equals(newPassword)) {
      log.warn(
          "Cambio de contraseña rechazado: la nueva es igual a la actual ('{}')",
          stored.getUsername());

      throw new InvalidPasswordException("La contraseña nueva debe ser distinta de la actual.");
    }

    stored.setPassword(passwordEncoder.encode(newPassword));
    stored.setCredentialsExpirationDate(LocalDate.now().plusYears(1));
    userRepo.save(stored);

    log.info("Contraseña del usuario '{}' cambiada correctamente", stored.getUsername());
  }

  /**
   * Cuenta un login fallido en caché y bloquea la cuenta al llegar al máximo de intentos.
   *
   * <p>Si el usuario no existe solo se cuenta el fallo, sin bloquear nada. Al bloquear, el contador
   * se reinicia: para desbloquear la cuenta un administrador pone {@code isLocked} a false con
   * {@code PUT /api/v1/users/{id}}.
   *
   * @param username nombre de usuario con el que se ha intentado entrar.
   */
  private void registerFailedLogin(String username) {
    int attempts = loginAttemptService.registerFailure(username);

    log.warn(
        "Login fallido del usuario '{}' (intento {} de {})",
        username,
        attempts,
        MAX_FAILED_LOGIN_ATTEMPTS);

    if (attempts < MAX_FAILED_LOGIN_ATTEMPTS) {
      return;
    }

    userRepo
        .findByUsername(username)
        .ifPresent(
            locked -> {
              locked.setIsLocked(true);
              userRepo.save(locked);
              log.warn("Cuenta '{}' bloqueada tras {} intentos fallidos", username, attempts);
            });

    loginAttemptService.reset(username);
  }
}
