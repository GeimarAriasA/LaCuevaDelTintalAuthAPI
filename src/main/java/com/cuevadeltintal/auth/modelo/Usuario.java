package com.cuevadeltintal.auth.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Entidad que representa una cuenta de usuario del servicio web.
 * Se guarda en la tabla usuario_servicio de la base de datos cueva_tintal.
 */
@Entity
@Table(name = "usuario_servicio")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    /** Nombre con el que la persona inicia sesion (unico, en minusculas). */
    @Column(name = "nombre_usuario", nullable = false, unique = true, length = 30)
    private String nombreUsuario;

    /** Contrasena cifrada con BCrypt. */
    @Column(name = "contrasena", nullable = false, length = 100)
    private String contrasena;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    /** Constructor vacio requerido por JPA. */
    protected Usuario() {
    }

    public Usuario(String nombreUsuario, String contrasenaCifrada) {
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasenaCifrada;
        this.fechaRegistro = LocalDateTime.now();
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}
