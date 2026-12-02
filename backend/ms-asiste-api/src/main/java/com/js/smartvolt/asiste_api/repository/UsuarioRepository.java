package com.js.smartvolt.asiste_api.repository;

import com.js.smartvolt.asiste_api.model.Rol;
import com.js.smartvolt.asiste_api.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de los usuarios.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    Optional<Usuario> findByCodigo(String codigo);

    Optional<Usuario> findByCorreoIgnoreCaseAndPasswordHash(String correo, String passwordHash);

    boolean existsByCorreoIgnoreCase(String correo);

    List<Usuario> findByRol(Rol rol);

    List<Usuario> findByActivo(Boolean activo);

    List<Usuario> findByFaena_Id(Long faenaId);

    long countByFaena_Id(Long faenaId);
}
