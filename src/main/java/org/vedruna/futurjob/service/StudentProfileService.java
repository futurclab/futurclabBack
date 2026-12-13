package org.vedruna.futurjob.service;

import java.util.List;
import java.util.Set;
import org.vedruna.futurjob.controller.dto.StudentProfileDto;

/** Lógica de negocio de los perfiles de estudiante. */
public interface StudentProfileService {

  /**
   * Devuelve todos los perfiles de estudiante.
   *
   * @return lista de perfiles en formato DTO.
   */
  List<StudentProfileDto> getAllStudentProfiles();

  /**
   * Busca un perfil de estudiante por su id.
   *
   * @param id identificador del perfil.
   * @return perfil encontrado en formato DTO.
   */
  StudentProfileDto getStudentProfileById(Integer id);

  /**
   * Crea un perfil de estudiante.
   *
   * @param profile datos del perfil.
   * @param userId id del usuario propietario.
   * @param cycleId id del ciclo.
   * @param centerId id del centro.
   * @param skillIds ids de las habilidades.
   * @return perfil creado en formato DTO.
   */
  StudentProfileDto createStudentProfile(
      org.vedruna.futurjob.persistance.model.StudentProfileEntity profile,
      Integer userId,
      Integer cycleId,
      Integer centerId,
      Set<Integer> skillIds);

  /**
   * Actualiza un perfil de estudiante.
   *
   * @param id identificador del perfil.
   * @param profile nuevos datos.
   * @param userId id del usuario propietario.
   * @param cycleId id del ciclo.
   * @param centerId id del centro.
   * @param skillIds ids de las habilidades.
   * @return perfil actualizado en formato DTO.
   */
  StudentProfileDto updateStudentProfile(
      Integer id,
      org.vedruna.futurjob.persistance.model.StudentProfileEntity profile,
      Integer userId,
      Integer cycleId,
      Integer centerId,
      Set<Integer> skillIds);

  /**
   * Borra un perfil de estudiante.
   *
   * @param id identificador del perfil.
   */
  void deleteStudentProfile(Integer id);
}
