package com.cuevadeltintal.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

/**
 * Respuesta JSON que devuelve el servicio web.
 * Los campos nulos no se incluyen en el JSON.
 *
 * @param exito   true si la operacion fue correcta
 * @param mensaje mensaje para mostrar al usuario
 * @param usuario nombre de usuario (solo en respuestas exitosas)
 * @param errores errores de validacion por campo (solo cuando los datos son invalidos)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RespuestaAutenticacion(
        boolean exito,
        String mensaje,
        String usuario,
        Map<String, String> errores) {

    /** Crea una respuesta exitosa. */
    public static RespuestaAutenticacion exitosa(String mensaje, String usuario) {
        return new RespuestaAutenticacion(true, mensaje, usuario, null);
    }

    /** Crea una respuesta de error sin detalle por campo. */
    public static RespuestaAutenticacion error(String mensaje) {
        return new RespuestaAutenticacion(false, mensaje, null, null);
    }

    /** Crea una respuesta de error con los errores de validacion de cada campo. */
    public static RespuestaAutenticacion errorValidacion(Map<String, String> errores) {
        return new RespuestaAutenticacion(false, "Revise los datos enviados", null, errores);
    }
}
