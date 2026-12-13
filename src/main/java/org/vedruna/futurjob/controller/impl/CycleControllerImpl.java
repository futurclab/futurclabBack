package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.CycleController;
import org.vedruna.futurjob.controller.converter.CycleConverter;
import org.vedruna.futurjob.controller.dto.CycleDto;
import org.vedruna.futurjob.service.CycleService;

/** Implementación de {@link CycleController}: convierte DTO a entidad y delega en el servicio. */
@CrossOrigin
@RestController
@AllArgsConstructor
public class CycleControllerImpl implements CycleController {

  /** Servicio con la lógica de ciclos. */
  private final CycleService cycleService;

  /** Converter entre entidad y DTO. */
  private final CycleConverter cycleConverter;

  /**
   * Devuelve todos los ciclos.
   *
   * <p>Obtiene los datos del servicio, los convierte a DTO y responde 200.
   *
   * @return respuesta HTTP 200 con la lista de DTOs
   */
  @Override
  public ResponseEntity<List<CycleDto>> getAll() {
    return ResponseEntity.ok(cycleConverter.toDtoList(cycleService.getAllCycles()));
  }

  /**
   * Devuelve un ciclo por su id.
   *
   * <p>Si no existe, el servicio lanza una excepción que el manejador convierte en 404.
   *
   * @param id identificador del ciclo
   * @return respuesta HTTP 200 con el DTO del ciclo
   */
  @Override
  public ResponseEntity<CycleDto> getById(Integer id) {
    return ResponseEntity.ok(cycleConverter.toDto(cycleService.getCycleById(id)));
  }

  /**
   * Crea un ciclo nuevo.
   *
   * <p>Convierte el DTO en entidad, delega en el servicio (que resuelve las relaciones por id) y
   * responde 201.
   *
   * @param dto datos del ciclo recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 201 con el DTO del ciclo creado
   */
  @Override
  public ResponseEntity<CycleDto> create(CycleDto dto) {
    CycleDto created =
        cycleConverter.toDto(
            cycleService.createCycle(cycleConverter.toEntity(dto), dto.getBranchId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * Edita el ciclo completo.
   *
   * <p>Delega en el servicio, que sustituye todos los campos del registro existente, y responde
   * 200.
   *
   * @param id identificador del ciclo
   * @param dto datos del ciclo recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 200 con el DTO del ciclo actualizado
   */
  @Override
  public ResponseEntity<CycleDto> update(Integer id, CycleDto dto) {
    return ResponseEntity.ok(
        cycleConverter.toDto(
            cycleService.updateCycle(id, cycleConverter.toEntity(dto), dto.getBranchId())));
  }

  /**
   * Borra el ciclo con el id indicado.
   *
   * <p>Delega en el servicio y responde 204 sin cuerpo.
   *
   * @param id identificador del ciclo
   * @return respuesta HTTP 204 sin contenido
   */
  @Override
  public ResponseEntity<Void> delete(Integer id) {
    cycleService.deleteCycle(id);
    return ResponseEntity.noContent().build();
  }
}
