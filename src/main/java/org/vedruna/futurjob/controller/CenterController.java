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
import org.vedruna.futurjob.controller.dto.CenterDto;

/**
 * Endpoints de administración de centros educativos. Las lecturas las puede hacer cualquier usuario
 * autenticado; crear, editar y borrar solo el rol ADMIN.
 */
@Tag(name = "Centers", description = "Gestión de centros educativos")
@Validated
@RequestMapping("/api/v1/centers")
public interface CenterController {

  /**
   * GET /api/v1/centers: devuelve todos los centros.
   *
   * @return 200 con la lista de centros.
   */
  @Operation(summary = "Devuelve todos los centros", description = "Devuelve todos los centros.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la lista de centros"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido")
  })
  @GetMapping
  ResponseEntity<List<CenterDto>> getAll();

  /**
   * GET /api/v1/centers/{id}: devuelve un centro.
   *
   * @param id identificador del centro.
   * @return 200 con el centro, o 404 si no existe.
   */
  @Operation(summary = "Devuelve un centro", description = "Devuelve un centro.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve el centro"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(responseCode = "404", description = "No encontrado: no existe")
  })
  @GetMapping("/{id}")
  ResponseEntity<CenterDto> getById(
      @Parameter(description = "Identificador del centro.") @PathVariable Integer id);

  /**
   * POST /api/v1/centers: crea un centro. Solo ADMIN.
   *
   * @param dto datos del centro.
   * @return 201 con el centro creado, 400 si los datos no son válidos o 409 si el nombre existe.
   */
  @Operation(summary = "Crea un centro", description = "Crea un centro. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Devuelve el centro creado"),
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
  ResponseEntity<CenterDto> create(@RequestBody @Valid CenterDto dto);

  /**
   * PUT /api/v1/centers/{id}: edita un centro completo. Solo ADMIN.
   *
   * @param id identificador del centro.
   * @param dto nuevos datos del centro.
   * @return 200 con el centro actualizado, 400, 404 o 409.
   */
  @Operation(
      summary = "Edita un centro completo",
      description = "Edita un centro completo. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve el centro actualizado"),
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
  ResponseEntity<CenterDto> update(
      @Parameter(description = "Identificador del centro.") @PathVariable Integer id,
      @RequestBody @Valid CenterDto dto);

  /**
   * DELETE /api/v1/centers/{id}: borra un centro. Solo ADMIN.
   *
   * @param id identificador del centro.
   * @return 204 sin contenido, o 404 si no existe.
   */
  @Operation(summary = "Borra un centro", description = "Borra un centro. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Sin contenido"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes"),
    @ApiResponse(responseCode = "404", description = "No encontrado: no existe")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{id}")
  ResponseEntity<Void> delete(
      @Parameter(description = "Identificador del centro.") @PathVariable Integer id);
}
