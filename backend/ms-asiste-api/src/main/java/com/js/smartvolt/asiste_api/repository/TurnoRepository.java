package com.js.smartvolt.asiste_api.repository;

import com.js.smartvolt.asiste_api.model.Turno;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Acceso a datos de los turnos.
 */
@Repository
public interface TurnoRepository extends JpaRepository<Turno, Long> {

    List<Turno> findByUsuario_IdOrderByDiaDesc(Long usuarioId);

    Optional<Turno> findByUsuario_IdAndDia(Long usuarioId, LocalDate dia);

    boolean existsByUsuario_IdAndDia(Long usuarioId, LocalDate dia);

    List<Turno> findAllByOrderByDiaDesc();

    @Transactional
    void deleteByUsuario_Id(Long usuarioId);
}
