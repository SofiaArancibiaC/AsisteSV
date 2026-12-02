package com.js.smartvolt.asiste_api.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

public record TurnoResponse(
    Long id,
    Long usuarioId,
    LocalDate dia,
    Boolean activo,
    LocalTime horario,
    LocalTime horarioFin
) {
}
