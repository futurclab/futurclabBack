package org.vedruna.futurjob.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.Data;

@Data
/**
 * DTO que representa la información de un usuario que se devuelve desde la API.
 *
 * <p>Incluye sus datos identificativos, fechas de creación y expiración, estado de bloqueo, estado
 * de activación y nombre del rol.
 *
 * <p>No expone la contraseña ni otros datos internos de autenticación.
 */
@Schema(
    description = "DTO que representa la información de un usuario que se devuelve desde la API.")
public class UserDto {

  /** Identificador del usuario. */
  @Schema(
      description = "Identificador del usuario.",
      accessMode = Schema.AccessMode.READ_ONLY,
      example = "1")
  Integer userId;

  /** Nombre de usuario único. */
  @Schema(description = "Nombre de usuario único.", example = "maria_lopez")
  String username;

  /** Email único del usuario. */
  @Schema(description = "Email único del usuario.", example = "maria@example.com")
  String email;

  /** Fecha en la que se creó la cuenta. */
  @Schema(description = "Fecha en la que se creó la cuenta.", example = "2026-12-13")
  LocalDate createDate;

  /** Fecha en la que caduca la cuenta. */
  @Schema(description = "Fecha en la que caduca la cuenta.", example = "2028-12-13")
  LocalDate accountExpirationDate;

  /** Indica si la cuenta está bloqueada (por ejemplo, tras 3 intentos de login fallidos). */
  @Schema(
      description =
          "Indica si la cuenta está bloqueada (por ejemplo, tras 3 intentos de login fallidos).",
      example = "false")
  Boolean isLocked;

  /** Fecha en la que caducan las credenciales. */
  @Schema(description = "Fecha en la que caducan las credenciales.", example = "2027-12-13")
  LocalDate credentialsExpirationDate;

  /** Indica si la cuenta está activa. */
  @Schema(description = "Indica si la cuenta está activa.", example = "true")
  Boolean isEnabled;

  /** Nombre del rol del usuario. */
  @Schema(description = "Nombre del rol del usuario.", example = "USER")
  String userRolName;
}
