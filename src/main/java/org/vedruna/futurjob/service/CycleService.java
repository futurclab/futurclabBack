package org.vedruna.futurjob.service;

import java.util.List;
import java.util.Optional;
import org.vedruna.futurjob.persistance.model.CycleEntity;

public interface CycleService {

  List<CycleEntity> getAllCycles();

  Optional<CycleEntity> getCycleById(Integer id);

  CycleEntity createCycle(CycleEntity cycle);

  CycleEntity updateCycle(Integer id, CycleEntity cycle);

  void deleteCycle(Integer id);
}
