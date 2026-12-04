package org.vedruna.futurjob.service;

import java.util.List;
import java.util.Optional;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;

public interface StudentProfileService {

  List<StudentProfileEntity> getAllStudentProfiles();

  Optional<StudentProfileEntity> getStudentProfileById(Integer id);

  StudentProfileEntity createStudentProfile(StudentProfileEntity studentProfile);

  StudentProfileEntity updateStudentProfile(Integer id, StudentProfileEntity studentProfile);

  void deleteStudentProfile(Integer id);
}
