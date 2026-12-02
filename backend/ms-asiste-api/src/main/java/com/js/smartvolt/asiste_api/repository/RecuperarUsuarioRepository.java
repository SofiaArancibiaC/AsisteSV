package com.js.smartvolt.asiste_api.repository;

import com.js.smartvolt.asiste_api.model.RecuperarUsuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Acceso a los datos de recuperacion de contrasena.
 */
@Repository
public interface RecuperarUsuarioRepository extends JpaRepository<RecuperarUsuario, String> {

    Optional<RecuperarUsuario> findByCorreoIgnoreCase(String correo);

    @Transactional
    void deleteByCorreoIgnoreCase(String correo);
}
