package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.StudentProfileController;
import org.vedruna.futurjob.controller.converter.StudentProfileConverter;
import org.vedruna.futurjob.controller.dto.StudentProfileDto;
import org.vedruna.futurjob.service.StudentProfileService;

/** Implementación del controlador de perfiles de estudiante. */
@CrossOrigin
@RestController
@AllArgsConstructor
public class StudentProfileControllerImpl implements StudentProfileController {

  /** Servicio con la lógica de perfiles de estudiante (devuelve ya los DTOs). */
  private final StudentProfileService studentProfileService;

  /** Converter entre entidad y DTO, usado para pasar el DTO recibido a entidad. */
  private final StudentProfileConverter studentProfileConverter;

  /**
   * Devuelve todos los perfiles de estudiante.
   *
   * <p>Obtiene los datos del servicio, los convierte a DTO y responde 200.
   *
   * @return respuesta HTTP 200 con la lista de DTOs
   */
  @Override
  public ResponseEntity<List<StudentProfileDto>> getAll() {
    return ResponseEntity.ok(studentProfileService.getAllStudentProfiles());
  }

  /**
   * Devuelve un perfil de estudiante por su id.
   *
   * <p>Si no existe, el servicio lanza una excepción que el manejador convierte en 404.
   *
   * @param id identificador del perfil de estudiante
   * @return respuesta HTTP 200 con el DTO del perfil de estudiante
   */
  @Override
  public ResponseEntity<StudentProfileDto> getById(Integer id) {
    return ResponseEntity.ok(studentProfileService.getStudentProfileById(id));
  }

  /**
   * Crea un perfil de estudiante nuevo.
   *
   * <p>Convierte el DTO en entidad, delega en el servicio (que resuelve las relaciones por id) y
   * responde 201.
   *
   * @param dto datos del perfil de estudiante recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 201 con el DTO del perfil de estudiante creado
   */
  @Override
  public ResponseEntity<StudentProfileDto> create(StudentProfileDto dto) {
    StudentProfileDto created =
        studentProfileService.createStudentProfile(
            studentProfileConverter.toEntity(dto),
            dto.getUserId(),
            dto.getCycleId(),
            dto.getCenterId(),
            dto.getSkillIds());

    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * Edita el perfil de estudiante completo.
   *
   * <p>Delega en el servicio, que sustituye todos los campos del registro existente, y responde
   * 200.
   *
   * @param id identificador del perfil de estudiante
   * @param dto datos del perfil de estudiante recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 200 con el DTO del perfil de estudiante actualizado
   */
  @Override
  public ResponseEntity<StudentProfileDto> update(Integer id, StudentProfileDto dto) {
    return ResponseEntity.ok(
        studentProfileService.updateStudentProfile(
            id,
            studentProfileConverter.toEntity(dto),
            dto.getUserId(),
            dto.getCycleId(),
            dto.getCenterId(),
            dto.getSkillIds()));
  }

  /**
   * Borra el perfil de estudiante con el id indicado.
   *
   * <p>Delega en el servicio y responde 204 sin cuerpo.
   *
   * @param id identificador del perfil de estudiante
   * @return respuesta HTTP 204 sin contenido
   */
  @Override
  public ResponseEntity<Void> delete(Integer id) {
    studentProfileService.deleteStudentProfile(id);
    return ResponseEntity.noContent().build();
  }
}
