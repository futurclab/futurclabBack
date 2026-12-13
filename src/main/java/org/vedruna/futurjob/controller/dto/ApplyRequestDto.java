package org.vedruna.futurjob.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para postularse a una oferta. El estudiante se obtiene del token y la oferta, de
 * la URL, así que solo viaja el mensaje.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplyRequestDto {

  /** Mensaje del estudiante a la empresa (obligatorio, máximo 2000 caracteres). */
  @NotBlank
  @Size(max = 2000)
  private String message;
}
