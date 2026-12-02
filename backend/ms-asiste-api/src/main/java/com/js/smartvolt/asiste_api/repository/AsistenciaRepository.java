package com.js.smartvolt.asiste_api.repository;

import com.js.smartvolt.asiste_api.model.Asistencia;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de las asistencias.
 */
@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {

    List<Asistencia> findByFechaBetweenOrderByFechaAscIdAsc(LocalDate inicio, LocalDate fin);

    List<Asistencia> findByUsuario_IdAndFechaBetweenOrderByFechaAscIdAsc(
            Long usuarioId,
            LocalDate inicio,
            LocalDate fin
    );

    List<Asistencia> findByFechaOrderByIdAsc(LocalDate fecha);

    List<Asistencia> findByUsuario_IdAndFechaOrderByIdAsc(Long usuarioId, LocalDate fecha);

    List<Asistencia> findByUsuario_IdOrderByFechaDescIdDesc(Long usuarioId);

    List<Asistencia> findAllByOrderByFechaDescIdDesc();

    long countByUsuario_IdAndFecha(Long usuarioId, LocalDate fecha);
}
