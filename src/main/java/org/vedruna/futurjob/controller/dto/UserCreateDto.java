package org.vedruna.futurjob.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de entrada para que un administrador cree un usuario. Incluye la contraseña en claro, que el
 * servicio cifra con BCrypt antes de guardarla; la respuesta nunca la devuelve (se usa {@link
 * UserDto}). Las fechas y los indicadores de cuenta se asignan automáticamente.
 */
@Data
@Schema(description = "DTO de entrada para que un administrador cree un usuario.")
public class UserCreateDto {

  /** Nombre de usuario (obligatorio, único, máximo 45 caracteres). */
  @Schema(description = "Nombre de usuario (obligatorio, único, máximo 45 caracteres).")
  @NotBlank
  @Size(max = 45)
  private String username;

  /** Email del usuario (obligatorio, único y con formato válido, máximo 150 caracteres). */
  @Schema(
      description =
          "Email del usuario (obligatorio, único y con formato válido, máximo 150 caracteres).")
  @NotBlank
  @Email
  @Size(max = 150)
  private String email;

  /** Contraseña en claro (obligatoria, entre 8 y 100 caracteres). Se guarda cifrada. */
  @Schema(
      description =
          "Contraseña en claro (obligatoria, entre 8 y 100 caracteres). Se guarda cifrada.")
  @NotBlank
  @Size(min = 8, max = 100)
  private String password;

  /** Id del rol del usuario (obligatorio, debe existir). */
  @Schema(description = "Id del rol del usuario (obligatorio, debe existir).")
  @NotNull
  private Integer rolId;
}
