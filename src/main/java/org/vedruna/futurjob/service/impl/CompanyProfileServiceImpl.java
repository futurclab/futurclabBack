package org.vedruna.futurjob.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;
import org.vedruna.futurjob.persistance.repository.CompanyProfileRepository;
import org.vedruna.futurjob.service.CompanyProfileService;

@Service
@AllArgsConstructor
public class CompanyProfileServiceImpl implements CompanyProfileService {

  private final CompanyProfileRepository companyProfileRepository;

  @Override
  public List<CompanyProfileEntity> getAllCompanyProfiles() {
    return companyProfileRepository.findAll();
  }

  @Override
  public Optional<CompanyProfileEntity> getCompanyProfileById(Integer id) {
    return companyProfileRepository.findById(id);
  }

  @Override
  public CompanyProfileEntity createCompanyProfile(CompanyProfileEntity companyProfile) {
    return companyProfileRepository.save(companyProfile);
  }

  @Override
  public CompanyProfileEntity updateCompanyProfile(
      Integer id, CompanyProfileEntity companyProfile) {
    CompanyProfileEntity existingCompany =
        companyProfileRepository
            .findById(id)
            .orElseThrow(() -> new NoSuchElementException("Company profile not found"));

    existingCompany.setName(companyProfile.getName());
    existingCompany.setSector(companyProfile.getSector());
    existingCompany.setWebsite(companyProfile.getWebsite());
    existingCompany.setCity(companyProfile.getCity());
    existingCompany.setDescription(companyProfile.getDescription());
    existingCompany.setCif(companyProfile.getCif());
    existingCompany.setPhone(companyProfile.getPhone());
    existingCompany.setAddress(companyProfile.getAddress());
    existingCompany.setUser(companyProfile.getUser());

    return companyProfileRepository.save(existingCompany);
  }

  @Override
  public void deleteCompanyProfile(Integer id) {
    companyProfileRepository.deleteById(id);
  }
}
