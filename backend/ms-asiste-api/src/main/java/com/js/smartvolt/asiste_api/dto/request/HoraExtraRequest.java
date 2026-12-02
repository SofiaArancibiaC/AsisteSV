package com.js.smartvolt.asiste_api.dto.request;

import com.js.smartvolt.asiste_api.model.EstadoHorasExtras;
import java.time.LocalDate;

public record HoraExtraRequest(
    Long usuarioId,
    LocalDate fecha,
    Double horas,
    String motivo,
    EstadoHorasExtras estado,
    String nota
) {
}
