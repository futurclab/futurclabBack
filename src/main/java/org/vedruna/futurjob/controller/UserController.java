package org.vedruna.futurjob.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
  @Operation(
      summary = "Devuelve todos los usuarios",
      description = "Devuelve todos los usuarios. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve la lista de usuarios"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping
  ResponseEntity<List<UserDto>> getAll();

  /**
   * GET /api/v1/users/{id}: devuelve un usuario. Solo ADMIN.
   *
   * @param id identificador del usuario.
   * @return 200 con el usuario, o 404 si no existe.
   */
  @Operation(summary = "Devuelve un usuario", description = "Devuelve un usuario. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve el usuario"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes"),
    @ApiResponse(responseCode = "404", description = "No encontrado: no existe")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/{id}")
  ResponseEntity<UserDto> getById(
      @Parameter(description = "Identificador del usuario.") @PathVariable Integer id);

  /**
   * POST /api/v1/users: crea un usuario. Solo ADMIN.
   *
   * @param dto datos del usuario, con la contraseña en claro y el id del rol.
   * @return 201 con el usuario creado, 400 si los datos no son válidos, 404 si el rol no existe o
   *     409 si el nombre de usuario o el email ya existen.
   */
  @Operation(summary = "Crea un usuario", description = "Crea un usuario. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Devuelve el usuario creado"),
    @ApiResponse(
        responseCode = "400",
        description = "Petición no válida: los datos no son válidos"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes"),
    @ApiResponse(responseCode = "404", description = "No encontrado: el rol no existe"),
    @ApiResponse(
        responseCode = "409",
        description = "Conflicto: el nombre de usuario o el email ya existen")
  })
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
  @Operation(
      summary = "Edita un usuario completo",
      description = "Edita un usuario completo. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Devuelve el usuario actualizado"),
    @ApiResponse(
        responseCode = "400",
        description = "Petición no válida: los datos enviados no cumplen las validaciones"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes"),
    @ApiResponse(
        responseCode = "404",
        description = "No encontrado: el recurso solicitado no existe"),
    @ApiResponse(
        responseCode = "409",
        description = "Conflicto: duplicado, recurso en uso o estado no válido")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{id}")
  ResponseEntity<UserDto> update(
      @Parameter(description = "Identificador del usuario.") @PathVariable Integer id,
      @RequestBody @Valid UserUpdateDto dto);

  /**
   * DELETE /api/v1/users/{id}: borra un usuario. Solo ADMIN.
   *
   * @param id identificador del usuario.
   * @return 204 sin contenido, 404 si no existe o 409 si tiene perfiles asociados.
   */
  @Operation(summary = "Borra un usuario", description = "Borra un usuario. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Sin contenido"),
    @ApiResponse(
        responseCode = "401",
        description = "No autenticado: falta el token JWT o no es válido"),
    @ApiResponse(
        responseCode = "403",
        description = "Acceso denegado: el usuario no tiene permisos suficientes"),
    @ApiResponse(responseCode = "404", description = "No encontrado: no existe"),
    @ApiResponse(responseCode = "409", description = "Conflicto: tiene perfiles asociados")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{id}")
  ResponseEntity<Void> delete(
      @Parameter(description = "Identificador del usuario.") @PathVariable Integer id);
}
