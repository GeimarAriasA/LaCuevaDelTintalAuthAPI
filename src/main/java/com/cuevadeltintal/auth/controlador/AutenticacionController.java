package com.cuevadeltintal.auth.controlador;

import com.cuevadeltintal.auth.dto.LoginRequest;
import com.cuevadeltintal.auth.dto.RegistroRequest;
import com.cuevadeltintal.auth.dto.RespuestaAutenticacion;
import com.cuevadeltintal.auth.servicio.AutenticacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Servicio web REST de registro e inicio de sesion.
 *
 * <ul>
 *   <li>POST /api/auth/registro: crea una cuenta (201 Created).</li>
 *   <li>POST /api/auth/login: verifica las credenciales (200 OK o 401 Unauthorized).</li>
 * </ul>
 * Los errores los convierte en JSON la clase {@link ManejadorErrores}.
 */
@RestController
@RequestMapping("/api/auth")
public class AutenticacionController {

    private final AutenticacionService autenticacionService;

    public AutenticacionController(AutenticacionService autenticacionService) {
        this.autenticacionService = autenticacionService;
    }

    /** Registra un usuario nuevo con su contrasena. */
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaAutenticacion registrar(@Valid @RequestBody RegistroRequest solicitud) {
        String usuario = autenticacionService.registrar(solicitud);
        return RespuestaAutenticacion.exitosa("Usuario registrado correctamente", usuario);
    }

    /** Inicia sesion: si las credenciales son correctas responde autenticacion satisfactoria. */
    @PostMapping("/login")
    public RespuestaAutenticacion iniciarSesion(@Valid @RequestBody LoginRequest solicitud) {
        String usuario = autenticacionService.autenticar(solicitud);
        return RespuestaAutenticacion.exitosa("Autenticacion satisfactoria", usuario);
    }
}
