package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.UserController;
import org.vedruna.futurjob.controller.converter.UserConverter;
import org.vedruna.futurjob.controller.dto.UserCreateDto;
import org.vedruna.futurjob.controller.dto.UserDto;
import org.vedruna.futurjob.controller.dto.UserUpdateDto;
import org.vedruna.futurjob.service.UserService;

/**
 * Implementación de {@link UserController}: convierte DTO a entidad y delega en el servicio. Todas
 * las respuestas usan {@link UserDto}, que no contiene la contraseña.
 */
@CrossOrigin
@RestController
@AllArgsConstructor
public class UserControllerImpl implements UserController {

  /** Servicio con la lógica de administración de usuarios. */
  private final UserService userService;

  /** Converter entre entidad y DTO. */
  private final UserConverter userConverter;

  /**
   * Devuelve todos los usuarios.
   *
   * <p>Obtiene los datos del servicio, los convierte a DTO y responde 200.
   *
   * @return respuesta HTTP 200 con la lista de DTOs
   */
  @Override
  public ResponseEntity<List<UserDto>> getAll() {
    return ResponseEntity.ok(userConverter.toDtoList(userService.getAllUsers()));
  }

  /**
   * Devuelve un usuario por su id.
   *
   * <p>Si no existe, el servicio lanza una excepción que el manejador convierte en 404.
   *
   * @param id identificador del usuario
   * @return respuesta HTTP 200 con el DTO del usuario
   */
  @Override
  public ResponseEntity<UserDto> getById(Integer id) {
    return ResponseEntity.ok(userConverter.toDto(userService.getUserById(id)));
  }

  /**
   * Crea un usuario nuevo.
   *
   * <p>Convierte el DTO en entidad, delega en el servicio (que resuelve las relaciones por id) y
   * responde 201.
   *
   * @param dto datos del usuario recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 201 con el DTO del usuario creado
   */
  @Override
  public ResponseEntity<UserDto> create(UserCreateDto dto) {
    UserDto created =
        userConverter.toDto(
            userService.createUser(userConverter.createToEntity(dto), dto.getRolId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * Edita el usuario completo.
   *
   * <p>Delega en el servicio, que sustituye todos los campos del registro existente, y responde
   * 200.
   *
   * @param id identificador del usuario
   * @param dto datos del usuario recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 200 con el DTO del usuario actualizado
   */
  @Override
  public ResponseEntity<UserDto> update(Integer id, UserUpdateDto dto) {
    return ResponseEntity.ok(
        userConverter.toDto(
            userService.updateUser(id, userConverter.updateToEntity(dto), dto.getRolId())));
  }

  /**
   * Borra el usuario con el id indicado.
   *
   * <p>Delega en el servicio y responde 204 sin cuerpo.
   *
   * @param id identificador del usuario
   * @return respuesta HTTP 204 sin contenido
   */
  @Override
  public ResponseEntity<Void> delete(Integer id) {
    userService.deleteUser(id);
    return ResponseEntity.noContent().build();
  }
}
