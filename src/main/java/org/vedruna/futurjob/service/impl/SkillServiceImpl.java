package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.SkillEntity;
import org.vedruna.futurjob.persistance.repository.SkillRepository;
import org.vedruna.futurjob.service.SkillService;

/**
 * Implementación de {@link SkillService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar el
 * repositorio.
 */
@Slf4j
@Service
@AllArgsConstructor
public class SkillServiceImpl implements SkillService {

  /** Repositorio de habilidades. */
  private final SkillRepository skillRepository;

  /**
   * Devuelve todas las habilidades.
   *
   * <p>El resultado se guarda en la caché «skills»; las operaciones de escritura la invalidan.
   *
   * @return lista con todas las habilidades
   */
  @Override
  @Cacheable(cacheNames = "skills")
  public List<SkillEntity> getAllSkills() {
    log.info("Listando todas las habilidades");
    return skillRepository.findAll();
  }

  /**
   * Busca una habilidad por su identificador.
   *
   * <p>Si ya se consultó, el resultado se sirve desde la caché «skills».
   *
   * @param id identificador de la habilidad
   * @return la habilidad encontrada
   * @throws ResourceNotFoundException si no existe una habilidad con ese id
   */
  @Override
  @Cacheable(cacheNames = "skills", key = "#id")
  public SkillEntity getSkillById(Integer id) {
    log.info("Buscando una habilidad con id {}", id);
    return skillRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Habilidad", id));
  }

  /**
   * Crea una habilidad nueva.
   *
   * <p>Lógica: rechaza la operación si ya existe otra habilidad con el mismo nombre; y guarda el
   * registro.
   *
   * <p>Invalida la caché «skills».
   *
   * @param skill datos de la habilidad (los campos a guardar)
   * @return la habilidad guardada
   * @throws DuplicateResourceException si ya existe otra habilidad con el mismo nombre
   */
  @Override
  @CacheEvict(cacheNames = "skills", allEntries = true)
  public SkillEntity createSkill(SkillEntity skill) {
    log.info("Creando una habilidad '{}'", skill.getName());
    if (skillRepository.existsByName(skill.getName())) {
      throw new DuplicateResourceException("Habilidad", "nombre", skill.getName());
    }
    return skillRepository.save(skill);
  }

  /**
   * Edita la habilidad completo.
   *
   * <p>Lógica: busca la habilidad existente; rechaza la operación si ya existe otra habilidad con
   * el mismo nombre; copia los campos recibidos sobre el registro existente; y guarda los cambios.
   *
   * <p>Invalida la caché «skills».
   *
   * @param id identificador de la habilidad
   * @param skill datos de la habilidad (los campos a guardar)
   * @return la habilidad actualizada
   * @throws ResourceNotFoundException si no existe una habilidad con ese id
   * @throws DuplicateResourceException si ya existe otra habilidad con el mismo nombre
   */
  @Override
  @CacheEvict(cacheNames = "skills", allEntries = true)
  public SkillEntity updateSkill(Integer id, SkillEntity skill) {
    log.info("Editando una habilidad con id {}", id);
    SkillEntity existing = getSkillById(id);
    if (skillRepository.existsByNameAndSkillIdNot(skill.getName(), id)) {
      throw new DuplicateResourceException("Habilidad", "nombre", skill.getName());
    }
    existing.setName(skill.getName());
    return skillRepository.save(existing);
  }

  /**
   * Borra la habilidad con el id indicado.
   *
   * <p>Invalida la caché «skills».
   *
   * @param id identificador de la habilidad
   * @throws ResourceNotFoundException si no existe una habilidad con ese id
   */
  @Override
  @CacheEvict(cacheNames = "skills", allEntries = true)
  public void deleteSkill(Integer id) {
    log.info("Borrando una habilidad con id {}", id);
    skillRepository.delete(getSkillById(id));
  }
}
