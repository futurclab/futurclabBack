package org.vedruna.futurjob.persistance.exception;

/**
 * Excepción lanzada cuando la contraseña actual indicada no coincide con la
 * almacenada. Se traduce
 * en una respuesta 400.
 */
public class InvalidPasswordException extends RuntimeException {

    /**
     * Crea la excepción con el motivo del fallo.
     *
     * @param message motivo del error.
     */
    public InvalidPasswordException(String message) {
        super(message);
    }
}