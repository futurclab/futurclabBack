package org.vedruna.futurjob;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicación FuturJob.
 *
 * <p>Se encarga de iniciar el contexto de Spring Boot y poner en marcha todos los componentes y
 * servicios de la aplicación.
 */
@SpringBootApplication
public class FuturjobApplication {

  /**
   * Punto de entrada de la aplicación: arranca el contexto de Spring Boot.
   *
   * @param args argumentos de la línea de comandos (no se usan)
   */
  public static void main(String[] args) {
    SpringApplication.run(FuturjobApplication.class, args);
  }
}
