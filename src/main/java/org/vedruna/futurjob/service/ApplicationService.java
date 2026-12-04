package org.vedruna.futurjob.service;

import java.util.List;
import java.util.Optional;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;

public interface ApplicationService {

  List<ApplicationEntity> getAllApplications();

  Optional<ApplicationEntity> getApplicationById(Integer id);

  ApplicationEntity createApplication(ApplicationEntity application);

  ApplicationEntity updateApplication(Integer id, ApplicationEntity application);

  void deleteApplication(Integer id);
}
