package org.vedruna.futurjob.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.RolEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.persistance.repository.RolRepository;
import org.vedruna.futurjob.persistance.repository.UserRepository;
import org.vedruna.futurjob.service.UserService;

/**
 * Implementación de {@link UserService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar las
 * dependencias. Nunca se escribe la contraseña en los logs.
 */
@Slf4j
@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

  /** Repositorio de usuarios. */
  private final UserRepository userRepository;

  /** Repositorio de roles, para comprobar que el rol del usuario existe. */
  private final RolRepository rolRepository;

  /** Codificador de contraseñas (BCrypt). */
  private final PasswordEncoder passwordEncoder;

  /**
   * Devuelve todos los usuarios.
   *
   * @return lista con todos los usuarios
   */
  @Override
  public List<UserEntity> getAllUsers() {
    log.info("Listando todos los usuarios");
    return userRepository.findAll();
  }

  /**
   * Busca un usuario por su identificador.
   *
   * @param id identificador del usuario
   * @return el usuario encontrado
   * @throws ResourceNotFoundException si no existe un usuario con ese id
   */
  @Override
  public UserEntity getUserById(Integer id) {
    log.info("Buscando el usuario con id {}", id);
    return userRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
  }

  /**
   * Crea un usuario nuevo.
   *
   * <p>Lógica: rechaza la operación si el username o el email ya están en uso; busca el rol por id
   * y lo asigna; cifra la contraseña con BCrypt; asigna las fechas de creación y de expiración
   * (cuenta: 2 años, credenciales: 1 año) y deja la cuenta activa y sin bloquear; y guarda el
   * registro.
   *
   * @param user datos del usuario (los campos a guardar)
   * @param rolId id del rol del usuario
   * @return el usuario guardado
   * @throws DuplicateResourceException si el nombre de usuario o el email ya los usa otro usuario
   * @throws ResourceNotFoundException si no existe el rol
   */
  @Override
  public UserEntity createUser(UserEntity user, Integer rolId) {
    log.info("Creando el usuario '{}'", user.getUsername());
    if (userRepository.existsByUsername(user.getUsername())) {
      throw new DuplicateResourceException("Usuario", "username", user.getUsername());
    }
    if (userRepository.existsByEmail(user.getEmail())) {
      throw new DuplicateResourceException("Usuario", "email", user.getEmail());
    }
    RolEntity rol = findRol(rolId);

    LocalDate now = LocalDate.now();
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    user.setCreateDate(now);
    user.setAccountExpirationDate(now.plusYears(2));
    user.setIsLocked(false);
    user.setCredentialsExpirationDate(now.plusYears(1));
    user.setIsEnabled(true);
    user.setUserRol(rol);
    return userRepository.save(user);
  }

  /**
   * Edita el usuario completo.
   *
   * <p>Lógica: busca el usuario existente; rechaza la operación si el nombre de usuario o el email
   * ya los usa otro usuario; copia los campos recibidos sobre el registro existente; vuelve a
   * asignar el rol por id; solo cambia la contraseña si se envía una nueva (la cifra con BCrypt); y
   * guarda los cambios.
   *
   * @param id identificador del usuario
   * @param user datos del usuario (los campos a guardar)
   * @param rolId id del rol del usuario
   * @return el usuario actualizado
   * @throws ResourceNotFoundException si no existe un usuario con ese id o no existe el rol
   * @throws DuplicateResourceException si el nombre de usuario o el email ya los usa otro usuario
   */
  @Override
  public UserEntity updateUser(Integer id, UserEntity user, Integer rolId) {
    log.info("Editando el usuario con id {}", id);
    UserEntity existing = getUserById(id);
    ensureNotTaken(
        "username", user.getUsername(), userRepository.findByUsername(user.getUsername()), id);
    ensureNotTaken("email", user.getEmail(), userRepository.findByEmail(user.getEmail()), id);
    RolEntity rol = findRol(rolId);

    existing.setUsername(user.getUsername());
    existing.setEmail(user.getEmail());
    existing.setIsLocked(user.getIsLocked());
    existing.setIsEnabled(user.getIsEnabled());
    existing.setAccountExpirationDate(user.getAccountExpirationDate());
    existing.setCredentialsExpirationDate(user.getCredentialsExpirationDate());
    existing.setUserRol(rol);
    if (user.getPassword() != null && !user.getPassword().isBlank()) {
      existing.setPassword(passwordEncoder.encode(user.getPassword()));
    }
    return userRepository.save(existing);
  }

  /**
   * Borra el usuario con el id indicado.
   *
   * @param id identificador del usuario
   * @throws ResourceNotFoundException si no existe un usuario con ese id
   */
  @Override
  public void deleteUser(Integer id) {
    log.info("Borrando el usuario con id {}", id);
    userRepository.delete(getUserById(id));
  }

  /**
   * Lanza una excepción si el usuario encontrado es distinto del que se está editando.
   *
   * @param field nombre del campo que se comprueba (para el mensaje).
   * @param value valor que se comprueba (para el mensaje).
   * @param found usuario que ya usa ese valor, si existe.
   * @param currentId id del usuario que se está editando.
   * @throws DuplicateResourceException si otro usuario ya usa el valor.
   */
  private void ensureNotTaken(
      String field, String value, Optional<UserEntity> found, Integer currentId) {
    found
        .filter(other -> !other.getUserId().equals(currentId))
        .ifPresent(
            other -> {
              throw new DuplicateResourceException("Usuario", field, value);
            });
  }

  /**
   * Busca un rol por id.
   *
   * @param rolId id del rol.
   * @return el rol encontrado.
   * @throws ResourceNotFoundException si el rol no existe.
   */
  private RolEntity findRol(Integer rolId) {
    return rolRepository
        .findById(rolId)
        .orElseThrow(() -> new ResourceNotFoundException("Rol", rolId));
  }
}
