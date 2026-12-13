package org.vedruna.futurjob.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.vedruna.futurjob.controller.dto.UserDto;
import org.vedruna.futurjob.controller.dto.authdto.AuthResponseDto;
import org.vedruna.futurjob.controller.dto.authdto.ChangePasswordRequestDto;
import org.vedruna.futurjob.controller.dto.authdto.LoginRequestDto;
import org.vedruna.futurjob.controller.dto.authdto.RefreshRequestDto;
import org.vedruna.futurjob.controller.dto.authdto.RegisterRequestDto;
import org.vedruna.futurjob.persistance.model.UserEntity;

/** Endpoints de autenticación: registro, login, usuario actual y renovación del token. */
@Tag(name = "Auth", description = "Authorization endpoints")
@Validated
@RequestMapping("/api/v1/auth")
public interface AuthController {

  /**
   * POST /api/v1/auth/register: registra un usuario nuevo con el rol USER. Público.
   *
   * @param request datos de registro.
   * @return 201 con el usuario creado (sin contraseña), 400 si los datos no son válidos o 409 si el
   *     username o el email ya existen.
   */
  @PostMapping(value = "/register")
  ResponseEntity<UserDto> register(@RequestBody @Valid RegisterRequestDto request);

  /**
   * POST /api/v1/auth/login: autentica al usuario y devuelve los tokens JWT. Público.
   *
   * @param request credenciales de login.
   * @return 200 con el access token y el refresh token, o 401 si las credenciales no son válidas.
   */
  @PostMapping(value = "/login")
  ResponseEntity<AuthResponseDto> login(@RequestBody @Valid LoginRequestDto request);

  /**
   * GET /api/v1/auth/me: devuelve los datos del usuario autenticado. Requiere token.
   *
   * @param userLogueado usuario autenticado, inyectado por Spring Security.
   * @return 200 con los datos del usuario (sin contraseña).
   */
  @GetMapping(value = "/me")
  ResponseEntity<UserDto> me(@AuthenticationPrincipal UserEntity userLogueado);

  /**
   * POST /api/v1/auth/refresh: renueva el access token con un refresh token válido. Público.
   *
   * @param request refresh token recibido.
   * @return 200 con el nuevo access token, o 401 si el refresh token no es válido.
   */
  @PostMapping("/refresh")
  ResponseEntity<AuthResponseDto> refreshToken(@RequestBody @Valid RefreshRequestDto request);

  /**
   * PUT /api/v1/auth/change-password: cambia la contraseña del usuario autenticado. Requiere token.
   *
   * @param userLogueado usuario autenticado, inyectado por Spring Security.
   * @param request contraseña actual y contraseña nueva.
   * @return 204 sin contenido si se cambia, 400 si los datos no son válidos o la contraseña actual
   *     no coincide, o 401 si no hay token.
   */
  @PutMapping("/change-password")
  ResponseEntity<Void> changePassword(
      @AuthenticationPrincipal UserEntity userLogueado,
      @RequestBody @Valid ChangePasswordRequestDto request);
}
