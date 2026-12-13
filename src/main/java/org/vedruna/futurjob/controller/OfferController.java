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
import org.vedruna.futurjob.controller.dto.ApplyRequestDto;
import org.vedruna.futurjob.controller.dto.OfferDto;
import org.vedruna.futurjob.persistance.model.UserEntity;

/**
 * Endpoints de administración de ofertas. Las lecturas las puede hacer cualquier usuario
 * autenticado; crear, editar y borrar solo el rol ADMIN.
 */
@Tag(name = "Offers", description = "Gestión de ofertas de prácticas")
@Validated
@RequestMapping("/api/v1/offers")
public interface OfferController {

  /**
   * GET /api/v1/offers: devuelve todos los registros.
   *
   * @return 200 con la lista.
   */
  @Operation(summary = "Devuelve todas las ofertas", description = "Devuelve todas las ofertas.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la lista"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido")
  })
  @GetMapping
  ResponseEntity<List<OfferDto>> getAll();

  /**
   * GET /api/v1/offers/{id}: devuelve un registro.
   *
   * @param id identificador del registro.
   * @return 200 con el registro, o 404 si no existe.
   */
  @Operation(summary = "Devuelve una oferta", description = "Devuelve una oferta.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la oferta"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(responseCode = "404", description = "No encontrado: no existe")
  })
  @GetMapping("/{id}")
  ResponseEntity<OfferDto> getById(
      @Parameter(description = "Identificador de la oferta.") @PathVariable Integer id);

  /**
   * POST /api/v1/offers: crea un registro. Solo ADMIN.
   *
   * @param dto datos del registro (incluye los ids de sus relaciones).
   * @return 201 con el registro creado, 400 si los datos no son válidos, 404 si alguna relación no
   *     existe o 409 si ya existe un registro equivalente.
   */
  @Operation(summary = "Crea una oferta", description = "Crea una oferta. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Devuelve la oferta creada"),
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
    @ApiResponse(responseCode = "409", description = "Conflicto: ya existe una oferta equivalente")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<OfferDto> create(@RequestBody @Valid OfferDto dto);

  /**
   * PUT /api/v1/offers/{id}: edita un registro completo. Solo ADMIN.
   *
   * @param id identificador del registro.
   * @param dto nuevos datos del registro.
   * @return 200 con el registro actualizado, 400, 404 o 409.
   */
  @Operation(
      summary = "Edita una oferta completa",
      description = "Edita una oferta completa. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la oferta actualizada"),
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
  ResponseEntity<OfferDto> update(
      @Parameter(description = "Identificador de la oferta.") @PathVariable Integer id,
      @RequestBody @Valid OfferDto dto);

  /**
   * DELETE /api/v1/offers/{id}: borra un registro. Solo ADMIN.
   *
   * @param id identificador del registro.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @Operation(summary = "Borra una oferta", description = "Borra una oferta. Solo ADMIN.")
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
      @Parameter(description = "Identificador de la oferta.") @PathVariable Integer id);

  /**
   * GET /api/v1/offers/open: devuelve las ofertas abiertas y aprobadas por la moderación, que son
   * las que se muestran en la página de ofertas.
   *
   * @return 200 con la lista.
   */
  @Operation(
      summary = "Devuelve las ofertas abiertas y aprobadas",
      description =
          "Devuelve las ofertas abiertas y aprobadas por la moderación, que son las que se muestran en la página de ofertas.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la lista"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido")
  })
  @GetMapping("/open")
  ResponseEntity<List<OfferDto>> getOpen();

  /**
   * POST /api/v1/offers/{id}/apply: el estudiante autenticado se postula a una oferta. El
   * estudiante sale del token, no del cuerpo de la petición.
   *
   * @param id identificador de la oferta.
   * @param dto mensaje del estudiante.
   * @param user usuario autenticado, inyectado por Spring Security.
   * @return 201 con la solicitud creada, 400 si el mensaje no es válido, 404 si la oferta no existe
   *     o el usuario no tiene perfil de estudiante, o 409 si la oferta no está abierta o ya se
   *     había postulado.
   */
  @Operation(
      summary = "Postula al estudiante autenticado a una oferta",
      description =
          "El estudiante autenticado se postula a una oferta. El estudiante sale del token, no del cuerpo de la petición.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Devuelve la solicitud creada"),
    @ApiResponse(responseCode = "400", description = "Petición no válida: el mensaje no es válido"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "404",
        description =
            "No encontrado: la oferta no existe o el usuario no tiene perfil de estudiante"),
    @ApiResponse(
        responseCode = "409",
        description = "Conflicto: la oferta no está abierta o ya se había postulado")
  })
  @PostMapping("/{id}/apply")
  ResponseEntity<ApplicationDto> apply(
      @Parameter(description = "Identificador de la oferta.") @PathVariable Integer id,
      @RequestBody @Valid ApplyRequestDto dto,
      @Parameter(hidden = true) @AuthenticationPrincipal UserEntity user);
}
