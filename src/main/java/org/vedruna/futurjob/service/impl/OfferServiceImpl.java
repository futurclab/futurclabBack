package org.vedruna.futurjob.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.model.OfferEntity;
import org.vedruna.futurjob.persistance.repository.OfferRepository;
import org.vedruna.futurjob.service.OfferService;

@Service
@AllArgsConstructor
public class OfferServiceImpl implements OfferService {

  private final OfferRepository offerRepository;

  @Override
  public List<OfferEntity> getAllOffers() {
    return offerRepository.findAll();
  }

  @Override
  public Optional<OfferEntity> getOfferById(Integer id) {
    return offerRepository.findById(id);
  }

  @Override
  public OfferEntity createOffer(OfferEntity offer) {
    return offerRepository.save(offer);
  }

  @Override
  public OfferEntity updateOffer(Integer id, OfferEntity offer) {
    offerRepository.findById(id).orElseThrow(() -> new RuntimeException("Offer not found"));

    return offerRepository.save(offer);
  }

  @Override
  public void deleteOffer(Integer id) {
    offerRepository.deleteById(id);
  }
}
