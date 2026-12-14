package com.cuevadeltintal.auth.servicio;

import com.cuevadeltintal.auth.dto.LoginRequest;
import com.cuevadeltintal.auth.dto.RegistroRequest;
import com.cuevadeltintal.auth.excepcion.AutenticacionFallidaException;
import com.cuevadeltintal.auth.excepcion.UsuarioExistenteException;
import com.cuevadeltintal.auth.modelo.Usuario;
import com.cuevadeltintal.auth.repositorio.UsuarioRepository;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio del registro y del inicio de sesion.
 */
@Service
public class AutenticacionService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder cifrador;

    public AutenticacionService(UsuarioRepository usuarioRepository, PasswordEncoder cifrador) {
        this.usuarioRepository = usuarioRepository;
        this.cifrador = cifrador;
    }

    /**
     * Registra una cuenta nueva.
     * El nombre de usuario se guarda en minusculas y la contrasena cifrada con BCrypt.
     *
     * @return el nombre de usuario registrado
     * @throws UsuarioExistenteException si el usuario ya existe
     */
    @Transactional
    public String registrar(RegistroRequest solicitud) {
        String usuario = normalizar(solicitud.usuario());
        if (usuarioRepository.existsByNombreUsuario(usuario)) {
            throw new UsuarioExistenteException(usuario);
        }
        usuarioRepository.save(new Usuario(usuario, cifrador.encode(solicitud.contrasena())));
        return usuario;
    }

    /**
     * Verifica el usuario y la contrasena.
     * La contrasena recibida se compara con el hash guardado usando BCrypt.
     *
     * @return el nombre de usuario autenticado
     * @throws AutenticacionFallidaException si el usuario no existe o la contrasena no coincide
     */
    @Transactional(readOnly = true)
    public String autenticar(LoginRequest solicitud) {
        Usuario cuenta = usuarioRepository.findByNombreUsuario(normalizar(solicitud.usuario()))
                .orElseThrow(AutenticacionFallidaException::new);
        if (!cifrador.matches(solicitud.contrasena(), cuenta.getContrasena())) {
            throw new AutenticacionFallidaException();
        }
        return cuenta.getNombreUsuario();
    }

    /** Quita espacios y pasa a minusculas para que "Admin" y "admin" sean el mismo usuario. */
    private String normalizar(String usuario) {
        return usuario.trim().toLowerCase(Locale.ROOT);
    }
}
