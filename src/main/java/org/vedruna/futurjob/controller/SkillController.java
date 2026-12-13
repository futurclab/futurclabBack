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
import org.vedruna.futurjob.controller.dto.SkillDto;

/**
 * Endpoints de administración de habilidades. Las lecturas las puede hacer cualquier usuario
 * autenticado; crear, editar y borrar solo el rol ADMIN.
 */
@Tag(name = "Skills", description = "Gestión de habilidades")
@Validated
@RequestMapping("/api/v1/skills")
public interface SkillController {

  /**
   * GET /api/v1/skills: devuelve todas las habilidades.
   *
   * @return 200 con la lista de habilidades.
   */
  @Operation(
      summary = "Devuelve todas las habilidades",
      description = "Devuelve todas las habilidades.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la lista de habilidades"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido")
  })
  @GetMapping
  ResponseEntity<List<SkillDto>> getAll();

  /**
   * GET /api/v1/skills/{id}: devuelve una habilidad.
   *
   * @param id identificador de la habilidad.
   * @return 200 con la habilidad, o 404 si no existe.
   */
  @Operation(summary = "Devuelve una habilidad", description = "Devuelve una habilidad.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la habilidad"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(responseCode = "404", description = "No encontrado: no existe")
  })
  @GetMapping("/{id}")
  ResponseEntity<SkillDto> getById(
      @Parameter(description = "Identificador de la habilidad.") @PathVariable Integer id);

  /**
   * POST /api/v1/skills: crea una habilidad. Solo ADMIN.
   *
   * @param dto datos de la habilidad.
   * @return 201 con la habilidad creada, 400 si los datos no son válidos o 409 si el nombre existe.
   */
  @Operation(summary = "Crea una habilidad", description = "Crea una habilidad. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Devuelve la habilidad creada"),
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
  ResponseEntity<SkillDto> create(@RequestBody @Valid SkillDto dto);

  /**
   * PUT /api/v1/skills/{id}: edita una habilidad completo. Solo ADMIN.
   *
   * @param id identificador de la habilidad.
   * @param dto nuevos datos de la habilidad.
   * @return 200 con la habilidad actualizada, 400, 404 o 409.
   */
  @Operation(
      summary = "Edita una habilidad completa",
      description = "Edita una habilidad completa. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la habilidad actualizada"),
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
  ResponseEntity<SkillDto> update(
      @Parameter(description = "Identificador de la habilidad.") @PathVariable Integer id,
      @RequestBody @Valid SkillDto dto);

  /**
   * DELETE /api/v1/skills/{id}: borra una habilidad. Solo ADMIN.
   *
   * @param id identificador de la habilidad.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @Operation(summary = "Borra una habilidad", description = "Borra una habilidad. Solo ADMIN.")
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
      @Parameter(description = "Identificador de la habilidad.") @PathVariable Integer id);
}
