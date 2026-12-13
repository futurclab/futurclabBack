package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.RolEntity;
import org.vedruna.futurjob.persistance.repository.RolRepository;
import org.vedruna.futurjob.service.RolService;

/**
 * Implementación de {@link RolService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar el
 * repositorio.
 */
@Slf4j
@Service
@AllArgsConstructor
public class RolServiceImpl implements RolService {

  /** Repositorio de roles. */
  private final RolRepository rolRepository;

  /**
   * Devuelve todos los roles.
   *
   * <p>El resultado se guarda en la caché «roles»; las operaciones de escritura la invalidan.
   *
   * @return lista con todos los roles
   */
  @Override
  @Cacheable(cacheNames = "roles")
  public List<RolEntity> getAllRoles() {
    log.info("Listando todos los roles");
    return rolRepository.findAll();
  }

  /**
   * Busca un rol por su identificador.
   *
   * <p>Si ya se consultó, el resultado se sirve desde la caché «roles».
   *
   * @param id identificador del rol
   * @return el rol encontrado
   * @throws ResourceNotFoundException si no existe un rol con ese id
   */
  @Override
  @Cacheable(cacheNames = "roles", key = "#id")
  public RolEntity getRolById(Integer id) {
    log.info("Buscando un rol con id {}", id);
    return rolRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Rol", id));
  }

  /**
   * Crea un rol nuevo.
   *
   * <p>Lógica: rechaza la operación si ya existe otro rol con el mismo nombre; y guarda el
   * registro.
   *
   * <p>Invalida la caché «roles».
   *
   * @param rol datos del rol (los campos a guardar)
   * @return el rol guardado
   * @throws DuplicateResourceException si ya existe otro rol con el mismo nombre
   */
  @Override
  @CacheEvict(cacheNames = "roles", allEntries = true)
  public RolEntity createRol(RolEntity rol) {
    log.info("Creando un rol '{}'", rol.getRolName());
    if (rolRepository.existsByRolName(rol.getRolName())) {
      throw new DuplicateResourceException("Rol", "nombre", rol.getRolName());
    }
    return rolRepository.save(rol);
  }

  /**
   * Edita el rol completo.
   *
   * <p>Lógica: busca el rol existente; rechaza la operación si ya existe otro rol con el mismo
   * nombre; copia los campos recibidos sobre el registro existente; y guarda los cambios.
   *
   * <p>Invalida la caché «roles».
   *
   * @param id identificador del rol
   * @param rol datos del rol (los campos a guardar)
   * @return el rol actualizado
   * @throws ResourceNotFoundException si no existe un rol con ese id
   * @throws DuplicateResourceException si ya existe otro rol con el mismo nombre
   */
  @Override
  @CacheEvict(cacheNames = "roles", allEntries = true)
  public RolEntity updateRol(Integer id, RolEntity rol) {
    log.info("Editando un rol con id {}", id);
    RolEntity existing = getRolById(id);
    if (rolRepository.existsByRolNameAndRolIdNot(rol.getRolName(), id)) {
      throw new DuplicateResourceException("Rol", "nombre", rol.getRolName());
    }
    existing.setRolName(rol.getRolName());
    return rolRepository.save(existing);
  }

  /**
   * Borra el rol con el id indicado.
   *
   * <p>Invalida la caché «roles».
   *
   * @param id identificador del rol
   * @throws ResourceNotFoundException si no existe un rol con ese id
   */
  @Override
  @CacheEvict(cacheNames = "roles", allEntries = true)
  public void deleteRol(Integer id) {
    log.info("Borrando un rol con id {}", id);
    rolRepository.delete(getRolById(id));
  }
}
