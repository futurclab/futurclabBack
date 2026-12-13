package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.CenterController;
import org.vedruna.futurjob.controller.converter.CenterConverter;
import org.vedruna.futurjob.controller.dto.CenterDto;
import org.vedruna.futurjob.service.CenterService;

/** Implementación de {@link CenterController}: convierte DTO a entidad y delega en el servicio. */
@CrossOrigin
@RestController
@AllArgsConstructor
public class CenterControllerImpl implements CenterController {

  /** Servicio con la lógica de centros. */
  private final CenterService centerService;

  /** Converter entre entidad y DTO. */
  private final CenterConverter centerConverter;

  /**
   * Devuelve todos los centros.
   *
   * <p>Obtiene los datos del servicio, los convierte a DTO y responde 200.
   *
   * @return respuesta HTTP 200 con la lista de DTOs
   */
  @Override
  public ResponseEntity<List<CenterDto>> getAll() {
    return ResponseEntity.ok(centerConverter.toDtoList(centerService.getAllCenters()));
  }

  /**
   * Devuelve un centro por su id.
   *
   * <p>Si no existe, el servicio lanza una excepción que el manejador convierte en 404.
   *
   * @param id identificador del centro
   * @return respuesta HTTP 200 con el DTO del centro
   */
  @Override
  public ResponseEntity<CenterDto> getById(Integer id) {
    return ResponseEntity.ok(centerConverter.toDto(centerService.getCenterById(id)));
  }

  /**
   * Crea un centro nuevo.
   *
   * <p>Convierte el DTO en entidad, delega en el servicio (que resuelve las relaciones por id) y
   * responde 201.
   *
   * @param dto datos del centro recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 201 con el DTO del centro creado
   */
  @Override
  public ResponseEntity<CenterDto> create(CenterDto dto) {
    CenterDto created =
        centerConverter.toDto(centerService.createCenter(centerConverter.toEntity(dto)));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * Edita el centro completo.
   *
   * <p>Delega en el servicio, que sustituye todos los campos del registro existente, y responde
   * 200.
   *
   * @param id identificador del centro
   * @param dto datos del centro recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 200 con el DTO del centro actualizado
   */
  @Override
  public ResponseEntity<CenterDto> update(Integer id, CenterDto dto) {
    return ResponseEntity.ok(
        centerConverter.toDto(centerService.updateCenter(id, centerConverter.toEntity(dto))));
  }

  /**
   * Borra el centro con el id indicado.
   *
   * <p>Delega en el servicio y responde 204 sin cuerpo.
   *
   * @param id identificador del centro
   * @return respuesta HTTP 204 sin contenido
   */
  @Override
  public ResponseEntity<Void> delete(Integer id) {
    centerService.deleteCenter(id);
    return ResponseEntity.noContent().build();
  }
}
