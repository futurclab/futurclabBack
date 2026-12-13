package org.vedruna.futurjob.controller.dto.authdto;

import io.swagger.v3.oas.annotations.media.Schema;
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
 * DTO que contiene los datos necesarios para iniciar sesión.
 *
 * <p>Incluye el nombre de usuario y la contraseña proporcionados por el usuario.
 */
@Schema(description = "DTO que contiene los datos necesarios para iniciar sesión.")
public class LoginRequestDto {

  @Schema(description = "Nombre de usuario con el que se inicia sesión.", example = "maria_lopez")
  @NotBlank
  String username;

  @Schema(
      description = "Contraseña del usuario.",
      accessMode = Schema.AccessMode.WRITE_ONLY,
      example = "Secreta123")
  @NotBlank
  String password;
}
