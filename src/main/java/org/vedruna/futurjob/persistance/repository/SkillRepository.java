package org.vedruna.futurjob.persistance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.SkillEntity;

@Repository
public interface SkillRepository extends JpaRepository<SkillEntity, Integer> {}
