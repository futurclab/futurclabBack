package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.BranchEntity;
import org.vedruna.futurjob.persistance.repository.BranchRepository;
import org.vedruna.futurjob.service.BranchService;

/**
 * Implementación de {@link BranchService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar el
 * repositorio.
 */
@Slf4j
@Service
@AllArgsConstructor
public class BranchServiceImpl implements BranchService {

  /** Repositorio de ramas. */
  private final BranchRepository branchRepository;

  /**
   * Devuelve todas las ramas.
   *
   * <p>El resultado se guarda en la caché «branches»; las operaciones de escritura la invalidan.
   *
   * @return lista con todas las ramas
   */
  @Override
  @Cacheable(cacheNames = "branches")
  public List<BranchEntity> getAllBranches() {
    log.info("Listando todas las ramas");
    return branchRepository.findAll();
  }

  /**
   * Busca una rama por su identificador.
   *
   * <p>Si ya se consultó, el resultado se sirve desde la caché «branches».
   *
   * @param id identificador de la rama
   * @return la rama encontrada
   * @throws ResourceNotFoundException si no existe una rama con ese id
   */
  @Override
  @Cacheable(cacheNames = "branches", key = "#id")
  public BranchEntity getBranchById(Integer id) {
    log.info("Buscando una rama con id {}", id);
    return branchRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Rama", id));
  }

  /**
   * Crea una rama nueva.
   *
   * <p>Lógica: rechaza la operación si ya existe otra rama con el mismo nombre; y guarda el
   * registro.
   *
   * <p>Invalida la caché «branches».
   *
   * @param branch datos de la rama (los campos a guardar)
   * @return la rama guardada
   * @throws DuplicateResourceException si ya existe otra rama con el mismo nombre
   */
  @Override
  @CacheEvict(cacheNames = "branches", allEntries = true)
  public BranchEntity createBranch(BranchEntity branch) {
    log.info("Creando una rama '{}'", branch.getName());
    if (branchRepository.existsByName(branch.getName())) {
      throw new DuplicateResourceException("Rama", "nombre", branch.getName());
    }
    return branchRepository.save(branch);
  }

  /**
   * Edita la rama completo.
   *
   * <p>Lógica: busca la rama existente; rechaza la operación si ya existe otra rama con el mismo
   * nombre; copia los campos recibidos sobre el registro existente; y guarda los cambios.
   *
   * <p>Invalida la caché «branches».
   *
   * @param id identificador de la rama
   * @param branch datos de la rama (los campos a guardar)
   * @return la rama actualizada
   * @throws ResourceNotFoundException si no existe una rama con ese id
   * @throws DuplicateResourceException si ya existe otra rama con el mismo nombre
   */
  @Override
  @CacheEvict(cacheNames = "branches", allEntries = true)
  public BranchEntity updateBranch(Integer id, BranchEntity branch) {
    log.info("Editando una rama con id {}", id);
    BranchEntity existing = getBranchById(id);
    if (branchRepository.existsByNameAndBranchIdNot(branch.getName(), id)) {
      throw new DuplicateResourceException("Rama", "nombre", branch.getName());
    }
    existing.setName(branch.getName());
    return branchRepository.save(existing);
  }

  /**
   * Borra la rama con el id indicado.
   *
   * <p>Invalida la caché «branches».
   *
   * @param id identificador de la rama
   * @throws ResourceNotFoundException si no existe una rama con ese id
   */
  @Override
  @CacheEvict(cacheNames = "branches", allEntries = true)
  public void deleteBranch(Integer id) {
    log.info("Borrando una rama con id {}", id);
    branchRepository.delete(getBranchById(id));
  }
}
