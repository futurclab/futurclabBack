package org.vedruna.futurjob.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;
import org.vedruna.futurjob.persistance.repository.StudentProfileRepository;
import org.vedruna.futurjob.service.StudentProfileService;

@Service
@AllArgsConstructor
public class StudentProfileServiceImpl implements StudentProfileService {

  private final StudentProfileRepository studentProfileRepository;

  @Override
  public List<StudentProfileEntity> getAllStudentProfiles() {
    return studentProfileRepository.findAll();
  }

  @Override
  public Optional<StudentProfileEntity> getStudentProfileById(Integer id) {
    return studentProfileRepository.findById(id);
  }

  @Override
  public StudentProfileEntity createStudentProfile(StudentProfileEntity studentProfile) {
    return studentProfileRepository.save(studentProfile);
  }

  @Override
  public StudentProfileEntity updateStudentProfile(
      Integer id, StudentProfileEntity studentProfile) {

    StudentProfileEntity existingProfile =
        studentProfileRepository
            .findById(id)
            .orElseThrow(() -> new NoSuchElementException("Student profile not found"));

    existingProfile.setName(studentProfile.getName());
    existingProfile.setSurname(studentProfile.getSurname());
    existingProfile.setCvFile(studentProfile.getCvFile());
    existingProfile.setCity(studentProfile.getCity());
    existingProfile.setAvailability(studentProfile.getAvailability());
    existingProfile.setPresentation(studentProfile.getPresentation());
    existingProfile.setUser(studentProfile.getUser());
    existingProfile.setCycle(studentProfile.getCycle());
    existingProfile.setCenter(studentProfile.getCenter());
    existingProfile.setSkills(studentProfile.getSkills());

    return studentProfileRepository.save(existingProfile);
  }

  @Override
  public void deleteStudentProfile(Integer id) {
    studentProfileRepository.deleteById(id);
  }
}
