package org.vedruna.futurjob.service;

import java.util.List;
import java.util.Optional;
import org.vedruna.futurjob.persistance.model.AdminProfileEntity;

public interface AdminProfileService {

  List<AdminProfileEntity> getAllAdminProfiles();

  Optional<AdminProfileEntity> getAdminProfileById(Integer id);

  AdminProfileEntity createAdminProfile(AdminProfileEntity adminProfile);

  AdminProfileEntity updateAdminProfile(Integer id, AdminProfileEntity adminProfile);

  void deleteAdminProfile(Integer id);
}
