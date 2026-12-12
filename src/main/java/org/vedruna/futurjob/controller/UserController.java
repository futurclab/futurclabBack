package org.vedruna.futurjob.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.vedruna.futurjob.controller.dto.UserCreateDto;
import org.vedruna.futurjob.controller.dto.UserDto;
import org.vedruna.futurjob.controller.dto.UserUpdateDto;

/**
 * Endpoints de administración de usuarios. Contienen datos personales, así que todos son solo para
 * el rol ADMIN. Las respuestas nunca incluyen la contraseña.
 */
@Tag(name = "Users", description = "Administración de usuarios")
@Validated
@RequestMapping("/api/v1/users")
public interface UserController {

  /**
   * GET /api/v1/users: devuelve todos los usuarios. Solo ADMIN.
   *
   * @return 200 con la lista de usuarios.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping
  ResponseEntity<List<UserDto>> getAll();

  /**
   * GET /api/v1/users/{id}: devuelve un usuario. Solo ADMIN.
   *
   * @param id identificador del usuario.
   * @return 200 con el usuario, o 404 si no existe.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/{id}")
  ResponseEntity<UserDto> getById(@PathVariable Integer id);

  /**
   * POST /api/v1/users: crea un usuario. Solo ADMIN.
   *
   * @param dto datos del usuario, con la contraseña en claro y el id del rol.
   * @return 201 con el usuario creado, 400 si los datos no son válidos, 404 si el rol no existe o
   *     409 si el nombre de usuario o el email ya existen.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<UserDto> create(@RequestBody @Valid UserCreateDto dto);

  /**
   * PUT /api/v1/users/{id}: edita un usuario completo. Solo ADMIN.
   *
   * @param id identificador del usuario.
   * @param dto nuevos datos del usuario (la contraseña es opcional).
   * @return 200 con el usuario actualizado, 400, 404 o 409.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{id}")
  ResponseEntity<UserDto> update(@PathVariable Integer id, @RequestBody @Valid UserUpdateDto dto);

  /**
   * DELETE /api/v1/users/{id}: borra un usuario. Solo ADMIN.
   *
   * @param id identificador del usuario.
   * @return 204 sin contenido, 404 si no existe o 409 si tiene perfiles asociados.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{id}")
  ResponseEntity<Void> delete(@PathVariable Integer id);
}
