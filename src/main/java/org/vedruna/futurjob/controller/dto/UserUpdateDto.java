package org.vedruna.futurjob.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;

/**
 * DTO de entrada para que un administrador edite un usuario completo. La contraseña es opcional: si
 * no se envía, se conserva la actual. La respuesta nunca devuelve la contraseña (se usa {@link
 * UserDto}).
 */
@Data
@Schema(description = "DTO de entrada para que un administrador edite un usuario completo.")
public class UserUpdateDto {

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

  /**
   * Nueva contraseña en claro (opcional, entre 8 y 100 caracteres). Si es nula o vacía, no se
   * cambia.
   */
  @Schema(
      description =
          "Nueva contraseña en claro (opcional, entre 8 y 100 caracteres). Si es nula o vacía, no se cambia.")
  @Size(min = 8, max = 100)
  private String password;

  /** Id del rol del usuario (obligatorio, debe existir). */
  @Schema(description = "Id del rol del usuario (obligatorio, debe existir).")
  @NotNull
  private Integer rolId;

  /** Indica si la cuenta está bloqueada (obligatorio). */
  @Schema(description = "Indica si la cuenta está bloqueada (obligatorio).")
  @NotNull
  private Boolean isLocked;

  /** Indica si la cuenta está activa (obligatorio). */
  @Schema(description = "Indica si la cuenta está activa (obligatorio).")
  @NotNull
  private Boolean isEnabled;

  /** Fecha de expiración de la cuenta (obligatoria). */
  @Schema(description = "Fecha de expiración de la cuenta (obligatoria).")
  @NotNull
  private LocalDate accountExpirationDate;

  /** Fecha de expiración de las credenciales (obligatoria). */
  @Schema(description = "Fecha de expiración de las credenciales (obligatoria).")
  @NotNull
  private LocalDate credentialsExpirationDate;
}
