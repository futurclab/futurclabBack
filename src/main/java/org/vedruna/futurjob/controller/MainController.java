package org.vedruna.futurjob.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.vedruna.futurjob.controller.dto.MainDto;

/**
 * Controlador que expone endpoints de prueba para comprobar los permisos de acceso de usuarios
 * públicos, autenticados y administradores.
 */
@Tag(name = "Main", description = "Test endpoints")
@Validated
@RequestMapping("/api/v1/main")
public interface MainController {

  /**
   * Endpoint accesible sin autenticación.
   *
   * @return respuesta HTTP 200 con un mensaje público.
   */
  @GetMapping("/public")
  ResponseEntity<MainDto> index();

  /**
   * Endpoint que requiere un usuario autenticado.
   *
   * @return respuesta HTTP 200 con un mensaje privado.
   */
  @GetMapping("/private")
  ResponseEntity<MainDto> privateIndex();

  /**
   * Endpoint reservado a usuarios con rol ADMIN.
   *
   * @return respuesta HTTP 200 con un mensaje de administrador.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/admin")
  ResponseEntity<MainDto> adminIndex();
}
