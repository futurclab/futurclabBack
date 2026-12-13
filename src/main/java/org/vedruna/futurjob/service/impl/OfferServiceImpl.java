package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.OfferEntity;
import org.vedruna.futurjob.persistance.repository.BranchRepository;
import org.vedruna.futurjob.persistance.repository.CompanyProfileRepository;
import org.vedruna.futurjob.persistance.repository.OfferRepository;
import org.vedruna.futurjob.service.OfferService;

/**
 * Implementación de {@link OfferService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar los
 * repositorios.
 */
@Slf4j
@Service
@AllArgsConstructor
public class OfferServiceImpl implements OfferService {

  /** Repositorio de ofertas. */
  private final OfferRepository offerRepository;

  /** Repositorio para comprobar que existe la rama a la que pertenece la oferta. */
  private final BranchRepository branchRepository;

  /** Repositorio para comprobar que existe la empresa que publica la oferta. */
  private final CompanyProfileRepository companyProfileRepository;

  /**
   * Devuelve todas las ofertas.
   *
   * @return lista con todas las ofertas
   */
  @Override
  public List<OfferEntity> getAllOffers() {
    log.info("Listando todos los registros de ofertas");
    return offerRepository.findAll();
  }

  /**
   * Busca una oferta por su identificador.
   *
   * @param id identificador de la oferta
   * @return la oferta encontrada
   * @throws ResourceNotFoundException si no existe una oferta con ese id
   */
  @Override
  public OfferEntity getOfferById(Integer id) {
    log.info("Buscando una oferta con id {}", id);
    return offerRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Oferta", id));
  }

  /**
   * Crea una oferta nueva.
   *
   * <p>Lógica: busca por id la rama y la empresa y los asigna; y guarda el registro.
   *
   * @param offer datos de la oferta (los campos a guardar)
   * @param branchId id de la rama a la que pertenece
   * @param companyId id de la empresa que publica la oferta
   * @return la oferta guardada
   * @throws ResourceNotFoundException si no existe la rama o la empresa
   */
  @Override
  public OfferEntity createOffer(OfferEntity offer, Integer branchId, Integer companyId) {
    log.info("Creando una oferta");
    assignRelations(offer, branchId, companyId);
    return offerRepository.save(offer);
  }

  /**
   * Edita la oferta completo.
   *
   * <p>Lógica: busca la oferta existente; copia los campos recibidos sobre el registro existente;
   * vuelve a asignar por id la rama y la empresa; y guarda los cambios.
   *
   * @param id identificador de la oferta
   * @param offer datos de la oferta (los campos a guardar)
   * @param branchId id de la rama a la que pertenece
   * @param companyId id de la empresa que publica la oferta
   * @return la oferta actualizada
   * @throws ResourceNotFoundException si no existe una oferta con ese id o no existe la rama o la
   *     empresa
   */
  @Override
  public OfferEntity updateOffer(
      Integer id, OfferEntity offer, Integer branchId, Integer companyId) {
    log.info("Editando una oferta con id {}", id);
    OfferEntity existing = getOfferById(id);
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
    assignRelations(existing, branchId, companyId);
    return offerRepository.save(existing);
  }

  /**
   * Borra la oferta con el id indicado.
   *
   * @param id identificador de la oferta
   * @throws ResourceNotFoundException si no existe una oferta con ese id
   */
  @Override
  public void deleteOffer(Integer id) {
    log.info("Borrando una oferta con id {}", id);
    offerRepository.delete(getOfferById(id));
  }

  /**
   * Busca las relaciones por id y las asigna al registro.
   *
   * @param offer registro al que se asignan las relaciones.
   * @param branchId id de la rama a la que pertenece la oferta.
   * @param companyId id de la empresa que publica la oferta.
   * @throws ResourceNotFoundException si alguna de las relaciones no existe.
   */
  private void assignRelations(OfferEntity offer, Integer branchId, Integer companyId) {
    offer.setBranch(
        branchRepository
            .findById(branchId)
            .orElseThrow(() -> new ResourceNotFoundException("Rama", branchId)));
    offer.setCompany(
        companyProfileRepository
            .findById(companyId)
            .orElseThrow(() -> new ResourceNotFoundException("Perfil de empresa", companyId)));
  }

  /**
   * Devuelve las ofertas abiertas y aprobadas por la moderación.
   *
   * @return lista de ofertas con estado {@code ABIERTA} y moderación {@code APROBADA}.
   */
  @Override
  public List<OfferEntity> getOpenOffers() {
    log.info("Listando las ofertas abiertas y aprobadas");
    return offerRepository.findByStatusAndModerationStatus("ABIERTA", "APROBADA");
  }
}
