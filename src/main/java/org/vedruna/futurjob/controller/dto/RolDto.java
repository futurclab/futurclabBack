package org.vedruna.futurjob.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de entrada y salida del rol. Evita exponer la entidad JPA directamente y valida los datos
 * recibidos con Hibernate Validator.
 */
@Data
@Schema(description = "DTO de entrada y salida del rol.")
public class RolDto {

  /** Identificador del rol. Solo se devuelve; se ignora al crear o editar. */
  @Schema(
      description = "Identificador del rol. Solo se devuelve; se ignora al crear o editar.",
      accessMode = Schema.AccessMode.READ_ONLY)
  private Integer rolId;

  /** Nombre del rol (obligatorio, máximo 45 caracteres). */
  @Schema(description = "Nombre del rol (obligatorio, máximo 45 caracteres).")
  @NotBlank
  @Size(max = 45)
  private String rolName;
}
