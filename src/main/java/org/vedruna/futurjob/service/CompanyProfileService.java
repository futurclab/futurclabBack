package org.vedruna.futurjob.service;

import java.util.List;
import java.util.Optional;
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;

public interface CompanyProfileService {

  List<CompanyProfileEntity> getAllCompanyProfiles();

  Optional<CompanyProfileEntity> getCompanyProfileById(Integer id);

  CompanyProfileEntity createCompanyProfile(CompanyProfileEntity companyProfile);

  CompanyProfileEntity updateCompanyProfile(Integer id, CompanyProfileEntity companyProfile);

  void deleteCompanyProfile(Integer id);
}
