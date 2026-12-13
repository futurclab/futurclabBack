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
 * DTO utilizado para solicitar la renovación de un Access Token.
 *
 * <p>Contiene el Refresh Token que permite obtener un nuevo token de acceso sin volver a iniciar
 * sesión.
 */
@Schema(description = "DTO utilizado para solicitar la renovación de un Access Token.")
public class RefreshRequestDto {
  /** El Refresh Token que se desea canjear por un nuevo Access Token. */
  @Schema(
      description = "El Refresh Token que se desea canjear por un nuevo Access Token.",
      example = "eyJhbGciOiJIUzI1NiJ9...")
  @NotBlank
  String refreshToken;
}
