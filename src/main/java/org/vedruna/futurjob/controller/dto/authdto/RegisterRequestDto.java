package org.vedruna.futurjob.controller.dto.authdto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
/**
 * DTO que contiene los datos necesarios para registrar un nuevo usuario.
 *
 * <p>Incluye el nombre de usuario, la contraseña y la dirección de correo electrónico.
 */
@Schema(description = "DTO que contiene los datos necesarios para registrar un nuevo usuario.")
public class RegisterRequestDto {

  /** Nombre de usuario deseado (único). */
  @Schema(description = "Nombre de usuario deseado (único).", example = "maria_lopez")
  @NotBlank
  String username;

  /** Contraseña en claro. Se guarda cifrada con BCrypt y nunca se devuelve. */
  @Schema(
      description = "Contraseña en claro. Se guarda cifrada con BCrypt y nunca se devuelve.",
      accessMode = Schema.AccessMode.WRITE_ONLY,
      example = "Secreta123")
  @NotBlank
  String password;

  /** Email del usuario (único y con formato válido). */
  @Schema(
      description = "Email del usuario (único y con formato válido).",
      example = "maria@example.com")
  @Email
  String email;
}
