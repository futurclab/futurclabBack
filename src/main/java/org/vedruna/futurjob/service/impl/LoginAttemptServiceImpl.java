package org.vedruna.futurjob.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.config.CacheConfig;
import org.vedruna.futurjob.service.LoginAttemptService;

/**
 * Implementación de {@link LoginAttemptService} sobre la caché {@code loginAttempts}.
 *
 * <p>La clave es el nombre de usuario y el valor, el número de intentos fallidos. La caché los
 * olvida a los 15 minutos del último fallo (ver {@link CacheConfig}).
 */
@Slf4j
@Service
public class LoginAttemptServiceImpl implements LoginAttemptService {

  /** Gestor de cachés del que se obtiene la caché de intentos. */
  private final CacheManager cacheManager;

  /**
   * Crea el servicio.
   *
   * @param cacheManager gestor de cachés de la aplicación.
   */
  public LoginAttemptServiceImpl(CacheManager cacheManager) {
    this.cacheManager = cacheManager;
  }

  /**
   * Suma un fallo al contador del usuario. Es {@code synchronized} para que dos logins simultáneos
   * no pisen el contador.
   *
   * @param username nombre del usuario que ha fallado.
   * @return número de intentos fallidos acumulados, incluido este.
   */
  @Override
  public synchronized int registerFailure(String username) {
    int updated = getFailures(username) + 1;
    cache().put(username, updated);
    log.debug("Intentos fallidos de '{}': {}", username, updated);
    return updated;
  }

  /**
   * Elimina el contador del usuario.
   *
   * @param username nombre del usuario.
   */
  @Override
  public synchronized void reset(String username) {
    cache().evict(username);
    log.debug("Contador de intentos fallidos de '{}' reiniciado", username);
  }

  /**
   * Lee el contador del usuario.
   *
   * @param username nombre del usuario.
   * @return intentos fallidos acumulados, 0 si no hay ninguno.
   */
  @Override
  public int getFailures(String username) {
    Integer current = cache().get(username, Integer.class);
    return current == null ? 0 : current;
  }

  /**
   * Obtiene la caché de intentos fallidos.
   *
   * @return caché {@code loginAttempts}.
   */
  private Cache cache() {
    return cacheManager.getCache(CacheConfig.LOGIN_ATTEMPTS_CACHE);
  }
}
