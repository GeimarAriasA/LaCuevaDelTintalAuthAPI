package com.cuevadeltintal.auth.controlador;

import com.cuevadeltintal.auth.dto.RespuestaAutenticacion;
import com.cuevadeltintal.auth.excepcion.AutenticacionFallidaException;
import com.cuevadeltintal.auth.excepcion.UsuarioExistenteException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Convierte las excepciones del servicio en respuestas JSON con el codigo HTTP adecuado.
 */
@RestControllerAdvice
public class ManejadorErrores {

    /** 400: los datos no cumplen las validaciones (campos vacios, longitudes, formato). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaAutenticacion manejarValidacion(MethodArgumentNotValidException excepcion) {
        Map<String, String> errores = new LinkedHashMap<>();
        excepcion.getBindingResult().getFieldErrors()
                .forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return RespuestaAutenticacion.errorValidacion(errores);
    }

    /** 400: el cuerpo de la peticion no es un JSON valido. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaAutenticacion manejarJsonInvalido(HttpMessageNotReadableException excepcion) {
        return RespuestaAutenticacion.error("El cuerpo de la peticion debe ser un JSON valido");
    }

    /** 409: el nombre de usuario ya esta registrado. */
    @ExceptionHandler(UsuarioExistenteException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public RespuestaAutenticacion manejarUsuarioExistente(UsuarioExistenteException excepcion) {
        return RespuestaAutenticacion.error(excepcion.getMessage());
    }

    /** 401: usuario o contrasena incorrectos. */
    @ExceptionHandler(AutenticacionFallidaException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public RespuestaAutenticacion manejarAutenticacionFallida(AutenticacionFallidaException excepcion) {
        return RespuestaAutenticacion.error(excepcion.getMessage());
    }
}
