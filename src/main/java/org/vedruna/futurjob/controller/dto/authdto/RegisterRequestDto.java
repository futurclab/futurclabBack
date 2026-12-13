package org.vedruna.futurjob.controller.dto.authdto;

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
 * Incluye el nombre de usuario, la contraseña y la dirección de correo
 * electrónico.
 */
public class RegisterRequestDto {

  @NotBlank
  String username;

  @NotBlank
  String password;

  @Email
  String email;
}
