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
import org.vedruna.futurjob.controller.dto.StudentProfileDto;

/**
 * Endpoints de administración de perfiles de estudiante. Contienen datos personales, así que todos
 * son solo para el rol ADMIN.
 */
@Tag(name = "StudentProfiles", description = "Gestión de perfiles de estudiante")
@Validated
@RequestMapping("/api/v1/student-profiles")
public interface StudentProfileController {

  /**
   * GET /api/v1/student-profiles: devuelve todos los perfiles. Solo ADMIN.
   *
   * @return 200 con la lista de perfiles.
   */
  @Operation(
      summary = "Devuelve todos los perfiles",
      description = "Devuelve todos los perfiles. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la lista de perfiles"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping
  ResponseEntity<List<StudentProfileDto>> getAll();

  /**
   * GET /api/v1/student-profiles/{id}: devuelve un perfil. Solo ADMIN.
   *
   * @param id identificador del perfil.
   * @return 200 con el perfil, o 404 si no existe.
   */
  @Operation(summary = "Devuelve un perfil", description = "Devuelve un perfil. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve el perfil"),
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
  ResponseEntity<StudentProfileDto> getById(
      @Parameter(description = "Identificador del perfil.") @PathVariable Integer id);

  /**
   * POST /api/v1/student-profiles: crea un perfil. Solo ADMIN.
   *
   * @param dto datos del perfil (incluye los ids de usuario, ciclo, centro y habilidades).
   * @return 201 con el perfil creado, 400 si los datos no son válidos, 404 si alguna relación no
   *     existe o 409 si el usuario ya tiene perfil.
   */
  @Operation(summary = "Crea un perfil", description = "Crea un perfil. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Devuelve el perfil creado"),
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
    @ApiResponse(responseCode = "409", description = "Conflicto: el usuario ya tiene perfil")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<StudentProfileDto> create(@RequestBody @Valid StudentProfileDto dto);

  /**
   * PUT /api/v1/student-profiles/{id}: edita un perfil completo. Solo ADMIN.
   *
   * @param id identificador del perfil.
   * @param dto nuevos datos del perfil.
   * @return 200 con el perfil actualizado, 400, 404 o 409.
   */
  @Operation(
      summary = "Edita un perfil completo",
      description = "Edita un perfil completo. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve el perfil actualizado"),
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
  ResponseEntity<StudentProfileDto> update(
      @Parameter(description = "Identificador del perfil.") @PathVariable Integer id,
      @RequestBody @Valid StudentProfileDto dto);

  /**
   * DELETE /api/v1/student-profiles/{id}: borra un perfil. Solo ADMIN.
   *
   * @param id identificador del perfil.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @Operation(summary = "Borra un perfil", description = "Borra un perfil. Solo ADMIN.")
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
      @Parameter(description = "Identificador del perfil.") @PathVariable Integer id);
}
