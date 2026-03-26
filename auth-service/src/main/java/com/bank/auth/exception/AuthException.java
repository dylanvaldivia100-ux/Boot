package com.bank.auth.exception;

/**
 * Excepción de autenticación para errores de credenciales, tokens inválidos
 * y violaciones de reglas de seguridad.
 */
public class AuthException extends RuntimeException {

    /**
     * Crea una excepción con mensaje descriptivo.
     * @param message descripción del error de autenticación
     */
    public AuthException(final String message) {
        super(message);
    }
}
