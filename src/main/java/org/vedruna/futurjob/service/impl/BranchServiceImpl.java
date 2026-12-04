package org.vedruna.futurjob.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.model.BranchEntity;
import org.vedruna.futurjob.persistance.repository.BranchRepository;
import org.vedruna.futurjob.service.BranchService;

@Service
@AllArgsConstructor
public class BranchServiceImpl implements BranchService {

  private final BranchRepository branchRepository;

  @Override
  public List<BranchEntity> getAllBranches() {
    return branchRepository.findAll();
  }

  @Override
  public Optional<BranchEntity> getBranchById(Integer id) {
    return branchRepository.findById(id);
  }

  @Override
  public BranchEntity createBranch(BranchEntity branch) {
    return branchRepository.save(branch);
  }

  @Override
  public BranchEntity updateBranch(Integer id, BranchEntity branch) {
    BranchEntity existing =
        branchRepository
            .findById(id)
            .orElseThrow(() -> new NoSuchElementException("Branch not found"));

    existing.setName(branch.getName());

    return branchRepository.save(existing);
  }

  @Override
  public void deleteBranch(Integer id) {
    branchRepository.deleteById(id);
  }
}
