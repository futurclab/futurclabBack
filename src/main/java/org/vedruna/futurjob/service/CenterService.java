package org.vedruna.futurjob.service;

import java.util.List;
import java.util.Optional;
import org.vedruna.futurjob.persistance.model.CenterEntity;

public interface CenterService {

  List<CenterEntity> getAllCenters();

  Optional<CenterEntity> getCenterById(Integer id);

  CenterEntity createCenter(CenterEntity center);

  CenterEntity updateCenter(Integer id, CenterEntity center);

  void deleteCenter(Integer id);
}
