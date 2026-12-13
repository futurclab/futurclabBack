package org.vedruna.futurjob.controller.dto.authdto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
/**
 * DTO que representa la respuesta devuelta por el sistema después de una autenticación correcta.
 *
 * <p>Contiene el tipo de token, el Access Token, el tiempo de expiración, el Refresh Token y el
 * ámbito de autorización.
 */
@Schema(
    description =
        "DTO que representa la respuesta devuelta por el sistema después de una autenticación correcta.")
public class AuthResponseDto {

  /** Tipo de token. Siempre es Bearer. */
  @Schema(
      description = "Tipo de token. Siempre es Bearer.",
      accessMode = Schema.AccessMode.READ_ONLY,
      example = "Bearer")
  @JsonProperty("token_type")
  final String tokenType = "Bearer";

  /** Token JWT de acceso, que se envía en la cabecera Authorization. */
  @Schema(
      description = "Token JWT de acceso, que se envía en la cabecera Authorization.",
      accessMode = Schema.AccessMode.READ_ONLY,
      example = "eyJhbGciOiJIUzI1NiJ9...")
  @JsonProperty("access_token")
  String accessToken;

  /** Segundos de vida del access token. */
  @Schema(
      description = "Segundos de vida del access token.",
      accessMode = Schema.AccessMode.READ_ONLY,
      example = "3600")
  @JsonProperty("expires_in")
  Long expiresIn;

  /** Token JWT de renovación, que permite obtener un access token nuevo. */
  @Schema(
      description = "Token JWT de renovación, que permite obtener un access token nuevo.",
      accessMode = Schema.AccessMode.READ_ONLY,
      example = "eyJhbGciOiJIUzI1NiJ9...")
  @JsonProperty("refresh_token")
  String refreshToken;

  /** Ámbito de autorización. Actualmente no se usa y puede ser nulo. */
  @Schema(
      description = "Ámbito de autorización. Actualmente no se usa y puede ser nulo.",
      accessMode = Schema.AccessMode.READ_ONLY)
  @JsonProperty("scope")
  String scope;
}
