package com.cuevadeltintal.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe el servicio de inicio de sesion.
 *
 * @param usuario    nombre de usuario registrado
 * @param contrasena contrasena de la cuenta
 */
public record LoginRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(max = 30, message = "El usuario no puede superar 30 caracteres")
        String usuario,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(max = 64, message = "La contrasena no puede superar 64 caracteres")
        String contrasena) {
}
