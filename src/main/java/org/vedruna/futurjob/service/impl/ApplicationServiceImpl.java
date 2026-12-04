package org.vedruna.futurjob.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;
import org.vedruna.futurjob.persistance.repository.ApplicationRepository;
import org.vedruna.futurjob.service.ApplicationService;

@Service
@AllArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

  private final ApplicationRepository applicationRepository;

  @Override
  public List<ApplicationEntity> getAllApplications() {
    return applicationRepository.findAll();
  }

  @Override
  public Optional<ApplicationEntity> getApplicationById(Integer id) {
    return applicationRepository.findById(id);
  }

  @Override
  public ApplicationEntity createApplication(ApplicationEntity application) {
    return applicationRepository.save(application);
  }

  @Override
  public ApplicationEntity updateApplication(Integer id, ApplicationEntity application) {
    ApplicationEntity existingApplication =
        applicationRepository
            .findById(id)
            .orElseThrow(() -> new NoSuchElementException("Application not found"));

    existingApplication.setApplicationDate(application.getApplicationDate());
    existingApplication.setStatus(application.getStatus());
    existingApplication.setMessage(application.getMessage());
    existingApplication.setOffer(application.getOffer());
    existingApplication.setStudent(application.getStudent());

    return applicationRepository.save(existingApplication);
  }

  @Override
  public void deleteApplication(Integer id) {
    applicationRepository.deleteById(id);
  }
}
