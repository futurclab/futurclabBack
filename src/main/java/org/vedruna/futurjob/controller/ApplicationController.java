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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.vedruna.futurjob.controller.dto.ApplicationDto;
import org.vedruna.futurjob.controller.dto.ApplicationStatusUpdateDto;
import org.vedruna.futurjob.persistance.model.UserEntity;

/**
 * Endpoints de administración de solicitudes. Contienen datos sensibles, así que todos los
 * endpoints son solo para el rol ADMIN.
 */
@Tag(name = "Applications", description = "Gestión de solicitudes de estudiantes a ofertas")
@Validated
@RequestMapping("/api/v1/applications")
public interface ApplicationController {

  /**
   * GET /api/v1/applications: devuelve todos los registros.
   *
   * @return 200 con la lista.
   */
  @Operation(
      summary = "Devuelve todas las solicitudes",
      description = "Devuelve todas las solicitudes.")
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
  ResponseEntity<List<ApplicationDto>> getAll();

  /**
   * GET /api/v1/applications/{id}: devuelve un registro.
   *
   * @param id identificador del registro.
   * @return 200 con el registro, o 404 si no existe.
   */
  @Operation(summary = "Devuelve una solicitud", description = "Devuelve una solicitud.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la solicitud"),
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
  ResponseEntity<ApplicationDto> getById(
      @Parameter(description = "Identificador de la solicitud.") @PathVariable Integer id);

  /**
   * POST /api/v1/applications: crea un registro. Solo ADMIN.
   *
   * @param dto datos del registro (incluye los ids de sus relaciones).
   * @return 201 con el registro creado, 400 si los datos no son válidos, 404 si alguna relación no
   *     existe o 409 si ya existe un registro equivalente.
   */
  @Operation(summary = "Crea una solicitud", description = "Crea una solicitud. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Devuelve la solicitud creada"),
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
        description = "Conflicto: ya existe una solicitud equivalente")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<ApplicationDto> create(@RequestBody @Valid ApplicationDto dto);

  /**
   * PUT /api/v1/applications/{id}: edita un registro completo. Solo ADMIN.
   *
   * @param id identificador del registro.
   * @param dto nuevos datos del registro.
   * @return 200 con el registro actualizado, 400, 404 o 409.
   */
  @Operation(
      summary = "Edita una solicitud completa",
      description = "Edita una solicitud completa. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la solicitud actualizada"),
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
  ResponseEntity<ApplicationDto> update(
      @Parameter(description = "Identificador de la solicitud.") @PathVariable Integer id,
      @RequestBody @Valid ApplicationDto dto);

  /**
   * DELETE /api/v1/applications/{id}: borra un registro. Solo ADMIN.
   *
   * @param id identificador del registro.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @Operation(summary = "Borra una solicitud", description = "Borra una solicitud. Solo ADMIN.")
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
      @Parameter(description = "Identificador de la solicitud.") @PathVariable Integer id);

  /**
   * PUT /api/v1/applications/{id}/status: la empresa dueña de la oferta (o un admin) acepta o
   * rechaza una solicitud pendiente. No exige un rol concreto: la comprobación de que el usuario es
   * la empresa dueña de la oferta se hace en el servicio.
   *
   * @param id identificador de la solicitud.
   * @param dto nuevo estado ({@code ACEPTADA} o {@code RECHAZADA}).
   * @param user usuario autenticado, inyectado por Spring Security.
   * @return 200 con la solicitud actualizada, 400 si el estado no es válido, 403 si no es la
   *     empresa dueña de la oferta, 404 si no existe o 409 si ya estaba respondida.
   */
  @Operation(
      summary = "Acepta o rechaza una solicitud",
      description =
          "La empresa dueña de la oferta (o un admin) acepta o rechaza una solicitud pendiente. No exige un rol concreto: la comprobación de que el usuario es la empresa dueña de la oferta se hace en el servicio.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la solicitud actualizada"),
    @ApiResponse(responseCode = "400", description = "Petición no válida: el estado no es válido"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: no es la empresa dueña de la oferta"),
    @ApiResponse(responseCode = "404", description = "No encontrado: no existe"),
    @ApiResponse(responseCode = "409", description = "Conflicto: ya estaba respondida")
  })
  @PutMapping("/{id}/status")
  ResponseEntity<ApplicationDto> respond(
      @Parameter(description = "Identificador de la solicitud.") @PathVariable Integer id,
      @RequestBody @Valid ApplicationStatusUpdateDto dto,
      @Parameter(hidden = true) @AuthenticationPrincipal UserEntity user);
}
