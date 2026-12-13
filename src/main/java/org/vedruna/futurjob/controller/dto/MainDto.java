package org.vedruna.futurjob.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
/**
 * DTO sencillo utilizado para transportar mensajes de respuesta desde los endpoints de prueba del
 * controlador principal.
 */
public class MainDto {
  String message;
}
