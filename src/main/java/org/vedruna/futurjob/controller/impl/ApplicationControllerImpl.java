package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.ApplicationController;
import org.vedruna.futurjob.controller.converter.ApplicationConverter;
import org.vedruna.futurjob.controller.dto.ApplicationDto;
import org.vedruna.futurjob.controller.dto.ApplicationStatusUpdateDto;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.service.ApplicationService;

/**
 * Implementación de {@link ApplicationController}: convierte DTO a entidad y delega en el servicio,
 * pasándole los ids de las relaciones.
 */
@CrossOrigin
@RestController
@AllArgsConstructor
public class ApplicationControllerImpl implements ApplicationController {

  /** Servicio con la lógica de solicitudes. */
  private final ApplicationService applicationService;

  /** Converter entre entidad y DTO. */
  private final ApplicationConverter applicationConverter;

  /**
   * Devuelve todas las solicitudes.
   *
   * <p>Obtiene los datos del servicio, los convierte a DTO y responde 200.
   *
   * @return respuesta HTTP 200 con la lista de DTOs
   */
  @Override
  public ResponseEntity<List<ApplicationDto>> getAll() {
    return ResponseEntity.ok(
        applicationConverter.toDtoList(applicationService.getAllApplications()));
  }

  /**
   * Devuelve una solicitud por su id.
   *
   * <p>Si no existe, el servicio lanza una excepción que el manejador convierte en 404.
   *
   * @param id identificador de la solicitud
   * @return respuesta HTTP 200 con el DTO de la solicitud
   */
  @Override
  public ResponseEntity<ApplicationDto> getById(Integer id) {
    return ResponseEntity.ok(applicationConverter.toDto(applicationService.getApplicationById(id)));
  }

  /**
   * Crea una solicitud nueva.
   *
   * <p>Convierte el DTO en entidad, delega en el servicio (que resuelve las relaciones por id) y
   * responde 201.
   *
   * @param dto datos de la solicitud recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 201 con el DTO de la solicitud creada
   */
  @Override
  public ResponseEntity<ApplicationDto> create(ApplicationDto dto) {
    ApplicationDto created =
        applicationConverter.toDto(
            applicationService.createApplication(
                applicationConverter.toEntity(dto), dto.getOfferId(), dto.getStudentId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * Edita la solicitud completo.
   *
   * <p>Delega en el servicio, que sustituye todos los campos del registro existente, y responde
   * 200.
   *
   * @param id identificador de la solicitud
   * @param dto datos de la solicitud recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 200 con el DTO de la solicitud actualizada
   */
  @Override
  public ResponseEntity<ApplicationDto> update(Integer id, ApplicationDto dto) {
    return ResponseEntity.ok(
        applicationConverter.toDto(
            applicationService.updateApplication(
                id, applicationConverter.toEntity(dto), dto.getOfferId(), dto.getStudentId())));
  }

  /**
   * Borra la solicitud con el id indicado.
   *
   * <p>Delega en el servicio y responde 204 sin cuerpo.
   *
   * @param id identificador de la solicitud
   * @return respuesta HTTP 204 sin contenido
   */
  @Override
  public ResponseEntity<Void> delete(Integer id) {
    applicationService.deleteApplication(id);
    return ResponseEntity.noContent().build();
  }

  /**
   * Acepta o rechaza una solicitud. Delega en el servicio la comprobación de propiedad y de estado.
   *
   * @param id identificador de la solicitud.
   * @param dto nuevo estado.
   * @param user usuario autenticado que responde.
   * @return respuesta HTTP 200 con la solicitud actualizada.
   */
  @Override
  public ResponseEntity<ApplicationDto> respond(
      Integer id, ApplicationStatusUpdateDto dto, UserEntity user) {
    return ResponseEntity.ok(
        applicationConverter.toDto(
            applicationService.respondToApplication(user, id, dto.getStatus())));
  }
}
