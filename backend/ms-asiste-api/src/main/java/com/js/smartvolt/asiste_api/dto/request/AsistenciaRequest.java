package com.js.smartvolt.asiste_api.dto.request;

import com.js.smartvolt.asiste_api.model.EstadoAsistencia;
import java.time.LocalDate;
import java.time.LocalTime;

public record AsistenciaRequest(
    LocalDate fecha,
    EstadoAsistencia estado,
    LocalTime inicioTurno,
    LocalTime finTurno,
    LocalTime registro,
    LocalTime registroSalida,
    Double latitud,
    Double longitud,
    Long usuarioId
) {
}
