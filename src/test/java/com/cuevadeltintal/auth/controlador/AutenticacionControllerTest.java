package com.cuevadeltintal.auth.controlador;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cuevadeltintal.auth.excepcion.AutenticacionFallidaException;
import com.cuevadeltintal.auth.excepcion.UsuarioExistenteException;
import com.cuevadeltintal.auth.servicio.AutenticacionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Pruebas del servicio web: codigos HTTP y mensajes JSON de cada caso. */
@WebMvcTest(AutenticacionController.class)
class AutenticacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AutenticacionService autenticacionService;

    private org.springframework.test.web.servlet.ResultActions enviar(String ruta, String json) throws Exception {
        return mockMvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void registroCorrectoDevuelve201() throws Exception {
        when(autenticacionService.registrar(any())).thenReturn("cajero1");

        enviar("/api/auth/registro", "{\"usuario\":\"cajero1\",\"contrasena\":\"Clave2026\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.exito").value(true))
                .andExpect(jsonPath("$.mensaje").value("Usuario registrado correctamente"));
    }

    @Test
    void registroConDatosInvalidosDevuelve400() throws Exception {
        enviar("/api/auth/registro", "{\"usuario\":\"ab$\",\"contrasena\":\"corta\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.exito").value(false))
                .andExpect(jsonPath("$.errores.usuario").exists())
                .andExpect(jsonPath("$.errores.contrasena").exists());
    }

    @Test
    void registroDeUsuarioRepetidoDevuelve409() throws Exception {
        when(autenticacionService.registrar(any())).thenThrow(new UsuarioExistenteException("admin"));

        enviar("/api/auth/registro", "{\"usuario\":\"admin\",\"contrasena\":\"Clave2026\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El usuario admin ya esta registrado"));
    }

    @Test
    void loginCorrectoDevuelveAutenticacionSatisfactoria() throws Exception {
        when(autenticacionService.autenticar(any())).thenReturn("admin");

        enviar("/api/auth/login", "{\"usuario\":\"admin\",\"contrasena\":\"Clave2026\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exito").value(true))
                .andExpect(jsonPath("$.mensaje").value("Autenticacion satisfactoria"))
                .andExpect(jsonPath("$.usuario").value("admin"));
    }

    @Test
    void loginIncorrectoDevuelveErrorEnLaAutenticacion() throws Exception {
        when(autenticacionService.autenticar(any())).thenThrow(new AutenticacionFallidaException());

        enviar("/api/auth/login", "{\"usuario\":\"admin\",\"contrasena\":\"Incorrecta1\"}")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.exito").value(false))
                .andExpect(jsonPath("$.mensaje").value("Error en la autenticacion: usuario o contrasena incorrectos"));
    }

    @Test
    void loginSinDatosDevuelve400() throws Exception {
        enviar("/api/auth/login", "{\"usuario\":\"\",\"contrasena\":\"\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.usuario").value("El usuario es obligatorio"));
    }

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        enviar("/api/auth/login", "{usuario: admin")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El cuerpo de la peticion debe ser un JSON valido"));
    }
}
