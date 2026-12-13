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
import org.vedruna.futurjob.controller.dto.RolDto;

/** Endpoints de administración de roles. Todos los endpoints son solo para el rol ADMIN. */
@Tag(name = "Roles", description = "Gestión de roles")
@Validated
@RequestMapping("/api/v1/roles")
public interface RolController {

  /**
   * GET /api/v1/roles: devuelve todos los roles.
   *
   * @return 200 con la lista de roles.
   */
  @Operation(summary = "Devuelve todos los roles", description = "Devuelve todos los roles.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la lista de roles"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping
  ResponseEntity<List<RolDto>> getAll();

  /**
   * GET /api/v1/roles/{id}: devuelve un rol.
   *
   * @param id identificador del rol.
   * @return 200 con el rol, o 404 si no existe.
   */
  @Operation(summary = "Devuelve un rol", description = "Devuelve un rol.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve el rol"),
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
  ResponseEntity<RolDto> getById(
      @Parameter(description = "Identificador del rol.") @PathVariable Integer id);

  /**
   * POST /api/v1/roles: crea un rol. Solo ADMIN.
   *
   * @param dto datos del rol.
   * @return 201 con el rol creado, 400 si los datos no son válidos o 409 si el nombre existe.
   */
  @Operation(summary = "Crea un rol", description = "Crea un rol. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Devuelve el rol creado"),
    @ApiResponse(
        responseCode = "400",
        description = "Petición no válida: los datos no son válidos"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes"),
    @ApiResponse(responseCode = "409", description = "Conflicto: el nombre existe")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<RolDto> create(@RequestBody @Valid RolDto dto);

  /**
   * PUT /api/v1/roles/{id}: edita un rol completo. Solo ADMIN.
   *
   * @param id identificador del rol.
   * @param dto nuevos datos del rol.
   * @return 200 con el rol actualizado, 400, 404 o 409.
   */
  @Operation(summary = "Edita un rol completo", description = "Edita un rol completo. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve el rol actualizado"),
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
  ResponseEntity<RolDto> update(
      @Parameter(description = "Identificador del rol.") @PathVariable Integer id,
      @RequestBody @Valid RolDto dto);

  /**
   * DELETE /api/v1/roles/{id}: borra un rol. Solo ADMIN.
   *
   * @param id identificador del rol.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @Operation(summary = "Borra un rol", description = "Borra un rol. Solo ADMIN.")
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
      @Parameter(description = "Identificador del rol.") @PathVariable Integer id);
}
