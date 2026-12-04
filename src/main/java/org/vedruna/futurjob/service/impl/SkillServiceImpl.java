package org.vedruna.futurjob.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.model.SkillEntity;
import org.vedruna.futurjob.persistance.repository.SkillRepository;
import org.vedruna.futurjob.service.SkillService;

@Service
@AllArgsConstructor
public class SkillServiceImpl implements SkillService {

  private final SkillRepository skillRepository;

  @Override
  public List<SkillEntity> getAllSkills() {
    return skillRepository.findAll();
  }

  @Override
  public Optional<SkillEntity> getSkillById(Integer id) {
    return skillRepository.findById(id);
  }

  @Override
  public SkillEntity createSkill(SkillEntity skill) {
    return skillRepository.save(skill);
  }

  @Override
  public SkillEntity updateSkill(Integer id, SkillEntity skill) {
    SkillEntity existing =
        skillRepository
            .findById(id)
            .orElseThrow(() -> new NoSuchElementException("Skill not found"));

    existing.setName(skill.getName());

    return skillRepository.save(existing);
  }

  @Override
  public void deleteSkill(Integer id) {
    skillRepository.deleteById(id);
  }
}
