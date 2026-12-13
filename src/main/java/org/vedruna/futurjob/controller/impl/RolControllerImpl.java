package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.RolController;
import org.vedruna.futurjob.controller.converter.RolConverter;
import org.vedruna.futurjob.controller.dto.RolDto;
import org.vedruna.futurjob.service.RolService;

/** Implementación de {@link RolController}: convierte DTO a entidad y delega en el servicio. */
@CrossOrigin
@RestController
@AllArgsConstructor
public class RolControllerImpl implements RolController {

  /** Servicio con la lógica de roles. */
  private final RolService rolService;

  /** Converter entre entidad y DTO. */
  private final RolConverter rolConverter;

  /**
   * Devuelve todos los roles.
   *
   * <p>Obtiene los datos del servicio, los convierte a DTO y responde 200.
   *
   * @return respuesta HTTP 200 con la lista de DTOs
   */
  @Override
  public ResponseEntity<List<RolDto>> getAll() {
    return ResponseEntity.ok(rolConverter.toDtoList(rolService.getAllRoles()));
  }

  /**
   * Devuelve un rol por su id.
   *
   * <p>Si no existe, el servicio lanza una excepción que el manejador convierte en 404.
   *
   * @param id identificador del rol
   * @return respuesta HTTP 200 con el DTO del rol
   */
  @Override
  public ResponseEntity<RolDto> getById(Integer id) {
    return ResponseEntity.ok(rolConverter.toDto(rolService.getRolById(id)));
  }

  /**
   * Crea un rol nuevo.
   *
   * <p>Convierte el DTO en entidad, delega en el servicio (que resuelve las relaciones por id) y
   * responde 201.
   *
   * @param dto datos del rol recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 201 con el DTO del rol creado
   */
  @Override
  public ResponseEntity<RolDto> create(RolDto dto) {
    RolDto created = rolConverter.toDto(rolService.createRol(rolConverter.toEntity(dto)));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * Edita el rol completo.
   *
   * <p>Delega en el servicio, que sustituye todos los campos del registro existente, y responde
   * 200.
   *
   * @param id identificador del rol
   * @param dto datos del rol recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 200 con el DTO del rol actualizado
   */
  @Override
  public ResponseEntity<RolDto> update(Integer id, RolDto dto) {
    return ResponseEntity.ok(
        rolConverter.toDto(rolService.updateRol(id, rolConverter.toEntity(dto))));
  }

  /**
   * Borra el rol con el id indicado.
   *
   * <p>Delega en el servicio y responde 204 sin cuerpo.
   *
   * @param id identificador del rol
   * @return respuesta HTTP 204 sin contenido
   */
  @Override
  public ResponseEntity<Void> delete(Integer id) {
    rolService.deleteRol(id);
    return ResponseEntity.noContent().build();
  }
}
