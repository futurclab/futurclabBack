package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.CenterEntity;
import org.vedruna.futurjob.persistance.repository.CenterRepository;
import org.vedruna.futurjob.service.CenterService;

/**
 * Implementación de {@link CenterService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar el
 * repositorio.
 */
@Slf4j
@Service
@AllArgsConstructor
public class CenterServiceImpl implements CenterService {

  /** Repositorio de centros. */
  private final CenterRepository centerRepository;

  /**
   * Devuelve todos los centros.
   *
   * <p>El resultado se guarda en la caché «centers»; las operaciones de escritura la invalidan.
   *
   * @return lista con todos los centros
   */
  @Override
  @Cacheable(cacheNames = "centers")
  public List<CenterEntity> getAllCenters() {
    log.info("Listando todos los centros");
    return centerRepository.findAll();
  }

  /**
   * Busca un centro por su identificador.
   *
   * <p>Si ya se consultó, el resultado se sirve desde la caché «centers».
   *
   * @param id identificador del centro
   * @return el centro encontrado
   * @throws ResourceNotFoundException si no existe un centro con ese id
   */
  @Override
  @Cacheable(cacheNames = "centers", key = "#id")
  public CenterEntity getCenterById(Integer id) {
    log.info("Buscando el centro con id {}", id);
    return centerRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Centro", id));
  }

  /**
   * Crea un centro nuevo.
   *
   * <p>Lógica: rechaza la operación si ya existe otro centro con el mismo nombre; y guarda el
   * registro.
   *
   * <p>Invalida la caché «centers».
   *
   * @param center datos del centro (los campos a guardar)
   * @return el centro guardado
   * @throws DuplicateResourceException si ya existe otro centro con el mismo nombre
   */
  @Override
  @CacheEvict(cacheNames = "centers", allEntries = true)
  public CenterEntity createCenter(CenterEntity center) {
    log.info("Creando el centro '{}'", center.getName());
    if (centerRepository.existsByName(center.getName())) {
      throw new DuplicateResourceException("Centro", "nombre", center.getName());
    }
    return centerRepository.save(center);
  }

  /**
   * Edita el centro completo.
   *
   * <p>Lógica: busca el centro existente; rechaza la operación si ya existe otro centro con el
   * mismo nombre; copia los campos recibidos sobre el registro existente; y guarda los cambios.
   *
   * <p>Invalida la caché «centers».
   *
   * @param id identificador del centro
   * @param center datos del centro (los campos a guardar)
   * @return el centro actualizado
   * @throws ResourceNotFoundException si no existe un centro con ese id
   * @throws DuplicateResourceException si ya existe otro centro con el mismo nombre
   */
  @Override
  @CacheEvict(cacheNames = "centers", allEntries = true)
  public CenterEntity updateCenter(Integer id, CenterEntity center) {
    log.info("Editando el centro con id {}", id);
    CenterEntity existing = getCenterById(id);
    if (centerRepository.existsByNameAndCenterIdNot(center.getName(), id)) {
      throw new DuplicateResourceException("Centro", "nombre", center.getName());
    }
    existing.setName(center.getName());
    existing.setCity(center.getCity());
    existing.setContactEmail(center.getContactEmail());
    return centerRepository.save(existing);
  }

  /**
   * Borra el centro con el id indicado.
   *
   * <p>Invalida la caché «centers».
   *
   * @param id identificador del centro
   * @throws ResourceNotFoundException si no existe un centro con ese id
   */
  @Override
  @CacheEvict(cacheNames = "centers", allEntries = true)
  public void deleteCenter(Integer id) {
    log.info("Borrando el centro con id {}", id);
    centerRepository.delete(getCenterById(id));
  }
}
