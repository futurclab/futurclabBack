package org.vedruna.futurjob.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
/**
 * DTO sencillo utilizado para transportar mensajes de respuesta desde los endpoints de prueba del
 * controlador principal.
 */
@Schema(
    description =
        "DTO sencillo utilizado para transportar mensajes de respuesta desde los endpoints de prueba del controlador principal.")
public class MainDto {
  /** Mensaje de respuesta del endpoint de prueba. */
  @Schema(
      description = "Mensaje de respuesta del endpoint de prueba.",
      example = "Hola, endpoint público")
  String message;
}
