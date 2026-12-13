package org.vedruna.futurjob.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO de entrada para que la empresa acepte o rechace una solicitud. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO de entrada para que la empresa acepte o rechace una solicitud.")
public class ApplicationStatusUpdateDto {

  /** Nuevo estado de la solicitud (obligatorio): {@code ACEPTADA} o {@code RECHAZADA}. */
  @Schema(
      description = "Nuevo estado de la solicitud (obligatorio): ACEPTADA o RECHAZADA.",
      example = "ACEPTADA")
  @NotBlank
  @Pattern(regexp = "ACEPTADA|RECHAZADA", message = "debe ser ACEPTADA o RECHAZADA")
  private String status;
}
