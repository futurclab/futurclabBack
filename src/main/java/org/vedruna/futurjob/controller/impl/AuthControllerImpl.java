package org.vedruna.futurjob.controller.impl;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.AuthController;
import org.vedruna.futurjob.controller.converter.UserConverter;
import org.vedruna.futurjob.controller.dto.UserDto;
import org.vedruna.futurjob.controller.dto.authdto.AuthResponseDto;
import org.vedruna.futurjob.controller.dto.authdto.ChangePasswordRequestDto;
import org.vedruna.futurjob.controller.dto.authdto.LoginRequestDto;
import org.vedruna.futurjob.controller.dto.authdto.RefreshRequestDto;
import org.vedruna.futurjob.controller.dto.authdto.RegisterRequestDto;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.service.AuthService;

/**
 * Controlador REST encargado de gestionar las operaciones de autenticación de usuarios.
 *
 * <p>Permite registrar usuarios, iniciar sesión, consultar los datos del usuario autenticado y
 * renovar los tokens JWT.
 *
 * <p>Las peticiones admiten solicitudes desde distintos orígenes mediante {@code @CrossOrigin}.
 */
@CrossOrigin
@RestController
@AllArgsConstructor
public class AuthControllerImpl implements AuthController {

  /** Servicio encargado de ejecutar la lógica de autenticación. */
  private final AuthService authService;

  /** Componente encargado de convertir entidades de usuario en DTOs y viceversa. */
  private final UserConverter userConverter;

  /**
   * Registra un nuevo usuario en el sistema.
   *
   * <p>Convierte los datos recibidos en una entidad, solicita su registro al servicio y devuelve
   * los datos del usuario creado.
   *
   * @param request datos necesarios para registrar al usuario.
   * @return respuesta HTTP 201 con los datos públicos del usuario registrado.
   */
  @Override
  public ResponseEntity<UserDto> register(RegisterRequestDto request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(userConverter.toDto(authService.register(userConverter.registerToEntity(request))));
  }

  /**
   * Autentica a un usuario mediante sus credenciales.
   *
   * <p>Convierte la solicitud en una entidad y delega la autenticación en el servicio.
   *
   * @param request credenciales de acceso del usuario.
   * @return respuesta HTTP 200 con los tokens JWT generados.
   */
  @Override
  public ResponseEntity<AuthResponseDto> login(LoginRequestDto request) {
    return ResponseEntity.ok(authService.login(userConverter.loginToEntity(request)));
  }

  /**
   * Obtiene los datos del usuario que ha iniciado sesión.
   *
   * @param userLogueado entidad del usuario autenticado, proporcionada por Spring Security.
   * @return respuesta HTTP 200 con los datos públicos del usuario.
   */
  @Override
  public ResponseEntity<UserDto> me(UserEntity userLogueado) {
    return ResponseEntity.ok(userConverter.toDto(userLogueado));
  }

  /**
   * Renueva los tokens JWT utilizando un refresh token.
   *
   * <p>Delega en el servicio la validación del refresh token y la generación de nuevos tokens.
   *
   * @param request solicitud que contiene el refresh token.
   * @return respuesta HTTP 200 con los nuevos tokens JWT.
   * @throws RuntimeException si el refresh token no es válido, según las excepciones del servicio.
   */
  @Override
  public ResponseEntity<AuthResponseDto> refreshToken(RefreshRequestDto request) {
    // Devuelve 200 OK con el nuevo par de tokens.
    return ResponseEntity.ok(authService.refreshToken(request.getRefreshToken()));
  }

  /**
   * Cambia la contraseña del usuario autenticado.
   *
   * <p>Delega en el servicio la comprobación de la contraseña actual y el guardado cifrado de la
   * nueva.
   *
   * @param userLogueado entidad del usuario autenticado, proporcionada por Spring Security.
   * @param request contraseña actual y contraseña nueva.
   * @return respuesta HTTP 204 sin contenido.
   */
  @Override
  public ResponseEntity<Void> changePassword(
      UserEntity userLogueado, ChangePasswordRequestDto request) {
    authService.changePassword(
        userLogueado, request.getCurrentPassword(), request.getNewPassword());
    return ResponseEntity.noContent().build();
  }
}
