package org.vedruna.futurjob.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;

/**
 * DTO de entrada y salida de una solicitud. Las relaciones viajan solo como ids, de modo que nunca
 * se exponen entidades completas (ni la contraseña de un usuario).
 */
@Data
@Schema(description = "DTO de entrada y salida de una solicitud.")
public class ApplicationDto {

  /** Identificador. Solo se devuelve; se ignora al crear o editar. */
  @Schema(
      description = "Identificador. Solo se devuelve; se ignora al crear o editar.",
      accessMode = Schema.AccessMode.READ_ONLY)
  private Integer applicationId;

  /** Fecha de la solicitud (obligatoria). */
  @Schema(description = "Fecha de la solicitud (obligatoria).", example = "2026-12-13")
  @NotNull
  private LocalDate applicationDate;

  /** Estado de la solicitud (obligatorio, máximo 255 caracteres). */
  @Schema(description = "Estado de la solicitud (obligatorio, máximo 255 caracteres).")
  @NotBlank
  @Size(max = 255)
  private String status;

  /** Mensaje del estudiante (obligatorio). */
  @Schema(
      description = "Mensaje del estudiante (obligatorio).",
      example = "Me interesa mucho esta oferta.")
  @NotBlank
  private String message;

  /** Id de la oferta a la que se postula (obligatorio, debe existir). */
  @Schema(description = "Id de la oferta a la que se postula (obligatorio, debe existir).")
  @NotNull
  private Integer offerId;

  /** Id de el estudiante que se postula (obligatorio, debe existir). */
  @Schema(description = "Id de el estudiante que se postula (obligatorio, debe existir).")
  @NotNull
  private Integer studentId;
}
