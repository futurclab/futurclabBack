package org.vedruna.futurjob.persistance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.BranchEntity;

@Repository
public interface BranchRepository extends JpaRepository<BranchEntity, Integer> {}
