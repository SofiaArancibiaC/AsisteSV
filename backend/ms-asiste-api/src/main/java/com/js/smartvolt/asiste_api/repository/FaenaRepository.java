package com.js.smartvolt.asiste_api.repository;

import com.js.smartvolt.asiste_api.model.Faena;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de las faenas.
 */
@Repository
public interface FaenaRepository extends JpaRepository<Faena, Long> {

    Optional<Faena> findByNombre(String nombre);

    boolean existsByNombre(String nombre);

    List<Faena> findAllByOrderByNombreAsc();
}
