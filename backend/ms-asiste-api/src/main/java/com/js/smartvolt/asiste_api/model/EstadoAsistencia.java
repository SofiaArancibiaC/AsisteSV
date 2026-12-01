package com.js.smartvolt.asiste_api.model;

/**
 * Estado de una asistencia.
 * Coincide con el CHECK de la columna asistencia.estado.
 */
public enum EstadoAsistencia {
    CUMPLIDA,
    ATRASADA,
    FALTA,
    EN_REVISION,
    RECHAZADA
}
