package org.vedruna.futurjob.service.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.futurjob.controller.converter.StudentProfileConverter;
import org.vedruna.futurjob.controller.dto.StudentProfileDto;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.SkillEntity;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;
import org.vedruna.futurjob.persistance.repository.CenterRepository;
import org.vedruna.futurjob.persistance.repository.CycleRepository;
import org.vedruna.futurjob.persistance.repository.SkillRepository;
import org.vedruna.futurjob.persistance.repository.StudentProfileRepository;
import org.vedruna.futurjob.persistance.repository.UserRepository;
import org.vedruna.futurjob.service.StudentProfileService;

/** Implementación de la lógica de negocio de los perfiles de estudiante. */
@Slf4j
@Service
@AllArgsConstructor
public class StudentProfileServiceImpl implements StudentProfileService {

  /** Repositorio de perfiles de estudiante. */
  private final StudentProfileRepository studentProfileRepository;

  /** Repositorio de usuarios, para comprobar que existe el usuario del perfil. */
  private final UserRepository userRepository;

  /** Repositorio de ciclos, para comprobar que existe el ciclo del estudiante. */
  private final CycleRepository cycleRepository;

  /** Repositorio de centros, para comprobar que existe el centro del estudiante. */
  private final CenterRepository centerRepository;

  /** Repositorio de habilidades, para resolver las habilidades del estudiante por sus ids. */
  private final SkillRepository skillRepository;

  /** Converter entre entidad y DTO de perfil de estudiante. */
  private final StudentProfileConverter studentProfileConverter;

  /**
   * Devuelve todos los perfiles de estudiante.
   *
   * @return lista con todos los perfiles de estudiante (como DTO)
   */
  @Override
  @Transactional(readOnly = true)
  public List<StudentProfileDto> getAllStudentProfiles() {
    log.info("Listando todos los perfiles de estudiante");
    return studentProfileConverter.toDtoList(studentProfileRepository.findAll());
  }

  /**
   * Busca un perfil de estudiante por su identificador.
   *
   * @param id identificador del perfil de estudiante
   * @return el perfil de estudiante encontrado (como DTO)
   * @throws ResourceNotFoundException si no existe un perfil de estudiante con ese id
   */
  @Override
  @Transactional(readOnly = true)
  public StudentProfileDto getStudentProfileById(Integer id) {
    log.info("Buscando el perfil de estudiante con id {}", id);
    StudentProfileEntity profile =
        studentProfileRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Perfil de estudiante", id));
    return studentProfileConverter.toDto(profile);
  }

  /**
   * Crea un perfil de estudiante nuevo.
   *
   * <p>Lógica: rechaza la operación si el usuario ya tiene otro perfil de estudiante; busca por id
   * el usuario, el ciclo, el centro y las habilidades y los asigna; y guarda el registro.
   *
   * @param profile datos del perfil de estudiante (los campos a guardar)
   * @param userId id del usuario propietario
   * @param cycleId id del ciclo formativo
   * @param centerId id del centro educativo
   * @param skillIds ids de las habilidades (puede ser nulo o vacío)
   * @return el perfil de estudiante guardado (como DTO)
   * @throws DuplicateResourceException si el usuario ya tiene otro perfil de estudiante
   * @throws ResourceNotFoundException si no existe el usuario o el ciclo o el centro o las
   *     habilidades
   */
  @Override
  @Transactional
  public StudentProfileDto createStudentProfile(
      StudentProfileEntity profile,
      Integer userId,
      Integer cycleId,
      Integer centerId,
      Set<Integer> skillIds) {
    log.info("Creando el perfil de estudiante para el usuario {}", userId);
    ensureUserHasNoOtherProfile(userId, null);
    assignRelations(profile, userId, cycleId, centerId, skillIds);
    StudentProfileEntity saved = studentProfileRepository.save(profile);
    return studentProfileConverter.toDto(saved);
  }

  /**
   * Edita el perfil de estudiante completo.
   *
   * <p>Lógica: busca el perfil de estudiante existente; rechaza la operación si el usuario ya tiene
   * otro perfil de estudiante; copia los campos recibidos sobre el registro existente; vuelve a
   * asignar por id el usuario, el ciclo, el centro y las habilidades; y guarda los cambios.
   *
   * @param id identificador del perfil de estudiante
   * @param profile datos del perfil de estudiante (los campos a guardar)
   * @param userId id del usuario propietario
   * @param cycleId id del ciclo formativo
   * @param centerId id del centro educativo
   * @param skillIds ids de las habilidades (puede ser nulo o vacío)
   * @return el perfil de estudiante actualizado (como DTO)
   * @throws ResourceNotFoundException si no existe un perfil de estudiante con ese id o no existe
   *     el usuario o el ciclo o el centro o las habilidades
   * @throws DuplicateResourceException si el usuario ya tiene otro perfil de estudiante
   */
  @Override
  @Transactional
  public StudentProfileDto updateStudentProfile(
      Integer id,
      StudentProfileEntity profile,
      Integer userId,
      Integer cycleId,
      Integer centerId,
      Set<Integer> skillIds) {
    log.info("Editando el perfil de estudiante con id {}", id);
    StudentProfileEntity existing =
        studentProfileRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Perfil de estudiante", id));

    ensureUserHasNoOtherProfile(userId, id);
    existing.setName(profile.getName());
    existing.setSurname(profile.getSurname());
    existing.setCvFile(profile.getCvFile());
    existing.setCity(profile.getCity());
    existing.setAvailability(profile.getAvailability());
    existing.setPresentation(profile.getPresentation());
    assignRelations(existing, userId, cycleId, centerId, skillIds);

    StudentProfileEntity saved = studentProfileRepository.save(existing);
    return studentProfileConverter.toDto(saved);
  }

  /**
   * Borra el perfil de estudiante con el id indicado.
   *
   * @param id identificador del perfil de estudiante
   * @throws ResourceNotFoundException si no existe un perfil de estudiante con ese id
   */
  @Override
  @Transactional
  public void deleteStudentProfile(Integer id) {
    log.info("Borrando el perfil de estudiante con id {}", id);
    StudentProfileEntity existing =
        studentProfileRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Perfil de estudiante", id));
    studentProfileRepository.delete(existing);
  }

  /**
   * Comprueba que el usuario no tenga ya otro perfil de estudiante distinto del que se edita.
   *
   * @param userId id del usuario a comprobar
   * @param currentId id del perfil que se está editando, o {@code null} si se está creando
   * @throws DuplicateResourceException si el usuario ya tiene otro perfil de estudiante
   */
  private void ensureUserHasNoOtherProfile(Integer userId, Integer currentId) {
    studentProfileRepository
        .findByUserUserId(userId)
        .filter(found -> !found.getStudentProfileId().equals(currentId))
        .ifPresent(
            found -> {
              throw new DuplicateResourceException(
                  "Perfil de estudiante", "usuario", String.valueOf(userId));
            });
  }

  /**
   * Busca por id el usuario, el ciclo, el centro y las habilidades, y los asigna al perfil.
   *
   * @param profile perfil al que se asignan las relaciones
   * @param userId id del usuario propietario
   * @param cycleId id del ciclo formativo
   * @param centerId id del centro educativo
   * @param skillIds ids de las habilidades (puede ser nulo o vacío)
   * @throws ResourceNotFoundException si alguna de las relaciones no existe
   */
  private void assignRelations(
      StudentProfileEntity profile,
      Integer userId,
      Integer cycleId,
      Integer centerId,
      Set<Integer> skillIds) {
    profile.setUser(
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", userId)));
    profile.setCycle(
        cycleRepository
            .findById(cycleId)
            .orElseThrow(() -> new ResourceNotFoundException("Ciclo", cycleId)));
    profile.setCenter(
        centerRepository
            .findById(centerId)
            .orElseThrow(() -> new ResourceNotFoundException("Centro", centerId)));
    profile.setSkills(findSkills(skillIds));
  }

  /**
   * Busca las habilidades por id.
   *
   * @param skillIds ids de las habilidades; si es nulo o vacío se devuelve un conjunto vacío
   * @return conjunto con las habilidades encontradas
   * @throws ResourceNotFoundException si alguna de las habilidades no existe
   */
  private Set<SkillEntity> findSkills(Set<Integer> skillIds) {
    if (skillIds == null || skillIds.isEmpty()) {
      return new HashSet<>();
    }

    List<SkillEntity> found = skillRepository.findAllById(skillIds);
    if (found.size() != skillIds.size()) {
      throw new ResourceNotFoundException(
          "Alguna de las habilidades indicadas no existe: " + skillIds);
    }
    return new HashSet<>(found);
  }
}
