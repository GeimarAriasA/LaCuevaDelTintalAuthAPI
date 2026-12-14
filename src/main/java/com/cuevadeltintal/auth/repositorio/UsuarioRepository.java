package com.cuevadeltintal.auth.repositorio;

import com.cuevadeltintal.auth.modelo.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla usuario_servicio. Spring Data JPA genera las consultas
 * a partir del nombre de cada metodo.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    /** Busca una cuenta por su nombre de usuario. */
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    /** Indica si ya existe una cuenta con ese nombre de usuario. */
    boolean existsByNombreUsuario(String nombreUsuario);
}
