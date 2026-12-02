package com.js.smartvolt.asiste_api.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

public record FaenaResponse(
    Long id,
    String nombre,
    String frente,
    Integer presentes,
    Integer total,
    Double latitud,
    Double longitud,
    Double radioMetros,
    String balizaUuid,
    Integer balizaMajor,
    Integer balizaMinor,
    Integer balizaRssiMin
) {
}
