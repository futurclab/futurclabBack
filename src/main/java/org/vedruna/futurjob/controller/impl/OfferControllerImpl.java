package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.OfferController;
import org.vedruna.futurjob.controller.converter.ApplicationConverter;
import org.vedruna.futurjob.controller.converter.OfferConverter;
import org.vedruna.futurjob.controller.dto.ApplicationDto;
import org.vedruna.futurjob.controller.dto.ApplyRequestDto;
import org.vedruna.futurjob.controller.dto.OfferDto;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.service.ApplicationService;
import org.vedruna.futurjob.service.OfferService;

/**
 * Implementación de {@link OfferController}: convierte DTO a entidad y delega en el servicio,
 * pasándole los ids de las relaciones.
 */
@CrossOrigin
@RestController
@AllArgsConstructor
public class OfferControllerImpl implements OfferController {

  /** Servicio con la lógica de ofertas. */
  private final OfferService offerService;

  /** Converter entre entidad y DTO. */
  private final OfferConverter offerConverter;

  /** Servicio con la lógica de solicitudes, usado para postularse a una oferta. */
  private final ApplicationService applicationService;

  /** Converter entre solicitudes y sus DTOs. */
  private final ApplicationConverter applicationConverter;

  /**
   * Devuelve todas las ofertas.
   *
   * <p>Obtiene los datos del servicio, los convierte a DTO y responde 200.
   *
   * @return respuesta HTTP 200 con la lista de DTOs
   */
  @Override
  public ResponseEntity<List<OfferDto>> getAll() {
    return ResponseEntity.ok(offerConverter.toDtoList(offerService.getAllOffers()));
  }

  /**
   * Devuelve una oferta por su id.
   *
   * <p>Si no existe, el servicio lanza una excepción que el manejador convierte en 404.
   *
   * @param id identificador de la oferta
   * @return respuesta HTTP 200 con el DTO de la oferta
   */
  @Override
  public ResponseEntity<OfferDto> getById(Integer id) {
    return ResponseEntity.ok(offerConverter.toDto(offerService.getOfferById(id)));
  }

  /**
   * Crea una oferta nueva.
   *
   * <p>Convierte el DTO en entidad, delega en el servicio (que resuelve las relaciones por id) y
   * responde 201.
   *
   * @param dto datos de la oferta recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 201 con el DTO de la oferta creada
   */
  @Override
  public ResponseEntity<OfferDto> create(OfferDto dto) {
    OfferDto created =
        offerConverter.toDto(
            offerService.createOffer(
                offerConverter.toEntity(dto), dto.getBranchId(), dto.getCompanyId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * Edita la oferta completo.
   *
   * <p>Delega en el servicio, que sustituye todos los campos del registro existente, y responde
   * 200.
   *
   * @param id identificador de la oferta
   * @param dto datos de la oferta recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 200 con el DTO de la oferta actualizada
   */
  @Override
  public ResponseEntity<OfferDto> update(Integer id, OfferDto dto) {
    return ResponseEntity.ok(
        offerConverter.toDto(
            offerService.updateOffer(
                id, offerConverter.toEntity(dto), dto.getBranchId(), dto.getCompanyId())));
  }

  /**
   * Borra la oferta con el id indicado.
   *
   * <p>Delega en el servicio y responde 204 sin cuerpo.
   *
   * @param id identificador de la oferta
   * @return respuesta HTTP 204 sin contenido
   */
  @Override
  public ResponseEntity<Void> delete(Integer id) {
    offerService.deleteOffer(id);
    return ResponseEntity.noContent().build();
  }

  /**
   * Devuelve las ofertas abiertas y aprobadas.
   *
   * @return respuesta HTTP 200 con la lista de ofertas.
   */
  @Override
  public ResponseEntity<List<OfferDto>> getOpen() {
    return ResponseEntity.ok(offerConverter.toDtoList(offerService.getOpenOffers()));
  }

  /**
   * Postula al estudiante autenticado a una oferta.
   *
   * @param id identificador de la oferta.
   * @param dto mensaje del estudiante.
   * @param user usuario autenticado.
   * @return respuesta HTTP 201 con la solicitud creada.
   */
  @Override
  public ResponseEntity<ApplicationDto> apply(Integer id, ApplyRequestDto dto, UserEntity user) {
    ApplicationDto created =
        applicationConverter.toDto(applicationService.applyToOffer(user, id, dto.getMessage()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }
}
