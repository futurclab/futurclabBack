package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.SkillController;
import org.vedruna.futurjob.controller.converter.SkillConverter;
import org.vedruna.futurjob.controller.dto.SkillDto;
import org.vedruna.futurjob.service.SkillService;

/** Implementación de {@link SkillController}: convierte DTO a entidad y delega en el servicio. */
@CrossOrigin
@RestController
@AllArgsConstructor
public class SkillControllerImpl implements SkillController {

  /** Servicio con la lógica de habilidades. */
  private final SkillService skillService;

  /** Converter entre entidad y DTO. */
  private final SkillConverter skillConverter;

  /**
   * Devuelve todas las habilidades.
   *
   * <p>Obtiene los datos del servicio, los convierte a DTO y responde 200.
   *
   * @return respuesta HTTP 200 con la lista de DTOs
   */
  @Override
  public ResponseEntity<List<SkillDto>> getAll() {
    return ResponseEntity.ok(skillConverter.toDtoList(skillService.getAllSkills()));
  }

  /**
   * Devuelve una habilidad por su id.
   *
   * <p>Si no existe, el servicio lanza una excepción que el manejador convierte en 404.
   *
   * @param id identificador de la habilidad
   * @return respuesta HTTP 200 con el DTO de la habilidad
   */
  @Override
  public ResponseEntity<SkillDto> getById(Integer id) {
    return ResponseEntity.ok(skillConverter.toDto(skillService.getSkillById(id)));
  }

  /**
   * Crea una habilidad nueva.
   *
   * <p>Convierte el DTO en entidad, delega en el servicio (que resuelve las relaciones por id) y
   * responde 201.
   *
   * @param dto datos de la habilidad recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 201 con el DTO de la habilidad creada
   */
  @Override
  public ResponseEntity<SkillDto> create(SkillDto dto) {
    SkillDto created = skillConverter.toDto(skillService.createSkill(skillConverter.toEntity(dto)));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * Edita la habilidad completo.
   *
   * <p>Delega en el servicio, que sustituye todos los campos del registro existente, y responde
   * 200.
   *
   * @param id identificador de la habilidad
   * @param dto datos de la habilidad recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 200 con el DTO de la habilidad actualizada
   */
  @Override
  public ResponseEntity<SkillDto> update(Integer id, SkillDto dto) {
    return ResponseEntity.ok(
        skillConverter.toDto(skillService.updateSkill(id, skillConverter.toEntity(dto))));
  }

  /**
   * Borra la habilidad con el id indicado.
   *
   * <p>Delega en el servicio y responde 204 sin cuerpo.
   *
   * @param id identificador de la habilidad
   * @return respuesta HTTP 204 sin contenido
   */
  @Override
  public ResponseEntity<Void> delete(Integer id) {
    skillService.deleteSkill(id);
    return ResponseEntity.noContent().build();
  }
}
