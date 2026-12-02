package com.js.smartvolt.asiste_api.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

public record TurnoRequest(
    Long usuarioId,
    LocalDate dia,
    Boolean activo,
    LocalTime horario,
    LocalTime horarioFin
) {
}
