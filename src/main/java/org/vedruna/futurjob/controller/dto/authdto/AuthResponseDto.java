package org.vedruna.futurjob.controller.dto.authdto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
/**
 * DTO que representa la respuesta devuelta por el sistema después de
 * una autenticación correcta.
 *
 * Contiene el tipo de token, el Access Token, el tiempo de expiración,
 * el Refresh Token y el ámbito de autorización.
 */
public class AuthResponseDto {

  @JsonProperty("token_type")
  final String tokenType = "Bearer";

  @JsonProperty("access_token")
  String accessToken;

  @JsonProperty("expires_in")
  Long expiresIn;

  @JsonProperty("refresh_token")
  String refreshToken;

  @JsonProperty("scope")
  String scope;
}
