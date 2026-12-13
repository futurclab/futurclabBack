package org.vedruna.futurjob.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de la caché en memoria de la aplicación (Caffeine).
 *
 * <p>{@code @EnableCaching} activa las anotaciones {@code @Cacheable} y {@code @CacheEvict}. Se
 * definen dos tipos de caché: la de intentos fallidos de login, que caduca a los 15 minutos de la
 * última escritura, y las de las tablas de referencia (roles, centros, ramas, ciclos y
 * habilidades), que caducan a los 10 minutos.
 */
@Configuration
@EnableCaching
public class CacheConfig {

  /** Nombre de la caché con el número de intentos fallidos de login por usuario. */
  public static final String LOGIN_ATTEMPTS_CACHE = "loginAttempts";

  /** Nombres de las cachés de las tablas de referencia, que cambian poco y se leen mucho. */
  public static final List<String> REFERENCE_CACHES =
      List.of("roles", "centers", "branches", "cycles", "skills");

  /**
   * Crea el gestor de cachés con la configuración de cada caché.
   *
   * @return gestor de cachés en memoria basado en Caffeine.
   */
  @Bean
  CacheManager cacheManager() {
    CaffeineCacheManager manager = new CaffeineCacheManager();

    manager.registerCustomCache(
        LOGIN_ATTEMPTS_CACHE,
        Caffeine.newBuilder().expireAfterWrite(15, TimeUnit.MINUTES).maximumSize(10_000).build());

    for (String name : REFERENCE_CACHES) {
      manager.registerCustomCache(
          name,
          Caffeine.newBuilder().expireAfterWrite(10, TimeUnit.MINUTES).maximumSize(1_000).build());
    }

    return manager;
  }
}
