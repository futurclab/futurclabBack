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

  public static void main(String[] args) {
    SpringApplication.run(FuturjobApplication.class, args);
  }
}
