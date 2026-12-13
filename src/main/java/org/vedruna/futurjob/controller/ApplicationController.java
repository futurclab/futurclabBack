package org.vedruna.futurjob.controller;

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
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping
  ResponseEntity<List<ApplicationDto>> getAll();

  /**
   * GET /api/v1/applications/{id}: devuelve un registro.
   *
   * @param id identificador del registro.
   * @return 200 con el registro, o 404 si no existe.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/{id}")
  ResponseEntity<ApplicationDto> getById(@PathVariable Integer id);

  /**
   * POST /api/v1/applications: crea un registro. Solo ADMIN.
   *
   * @param dto datos del registro (incluye los ids de sus relaciones).
   * @return 201 con el registro creado, 400 si los datos no son válidos, 404 si alguna relación no
   *     existe o 409 si ya existe un registro equivalente.
   */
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
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{id}")
  ResponseEntity<ApplicationDto> update(
      @PathVariable Integer id, @RequestBody @Valid ApplicationDto dto);

  /**
   * DELETE /api/v1/applications/{id}: borra un registro. Solo ADMIN.
   *
   * @param id identificador del registro.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{id}")
  ResponseEntity<Void> delete(@PathVariable Integer id);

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
  @PutMapping("/{id}/status")
  ResponseEntity<ApplicationDto> respond(
      @PathVariable Integer id,
      @RequestBody @Valid ApplicationStatusUpdateDto dto,
      @AuthenticationPrincipal UserEntity user);
}
