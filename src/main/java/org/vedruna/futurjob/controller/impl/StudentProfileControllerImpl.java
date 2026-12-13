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

  private final StudentProfileService studentProfileService;
  private final StudentProfileConverter studentProfileConverter;

  @Override
  public ResponseEntity<List<StudentProfileDto>> getAll() {
    return ResponseEntity.ok(studentProfileService.getAllStudentProfiles());
  }

  @Override
  public ResponseEntity<StudentProfileDto> getById(Integer id) {
    return ResponseEntity.ok(studentProfileService.getStudentProfileById(id));
  }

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

  @Override
  public ResponseEntity<Void> delete(Integer id) {
    studentProfileService.deleteStudentProfile(id);
    return ResponseEntity.noContent().build();
  }
}
