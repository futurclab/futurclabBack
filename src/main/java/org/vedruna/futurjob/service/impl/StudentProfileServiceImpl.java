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

  private final StudentProfileRepository studentProfileRepository;
  private final UserRepository userRepository;
  private final CycleRepository cycleRepository;
  private final CenterRepository centerRepository;
  private final SkillRepository skillRepository;
  private final StudentProfileConverter studentProfileConverter;

  @Override
  @Transactional(readOnly = true)
  public List<StudentProfileDto> getAllStudentProfiles() {
    log.info("Listando todos los perfiles de estudiante");
    return studentProfileConverter.toDtoList(studentProfileRepository.findAll());
  }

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
