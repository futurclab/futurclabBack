package org.vedruna.futurjob.controller.dto.authdto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO con los datos necesarios para cambiar la contraseña del usuario autenticado.
 *
 * <p>Solo se usa como entrada: nunca se devuelve en ninguna respuesta.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(
    description =
        "DTO con los datos necesarios para cambiar la contraseña del usuario autenticado.")
public class ChangePasswordRequestDto {

  /** Contraseña actual del usuario, que se comprueba contra la almacenada (obligatoria). */
  @Schema(
      description =
          "Contraseña actual del usuario, que se comprueba contra la almacenada (obligatoria).",
      accessMode = Schema.AccessMode.WRITE_ONLY,
      example = "Secreta123")
  @NotBlank
  String currentPassword;

  /** Contraseña nueva en texto plano; se cifra con BCrypt antes de guardarla (8-100 caracteres). */
  @Schema(
      description =
          "Contraseña nueva en texto plano; se cifra con BCrypt antes de guardarla (8-100 caracteres).")
  @NotBlank
  @Size(min = 8, max = 100)
  String newPassword;
}
