package org.vedruna.futurjob.service;

import java.util.List;
import java.util.Optional;
import org.vedruna.futurjob.persistance.model.BranchEntity;

public interface BranchService {

  List<BranchEntity> getAllBranches();

  Optional<BranchEntity> getBranchById(Integer id);

  BranchEntity createBranch(BranchEntity branch);

  BranchEntity updateBranch(Integer id, BranchEntity branch);

  void deleteBranch(Integer id);
}
