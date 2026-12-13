package org.vedruna.futurjob.controller.dto.authdto;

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
 * Incluye el nombre de usuario y la contraseña proporcionados
 * por el usuario.
 */
public class LoginRequestDto {

  @NotBlank
  String username;

  @NotBlank
  String password;
}
