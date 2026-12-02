package com.js.smartvolt.asiste_api.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

public record FaenaRequest(
    String nombre,
    String frente,
    Double latitud,
    Double longitud,
    Double radioMetros,
    String balizaUuid,
    Integer balizaMajor,
    Integer balizaMinor,
    Integer balizaRssiMin
) {
}
