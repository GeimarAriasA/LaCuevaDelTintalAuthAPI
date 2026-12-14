package com.cuevadeltintal.auth.excepcion;

/** Se lanza cuando se intenta registrar un nombre de usuario que ya existe. */
public class UsuarioExistenteException extends RuntimeException {

    public UsuarioExistenteException(String usuario) {
        super("El usuario " + usuario + " ya esta registrado");
    }
}
