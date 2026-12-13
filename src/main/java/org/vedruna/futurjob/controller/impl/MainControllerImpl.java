package org.vedruna.futurjob.controller.impl;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.MainController;
import org.vedruna.futurjob.controller.dto.MainDto;

/**
 * Implementación del controlador principal de la aplicación.
 *
 * <p>Proporciona endpoints de prueba para comprobar el acceso público, el acceso de usuarios
 * autenticados y el acceso exclusivo de administradores.
 */
@CrossOrigin
@RestController
public class MainControllerImpl implements MainController {

  /**
   * Endpoint público de prueba.
   *
   * @return respuesta HTTP 200 con un mensaje de saludo público
   */
  @Override
  public ResponseEntity<MainDto> index() {
    return ResponseEntity.ok(new MainDto("Hello world desde endpoint publico"));
  }

  /**
   * Endpoint de prueba que requiere un usuario autenticado.
   *
   * @return respuesta HTTP 200 con un mensaje de saludo privado
   */
  @Override
  public ResponseEntity<MainDto> privateIndex() {
    return ResponseEntity.ok(new MainDto("Hello world desde endpoint private"));
  }

  /**
   * Endpoint de prueba reservado al rol ADMIN.
   *
   * @return respuesta HTTP 200 con un mensaje de saludo para administradores
   */
  @PreAuthorize("hasRole('ADMIN')")
  @Override
  public ResponseEntity<MainDto> adminIndex() {
    return ResponseEntity.ok(new MainDto("Hello world desde endpoint protegido para admin"));
  }
}
