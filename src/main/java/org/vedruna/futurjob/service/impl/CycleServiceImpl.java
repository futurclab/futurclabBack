package org.vedruna.futurjob.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.model.CycleEntity;
import org.vedruna.futurjob.persistance.repository.CycleRepository;
import org.vedruna.futurjob.service.CycleService;

@Service
@AllArgsConstructor
public class CycleServiceImpl implements CycleService {

  private final CycleRepository cycleRepository;

  @Override
  public List<CycleEntity> getAllCycles() {
    return cycleRepository.findAll();
  }

  @Override
  public Optional<CycleEntity> getCycleById(Integer id) {
    return cycleRepository.findById(id);
  }

  @Override
  public CycleEntity createCycle(CycleEntity cycle) {
    return cycleRepository.save(cycle);
  }

  @Override
  public CycleEntity updateCycle(Integer id, CycleEntity cycle) {
    CycleEntity existing =
        cycleRepository
            .findById(id)
            .orElseThrow(() -> new NoSuchElementException("Cycle not found"));

    existing.setName(cycle.getName());
    existing.setBranch(cycle.getBranch());

    return cycleRepository.save(existing);
  }

  @Override
  public void deleteCycle(Integer id) {
    cycleRepository.deleteById(id);
  }
}
