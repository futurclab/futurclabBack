package org.vedruna.futurjob.controller.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
/**
 * DTO que representa la información de un usuario que se devuelve desde la API.
 *
 * <p>Incluye sus datos identificativos, fechas de creación y expiración, estado de bloqueo, estado
 * de activación y nombre del rol.
 *
 * <p>No expone la contraseña ni otros datos internos de autenticación.
 */
public class UserDto {

  Integer userId;

  String username;

  String email;

  LocalDate createDate;

  LocalDate accountExpirationDate;

  Boolean isLocked;

  LocalDate credentialsExpirationDate;

  Boolean isEnabled;

  String userRolName;
}
