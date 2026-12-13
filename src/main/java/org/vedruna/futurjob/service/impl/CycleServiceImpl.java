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
import org.vedruna.futurjob.persistance.model.CycleEntity;
import org.vedruna.futurjob.persistance.repository.BranchRepository;
import org.vedruna.futurjob.persistance.repository.CycleRepository;
import org.vedruna.futurjob.service.CycleService;

/**
 * Implementación de {@link CycleService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar los
 * repositorios.
 */
@Slf4j
@Service
@AllArgsConstructor
public class CycleServiceImpl implements CycleService {

  /** Repositorio de ciclos. */
  private final CycleRepository cycleRepository;

  /** Repositorio de ramas, para comprobar que la rama del ciclo existe. */
  private final BranchRepository branchRepository;

  /**
   * Devuelve todos los ciclos.
   *
   * <p>El resultado se guarda en la caché «cycles»; las operaciones de escritura la invalidan.
   *
   * @return lista con todos los ciclos
   */
  @Override
  @Cacheable(cacheNames = "cycles")
  public List<CycleEntity> getAllCycles() {
    log.info("Listando todos los ciclos");
    return cycleRepository.findAll();
  }

  /**
   * Busca un ciclo por su identificador.
   *
   * <p>Si ya se consultó, el resultado se sirve desde la caché «cycles».
   *
   * @param id identificador del ciclo
   * @return el ciclo encontrado
   * @throws ResourceNotFoundException si no existe un ciclo con ese id
   */
  @Override
  @Cacheable(cacheNames = "cycles", key = "#id")
  public CycleEntity getCycleById(Integer id) {
    log.info("Buscando el ciclo con id {}", id);
    return cycleRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Ciclo", id));
  }

  /**
   * Crea un ciclo nuevo.
   *
   * <p>Lógica: rechaza la operación si ya existe otro ciclo con el mismo nombre; busca la rama por
   * id y la asigna; y guarda el registro.
   *
   * <p>Invalida la caché «cycles».
   *
   * @param cycle datos del ciclo (los campos a guardar)
   * @param branchId id de la rama a la que pertenece
   * @return el ciclo guardado
   * @throws DuplicateResourceException si ya existe otro ciclo con el mismo nombre
   * @throws ResourceNotFoundException si no existe la rama
   */
  @Override
  @CacheEvict(cacheNames = "cycles", allEntries = true)
  public CycleEntity createCycle(CycleEntity cycle, Integer branchId) {
    log.info("Creando el ciclo '{}' en la rama {}", cycle.getName(), branchId);
    if (cycleRepository.existsByName(cycle.getName())) {
      throw new DuplicateResourceException("Ciclo", "nombre", cycle.getName());
    }
    cycle.setBranch(findBranch(branchId));
    return cycleRepository.save(cycle);
  }

  /**
   * Edita el ciclo completo.
   *
   * <p>Lógica: busca el ciclo existente; rechaza la operación si ya existe otro ciclo con el mismo
   * nombre; copia los campos recibidos sobre el registro existente; vuelve a asignar la rama por
   * id; y guarda los cambios.
   *
   * <p>Invalida la caché «cycles».
   *
   * @param id identificador del ciclo
   * @param cycle datos del ciclo (los campos a guardar)
   * @param branchId id de la rama a la que pertenece
   * @return el ciclo actualizado
   * @throws ResourceNotFoundException si no existe un ciclo con ese id o no existe la rama
   * @throws DuplicateResourceException si ya existe otro ciclo con el mismo nombre
   */
  @Override
  @CacheEvict(cacheNames = "cycles", allEntries = true)
  public CycleEntity updateCycle(Integer id, CycleEntity cycle, Integer branchId) {
    log.info("Editando el ciclo con id {}", id);
    CycleEntity existing = getCycleById(id);
    if (cycleRepository.existsByNameAndCycleIdNot(cycle.getName(), id)) {
      throw new DuplicateResourceException("Ciclo", "nombre", cycle.getName());
    }
    existing.setName(cycle.getName());
    existing.setBranch(findBranch(branchId));
    return cycleRepository.save(existing);
  }

  /**
   * Borra el ciclo con el id indicado.
   *
   * <p>Invalida la caché «cycles».
   *
   * @param id identificador del ciclo
   * @throws ResourceNotFoundException si no existe un ciclo con ese id
   */
  @Override
  @CacheEvict(cacheNames = "cycles", allEntries = true)
  public void deleteCycle(Integer id) {
    log.info("Borrando el ciclo con id {}", id);
    cycleRepository.delete(getCycleById(id));
  }

  /**
   * Busca una rama por id.
   *
   * @param branchId id de la rama.
   * @return la rama encontrada.
   * @throws ResourceNotFoundException si la rama no existe.
   */
  private BranchEntity findBranch(Integer branchId) {
    return branchRepository
        .findById(branchId)
        .orElseThrow(() -> new ResourceNotFoundException("Rama", branchId));
  }
}
