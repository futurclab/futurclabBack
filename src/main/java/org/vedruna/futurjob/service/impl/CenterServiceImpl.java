package org.vedruna.futurjob.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.model.CenterEntity;
import org.vedruna.futurjob.persistance.repository.CenterRepository;
import org.vedruna.futurjob.service.CenterService;

@Service
@AllArgsConstructor
public class CenterServiceImpl implements CenterService {

  private final CenterRepository centerRepository;

  @Override
  public List<CenterEntity> getAllCenters() {
    return centerRepository.findAll();
  }

  @Override
  public Optional<CenterEntity> getCenterById(Integer id) {
    return centerRepository.findById(id);
  }

  @Override
  public CenterEntity createCenter(CenterEntity center) {
    return centerRepository.save(center);
  }

  @Override
  public CenterEntity updateCenter(Integer id, CenterEntity center) {
    CenterEntity existing =
        centerRepository
            .findById(id)
            .orElseThrow(() -> new NoSuchElementException("Center not found"));

    existing.setName(center.getName());
    existing.setCity(center.getCity());
    existing.setContactEmail(center.getContactEmail());

    return centerRepository.save(existing);
  }

  @Override
  public void deleteCenter(Integer id) {
    centerRepository.deleteById(id);
  }
}
