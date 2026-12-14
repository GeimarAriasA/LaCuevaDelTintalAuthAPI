package com.cuevadeltintal.auth.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cuevadeltintal.auth.dto.LoginRequest;
import com.cuevadeltintal.auth.dto.RegistroRequest;
import com.cuevadeltintal.auth.excepcion.AutenticacionFallidaException;
import com.cuevadeltintal.auth.excepcion.UsuarioExistenteException;
import com.cuevadeltintal.auth.modelo.Usuario;
import com.cuevadeltintal.auth.repositorio.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Pruebas unitarias de la logica de registro e inicio de sesion. */
@ExtendWith(MockitoExtension.class)
class AutenticacionServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private final BCryptPasswordEncoder cifrador = new BCryptPasswordEncoder();
    private AutenticacionService servicio;

    @BeforeEach
    void preparar() {
        servicio = new AutenticacionService(usuarioRepository, cifrador);
    }

    @Test
    void registraUsuarioConContrasenaCifradaYEnMinusculas() {
        when(usuarioRepository.existsByNombreUsuario("cajero1")).thenReturn(false);

        String usuario = servicio.registrar(new RegistroRequest(" Cajero1 ", "Clave2026"));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(guardado.capture());
        assertThat(usuario).isEqualTo("cajero1");
        assertThat(guardado.getValue().getContrasena()).isNotEqualTo("Clave2026").startsWith("$2a$");
        assertThat(cifrador.matches("Clave2026", guardado.getValue().getContrasena())).isTrue();
    }

    @Test
    void noPermiteRegistrarUsuarioRepetido() {
        when(usuarioRepository.existsByNombreUsuario("admin")).thenReturn(true);

        assertThatThrownBy(() -> servicio.registrar(new RegistroRequest("ADMIN", "Clave2026")))
                .isInstanceOf(UsuarioExistenteException.class)
                .hasMessageContaining("ya esta registrado");
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void autenticaConCredencialesCorrectas() {
        Usuario cuenta = new Usuario("admin", cifrador.encode("Clave2026"));
        when(usuarioRepository.findByNombreUsuario("admin")).thenReturn(Optional.of(cuenta));

        assertThat(servicio.autenticar(new LoginRequest("Admin", "Clave2026"))).isEqualTo("admin");
    }

    @Test
    void fallaConContrasenaIncorrecta() {
        Usuario cuenta = new Usuario("admin", cifrador.encode("Clave2026"));
        when(usuarioRepository.findByNombreUsuario("admin")).thenReturn(Optional.of(cuenta));

        assertThatThrownBy(() -> servicio.autenticar(new LoginRequest("admin", "OtraClave1")))
                .isInstanceOf(AutenticacionFallidaException.class);
    }

    @Test
    void fallaConUsuarioInexistente() {
        when(usuarioRepository.findByNombreUsuario("nadie")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.autenticar(new LoginRequest("nadie", "Clave2026")))
                .isInstanceOf(AutenticacionFallidaException.class)
                .hasMessageContaining("Error en la autenticacion");
    }
}
