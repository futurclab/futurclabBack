package org.vedruna.futurjob.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de entrada y salida de un perfil de empresa. El usuario propietario viaja solo como id, de
 * modo que nunca se expone la entidad {@code User} ni su contraseña.
 */
@Data
@Schema(description = "DTO de entrada y salida de un perfil de empresa.")
public class CompanyProfileDto {

  /** Identificador del perfil. Solo se devuelve; se ignora al crear o editar. */
  @Schema(
      description = "Identificador del perfil. Solo se devuelve; se ignora al crear o editar.",
      accessMode = Schema.AccessMode.READ_ONLY)
  private Integer companyProfileId;

  /** Nombre de la empresa (obligatorio, único, máximo 255 caracteres). */
  @Schema(description = "Nombre de la empresa (obligatorio, único, máximo 255 caracteres).")
  @NotBlank
  @Size(max = 255)
  private String name;

  /** Sector de la empresa (obligatorio, máximo 255 caracteres). */
  @Schema(description = "Sector de la empresa (obligatorio, máximo 255 caracteres).")
  @NotBlank
  @Size(max = 255)
  private String sector;

  /** Sitio web de la empresa (obligatorio, único, máximo 255 caracteres). */
  @Schema(description = "Sitio web de la empresa (obligatorio, único, máximo 255 caracteres).")
  @NotBlank
  @Size(max = 255)
  private String website;

  /** Ciudad de la empresa (obligatoria, máximo 255 caracteres). */
  @Schema(description = "Ciudad de la empresa (obligatoria, máximo 255 caracteres).")
  @NotBlank
  @Size(max = 255)
  private String city;

  /** Descripción de la empresa (obligatoria). */
  @Schema(description = "Descripción de la empresa (obligatoria).")
  @NotBlank
  private String description;

  /** CIF de la empresa (obligatorio, único, máximo 15 caracteres). */
  @Schema(description = "CIF de la empresa (obligatorio, único, máximo 15 caracteres).")
  @NotBlank
  @Size(max = 15)
  private String cif;

  /** Teléfono de la empresa (obligatorio, único, máximo 45 caracteres). */
  @Schema(description = "Teléfono de la empresa (obligatorio, único, máximo 45 caracteres).")
  @NotBlank
  @Size(max = 45)
  private String phone;

  /** Dirección de la empresa (obligatoria, máximo 255 caracteres). */
  @Schema(description = "Dirección de la empresa (obligatoria, máximo 255 caracteres).")
  @NotBlank
  @Size(max = 255)
  private String address;

  /** Id del usuario al que pertenece el perfil (obligatorio; un usuario solo tiene un perfil). */
  @Schema(
      description =
          "Id del usuario al que pertenece el perfil (obligatorio; un usuario solo tiene un perfil).")
  @NotNull
  private Integer userId;
}
