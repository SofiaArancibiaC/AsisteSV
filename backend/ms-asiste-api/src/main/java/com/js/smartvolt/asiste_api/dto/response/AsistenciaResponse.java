package com.js.smartvolt.asiste_api.dto.response;

import com.js.smartvolt.asiste_api.model.EstadoAsistencia;
import java.time.LocalDate;
import java.time.LocalTime;

public record AsistenciaResponse(
    Long id,
    LocalDate fecha,
    EstadoAsistencia estado,
    LocalTime inicioTurno,
    LocalTime finTurno,
    LocalTime registroSalida,
    Double latitud,
    Double longitud,
    LocalTime registro,
    Long usuarioId
) {
}
