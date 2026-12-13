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
import org.vedruna.futurjob.controller.dto.CycleDto;

/**
 * Endpoints de administración de ciclos formativos. Las lecturas las puede hacer cualquier usuario
 * autenticado; crear, editar y borrar solo el rol ADMIN.
 */
@Tag(name = "Cycles", description = "Gestión de ciclos formativos")
@Validated
@RequestMapping("/api/v1/cycles")
public interface CycleController {

  /**
   * GET /api/v1/cycles: devuelve todos los ciclos.
   *
   * @return 200 con la lista de ciclos.
   */
  @Operation(summary = "Devuelve todos los ciclos", description = "Devuelve todos los ciclos.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la lista de ciclos"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido")
  })
  @GetMapping
  ResponseEntity<List<CycleDto>> getAll();

  /**
   * GET /api/v1/cycles/{id}: devuelve un ciclo.
   *
   * @param id identificador del ciclo.
   * @return 200 con el ciclo, o 404 si no existe.
   */
  @Operation(summary = "Devuelve un ciclo", description = "Devuelve un ciclo.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve el ciclo"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(responseCode = "404", description = "No encontrado: no existe")
  })
  @GetMapping("/{id}")
  ResponseEntity<CycleDto> getById(
      @Parameter(description = "Identificador del ciclo.") @PathVariable Integer id);

  /**
   * POST /api/v1/cycles: crea un ciclo. Solo ADMIN.
   *
   * @param dto datos del ciclo (incluye el id de su rama).
   * @return 201 con el ciclo creado, 400 si los datos no son válidos, 404 si la rama no existe o
   *     409 si el nombre existe.
   */
  @Operation(summary = "Crea un ciclo", description = "Crea un ciclo. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Devuelve el ciclo creado"),
    @ApiResponse(
        responseCode = "400",
        description = "Petición no válida: los datos no son válidos"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes"),
    @ApiResponse(responseCode = "404", description = "No encontrado: la rama no existe"),
    @ApiResponse(responseCode = "409", description = "Conflicto: el nombre existe")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<CycleDto> create(@RequestBody @Valid CycleDto dto);

  /**
   * PUT /api/v1/cycles/{id}: edita un ciclo completo. Solo ADMIN.
   *
   * @param id identificador del ciclo.
   * @param dto nuevos datos del ciclo.
   * @return 200 con el ciclo actualizado, 400, 404 o 409.
   */
  @Operation(
      summary = "Edita un ciclo completo",
      description = "Edita un ciclo completo. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve el ciclo actualizado"),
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
  ResponseEntity<CycleDto> update(
      @Parameter(description = "Identificador del ciclo.") @PathVariable Integer id,
      @RequestBody @Valid CycleDto dto);

  /**
   * DELETE /api/v1/cycles/{id}: borra un ciclo. Solo ADMIN.
   *
   * @param id identificador del ciclo.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @Operation(summary = "Borra un ciclo", description = "Borra un ciclo. Solo ADMIN.")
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
      @Parameter(description = "Identificador del ciclo.") @PathVariable Integer id);
}
