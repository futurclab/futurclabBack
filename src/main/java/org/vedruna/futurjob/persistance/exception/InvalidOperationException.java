package org.vedruna.futurjob.persistance.exception;

/**
 * Excepción lanzada cuando una operación de negocio no se puede realizar en el estado actual del
 * recurso (por ejemplo, postularse a una oferta cerrada o responder una solicitud ya respondida).
 */
public class InvalidOperationException extends RuntimeException {

  /**
   * Crea la excepción con el motivo del rechazo.
   *
   * @param message motivo por el que la operación no está permitida.
   */
  public InvalidOperationException(String message) {
    super(message);
  }
}
