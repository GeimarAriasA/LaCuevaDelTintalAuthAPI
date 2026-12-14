package com.cuevadeltintal.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe el servicio de registro.
 * Las anotaciones validan el formato antes de llegar al servicio.
 *
 * @param usuario    nombre de usuario: 4 a 30 caracteres (letras, numeros, punto, guion o guion bajo)
 * @param contrasena contrasena: 8 a 64 caracteres con al menos una letra y un numero
 */
public record RegistroRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(min = 4, max = 30, message = "El usuario debe tener entre 4 y 30 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9._-]*$",
                message = "El usuario solo admite letras, numeros, punto, guion y guion bajo")
        String usuario,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 8, max = 64, message = "La contrasena debe tener entre 8 y 64 caracteres")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9]).*$",
                message = "La contrasena debe tener al menos una letra y un numero")
        String contrasena) {
}
