package com.js.smartvolt.asiste_api.repository;

import com.js.smartvolt.asiste_api.model.EstadoHorasExtras;
import com.js.smartvolt.asiste_api.model.HoraExtra;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de las solicitudes de horas extra.
 */
@Repository
public interface HoraExtraRepository extends JpaRepository<HoraExtra, Long> {

    List<HoraExtra> findByUsuario_IdOrderByFechaDesc(Long usuarioId);

    Optional<HoraExtra> findFirstByUsuario_IdAndFechaOrderByIdDesc(Long usuarioId, LocalDate fecha);

    List<HoraExtra> findByEstadoOrderByFechaDesc(EstadoHorasExtras estado);

    List<HoraExtra> findAllByOrderByFechaDescIdDesc();
}
