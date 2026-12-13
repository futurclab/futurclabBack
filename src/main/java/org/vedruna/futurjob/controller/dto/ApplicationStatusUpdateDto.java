package org.vedruna.futurjob.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO de entrada para que la empresa acepte o rechace una solicitud. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationStatusUpdateDto {

  /** Nuevo estado de la solicitud (obligatorio): {@code ACEPTADA} o {@code RECHAZADA}. */
  @NotBlank
  @Pattern(regexp = "ACEPTADA|RECHAZADA", message = "debe ser ACEPTADA o RECHAZADA")
  private String status;
}
