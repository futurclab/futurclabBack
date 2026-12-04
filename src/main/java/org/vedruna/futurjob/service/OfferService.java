package org.vedruna.futurjob.service;

import java.util.List;
import java.util.Optional;
import org.vedruna.futurjob.persistance.model.OfferEntity;

public interface OfferService {

  List<OfferEntity> getAllOffers();

  Optional<OfferEntity> getOfferById(Integer id);

  OfferEntity createOffer(OfferEntity offer);

  OfferEntity updateOffer(Integer id, OfferEntity offer);

  void deleteOffer(Integer id);
}
