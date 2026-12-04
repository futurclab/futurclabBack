package org.vedruna.futurjob.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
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
    OfferEntity existing =
        offerRepository
            .findById(id)
            .orElseThrow(() -> new NoSuchElementException("Offer not found"));

    existing.setTitle(offer.getTitle());
    existing.setDescription(offer.getDescription());
    existing.setTasks(offer.getTasks());
    existing.setRequirements(offer.getRequirements());
    existing.setCity(offer.getCity());
    existing.setPaid(offer.getPaid());
    existing.setPublicationDate(offer.getPublicationDate());
    existing.setSchedule(offer.getSchedule());
    existing.setStatus(offer.getStatus());
    existing.setModerationStatus(offer.getModerationStatus());
    existing.setSalary(offer.getSalary());
    existing.setBranch(offer.getBranch());
    existing.setCompany(offer.getCompany());

    return offerRepository.save(existing);
  }

  @Override
  public void deleteOffer(Integer id) {
    offerRepository.deleteById(id);
  }
}
