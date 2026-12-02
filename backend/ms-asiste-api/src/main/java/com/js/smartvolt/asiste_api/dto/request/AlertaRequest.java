package com.js.smartvolt.asiste_api.dto.request;

import com.js.smartvolt.asiste_api.model.TipoMarca;
import java.time.LocalTime;

public record AlertaRequest(
    String codigoOperario,
    TipoMarca tipoMarca,
    LocalTime hora,
    Long faenaId,
    String motivo,
    String estado,
    Long asistenciaId
) {
}
