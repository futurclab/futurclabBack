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

  @Override
  public ResponseEntity<List<UserDto>> getAll() {
    return ResponseEntity.ok(userConverter.toDtoList(userService.getAllUsers()));
  }

  @Override
  public ResponseEntity<UserDto> getById(Integer id) {
    return ResponseEntity.ok(userConverter.toDto(userService.getUserById(id)));
  }

  @Override
  public ResponseEntity<UserDto> create(UserCreateDto dto) {
    UserDto created =
        userConverter.toDto(
            userService.createUser(userConverter.createToEntity(dto), dto.getRolId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @Override
  public ResponseEntity<UserDto> update(Integer id, UserUpdateDto dto) {
    return ResponseEntity.ok(
        userConverter.toDto(
            userService.updateUser(id, userConverter.updateToEntity(dto), dto.getRolId())));
  }

  @Override
  public ResponseEntity<Void> delete(Integer id) {
    userService.deleteUser(id);
    return ResponseEntity.noContent().build();
  }
}
