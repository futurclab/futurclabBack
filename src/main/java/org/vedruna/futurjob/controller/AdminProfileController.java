package org.vedruna.futurjob.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.vedruna.futurjob.controller.dto.AdminProfileDto;

/**
 * Endpoints de administración de perfiles de administrador. Contienen datos sensibles, así que
 * todos los endpoints son solo para el rol ADMIN.
 */
@Tag(name = "AdminProfiles", description = "Gestión de perfiles de administrador")
@Validated
@RequestMapping("/api/v1/admin-profiles")
public interface AdminProfileController {

  /**
   * GET /api/v1/admin-profiles: devuelve todos los registros.
   *
   * @return 200 con la lista.
   */
  @Operation(
      summary = "Devuelve todos los perfiles de administrador",
      description = "Devuelve todos los perfiles de administrador.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la lista"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping
  ResponseEntity<List<AdminProfileDto>> getAll();

  /**
   * GET /api/v1/admin-profiles/{id}: devuelve un registro.
   *
   * @param id identificador del registro.
   * @return 200 con el registro, o 404 si no existe.
   */
  @Operation(
      summary = "Devuelve un perfil de administrador",
      description = "Devuelve un perfil de administrador.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve el perfil de administrador"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes"),
    @ApiResponse(responseCode = "404", description = "No encontrado: no existe")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/{id}")
  ResponseEntity<AdminProfileDto> getById(
      @Parameter(description = "Identificador del perfil de administrador.") @PathVariable
          Integer id);

  /**
   * POST /api/v1/admin-profiles: crea un registro. Solo ADMIN.
   *
   * @param dto datos del registro (incluye los ids de sus relaciones).
   * @return 201 con el registro creado, 400 si los datos no son válidos, 404 si alguna relación no
   *     existe o 409 si ya existe un registro equivalente.
   */
  @Operation(
      summary = "Crea un perfil de administrador",
      description = "Crea un perfil de administrador. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Devuelve el perfil de administrador creado"),
    @ApiResponse(
        responseCode = "400",
        description = "Petición no válida: los datos no son válidos"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes"),
    @ApiResponse(responseCode = "404", description = "No encontrado: alguna relación no existe"),
    @ApiResponse(
        responseCode = "409",
        description = "Conflicto: ya existe un perfil de administrador equivalente")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<AdminProfileDto> create(@RequestBody @Valid AdminProfileDto dto);

  /**
   * PUT /api/v1/admin-profiles/{id}: edita un registro completo. Solo ADMIN.
   *
   * @param id identificador del registro.
   * @param dto nuevos datos del registro.
   * @return 200 con el registro actualizado, 400, 404 o 409.
   */
  @Operation(
      summary = "Edita un perfil de administrador completo",
      description = "Edita un perfil de administrador completo. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Devuelve el perfil de administrador actualizado"),
    @ApiResponse(
        responseCode = "400",
        description = "Petición no válida: los datos enviados no cumplen las validaciones"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes"),
    @ApiResponse(
        responseCode = "404",
        description = "No encontrado: el recurso solicitado no existe"),
    @ApiResponse(
        responseCode = "409",
        description = "Conflicto: duplicado, recurso en uso o estado no válido")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{id}")
  ResponseEntity<AdminProfileDto> update(
      @Parameter(description = "Identificador del perfil de administrador.") @PathVariable
          Integer id,
      @RequestBody @Valid AdminProfileDto dto);

  /**
   * DELETE /api/v1/admin-profiles/{id}: borra un registro. Solo ADMIN.
   *
   * @param id identificador del registro.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @Operation(
      summary = "Borra un perfil de administrador",
      description = "Borra un perfil de administrador. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Sin contenido"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes"),
    @ApiResponse(responseCode = "404", description = "No encontrado: no existe"),
    @ApiResponse(responseCode = "409", description = "Conflicto: está en uso")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{id}")
  ResponseEntity<Void> delete(
      @Parameter(description = "Identificador del perfil de administrador.") @PathVariable
          Integer id);
}
