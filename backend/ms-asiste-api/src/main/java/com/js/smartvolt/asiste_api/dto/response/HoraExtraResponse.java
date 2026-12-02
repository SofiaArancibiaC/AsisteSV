package com.js.smartvolt.asiste_api.dto.response;

import com.js.smartvolt.asiste_api.model.EstadoHorasExtras;
import java.time.LocalDate;

public record HoraExtraResponse(
    Long id,
    Long usuarioId,
    LocalDate fecha,
    Double horas,
    String motivo,
    EstadoHorasExtras estado,
    String nota
) {
}
