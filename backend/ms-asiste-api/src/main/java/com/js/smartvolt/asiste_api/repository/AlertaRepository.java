package com.js.smartvolt.asiste_api.repository;

import com.js.smartvolt.asiste_api.model.Alerta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de las alertas.
 */
@Repository
public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    List<Alerta> findAllByOrderByIdDesc();

    List<Alerta> findByEstadoOrderByIdDesc(String estado);

    List<Alerta> findByFaena_IdOrderByIdDesc(Long faenaId);

    List<Alerta> findByAsistencia_Id(Long asistenciaId);

    long countByFaena_Id(Long faenaId);

    boolean existsByAsistencia_Id(Long asistenciaId);
}
