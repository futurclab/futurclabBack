package org.vedruna.futurjob.persistance.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.OfferEntity;

/** Repositorio de acceso a datos de la entidad {@link OfferEntity}. */
@Repository
public interface OfferRepository extends JpaRepository<OfferEntity, Integer> {

  /**
   * Busca las ofertas con un estado y un estado de moderación concretos.
   *
   * @param status estado de la oferta (por ejemplo {@code ABIERTA}).
   * @param moderationStatus estado de moderación (por ejemplo {@code APROBADA}).
   * @return ofertas que cumplen ambos estados.
   */
  List<OfferEntity> findByStatusAndModerationStatus(String status, String moderationStatus);
}
