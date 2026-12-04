package org.vedruna.futurjob.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.model.AdminProfileEntity;
import org.vedruna.futurjob.persistance.repository.AdminProfileRepository;
import org.vedruna.futurjob.service.AdminProfileService;

@Service
@AllArgsConstructor
public class AdminProfileServiceImpl implements AdminProfileService {

  private final AdminProfileRepository adminProfileRepository;

  @Override
  public List<AdminProfileEntity> getAllAdminProfiles() {
    return adminProfileRepository.findAll();
  }

  @Override
  public Optional<AdminProfileEntity> getAdminProfileById(Integer id) {
    return adminProfileRepository.findById(id);
  }

  @Override
  public AdminProfileEntity createAdminProfile(AdminProfileEntity adminProfile) {
    return adminProfileRepository.save(adminProfile);
  }

  @Override
  public AdminProfileEntity updateAdminProfile(Integer id, AdminProfileEntity adminProfile) {
    AdminProfileEntity existingAdmin =
        adminProfileRepository
            .findById(id)
            .orElseThrow(() -> new NoSuchElementException("Admin profile not found"));

    existingAdmin.setName(adminProfile.getName());
    existingAdmin.setSurname(adminProfile.getSurname());
    existingAdmin.setUser(adminProfile.getUser());

    return adminProfileRepository.save(existingAdmin);
  }

  @Override
  public void deleteAdminProfile(Integer id) {
    adminProfileRepository.deleteById(id);
  }
}
