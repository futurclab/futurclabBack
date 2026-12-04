package org.vedruna.futurjob.service;

import java.util.List;
import java.util.Optional;
import org.vedruna.futurjob.persistance.model.SkillEntity;

public interface SkillService {

  List<SkillEntity> getAllSkills();

  Optional<SkillEntity> getSkillById(Integer id);

  SkillEntity createSkill(SkillEntity skill);

  SkillEntity updateSkill(Integer id, SkillEntity skill);

  void deleteSkill(Integer id);
}
