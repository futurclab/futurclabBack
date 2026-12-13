package org.vedruna.futurjob.persistance.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.UserEntity;

/** Repositorio de acceso a datos de la entidad {@link UserEntity}. */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Integer> {

  /**
   * Busca un usuario por su nombre de usuario (único).
   *
   * @param username nombre de usuario.
   * @return el usuario, si existe.
   */
  Optional<UserEntity> findByUsername(String username);

  /**
   * Busca un usuario por su email (único).
   *
   * @param email email del usuario.
   * @return el usuario, si existe.
   */
  Optional<UserEntity> findByEmail(String email);

  /**
   * Indica si existe un usuario con ese nombre de usuario (se usa al registrar y al crear).
   *
   * @param username nombre de usuario.
   * @return {@code true} si ya existe.
   */
  boolean existsByUsername(String username);

  /**
   * Indica si existe un usuario con ese email (se usa al registrar y al crear).
   *
   * @param email email del usuario.
   * @return {@code true} si ya existe.
   */
  boolean existsByEmail(String email);
}
