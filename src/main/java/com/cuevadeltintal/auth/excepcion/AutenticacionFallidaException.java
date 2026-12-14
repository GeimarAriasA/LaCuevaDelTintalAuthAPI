package com.cuevadeltintal.auth.excepcion;

/**
 * Se lanza cuando el usuario no existe o la contrasena no coincide.
 * Por seguridad se usa el mismo mensaje en ambos casos, asi no se revela
 * cuales usuarios estan registrados.
 */
public class AutenticacionFallidaException extends RuntimeException {

    public AutenticacionFallidaException() {
        super("Error en la autenticacion: usuario o contrasena incorrectos");
    }
}
