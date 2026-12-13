package org.vedruna.futurjob.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.vedruna.futurjob.controller.dto.MainDto;

/**
 * Controlador que expone endpoints de prueba para comprobar los permisos de acceso de usuarios
 * públicos, autenticados y administradores.
 */
@Tag(
    name = "Main",
    description = "Endpoints de prueba de permisos (público, autenticado y administrador)")
@Validated
@RequestMapping("/api/v1/main")
public interface MainController {

  /**
   * Endpoint accesible sin autenticación.
   *
   * @return respuesta HTTP 200 con un mensaje público.
   */
  @Operation(
      summary = "Endpoint accesible sin autenticación",
      description = "Endpoint accesible sin autenticación.")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Devuelve un mensaje público")})
  @SecurityRequirements
  @GetMapping("/public")
  ResponseEntity<MainDto> index();

  /**
   * Endpoint que requiere un usuario autenticado.
   *
   * @return respuesta HTTP 200 con un mensaje privado.
   */
  @Operation(
      summary = "Endpoint que requiere un usuario autenticado",
      description = "Endpoint que requiere un usuario autenticado.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve un mensaje privado"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido")
  })
  @GetMapping("/private")
  ResponseEntity<MainDto> privateIndex();

  /**
   * Endpoint reservado a usuarios con rol ADMIN.
   *
   * @return respuesta HTTP 200 con un mensaje de administrador.
   */
  @Operation(
      summary = "Endpoint reservado a usuarios con rol ADMIN",
      description = "Endpoint reservado a usuarios con rol ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve un mensaje de administrador"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/admin")
  ResponseEntity<MainDto> adminIndex();
}
