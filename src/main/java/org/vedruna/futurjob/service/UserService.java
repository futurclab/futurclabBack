package org.vedruna.futurjob.service;

import java.util.List;
import org.vedruna.futurjob.persistance.model.UserEntity;

/** Lógica de negocio de la administración de usuarios. */
public interface UserService {

  /**
   * Devuelve todos los usuarios.
   *
   * @return lista de usuarios (vacía si no hay ninguno).
   */
  List<UserEntity> getAllUsers();

  /**
   * Busca un usuario por su id.
   *
   * @param id identificador del usuario.
   * @return el usuario encontrado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  UserEntity getUserById(Integer id);

  /**
   * Crea un usuario: cifra la contraseña con BCrypt, asigna el rol y establece las fechas y los
   * indicadores de cuenta por defecto.
   *
   * @param user datos del usuario, con la contraseña en claro.
   * @param rolId id del rol del usuario.
   * @return el usuario guardado, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre de
   *     usuario o el email ya existen.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el rol no
   *     existe.
   */
  UserEntity createUser(UserEntity user, Integer rolId);

  /**
   * Edita un usuario completo. Si la contraseña recibida es nula o está vacía, se conserva la
   * actual; en otro caso se cifra y se sustituye.
   *
   * @param id identificador del usuario a editar.
   * @param user nuevos datos del usuario.
   * @param rolId id del rol del usuario.
   * @return el usuario actualizado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el usuario o el
   *     rol no existen.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre de
   *     usuario o el email ya los usa otro usuario.
   */
  UserEntity updateUser(Integer id, UserEntity user, Integer rolId);

  /**
   * Borra un usuario.
   *
   * @param id identificador del usuario a borrar.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  void deleteUser(Integer id);
}
