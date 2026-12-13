package org.vedruna.futurjob.service;

/** Interfaz que define el control en caché de los intentos fallidos de login. */
public interface LoginAttemptService {

  /**
   * Registra un intento de login fallido.
   *
   * @param username nombre del usuario que ha fallado.
   * @return número de intentos fallidos acumulados, incluido este.
   */
  int registerFailure(String username);

  /**
   * Borra el contador de intentos fallidos de un usuario.
   *
   * @param username nombre del usuario.
   */
  void reset(String username);

  /**
   * Consulta los intentos fallidos acumulados de un usuario.
   *
   * @param username nombre del usuario.
   * @return número de intentos fallidos, 0 si no tiene ninguno.
   */
  int getFailures(String username);
}
