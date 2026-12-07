package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.AsistenciaRequest;
import com.js.smartvolt.asiste_api.dto.response.AsistenciaResponse;
import com.js.smartvolt.asiste_api.model.Asistencia;
import com.js.smartvolt.asiste_api.model.EstadoAsistencia;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-07T03:14:00-0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 25.0.3 (JetBrains s.r.o.)"
)
@Component
public class AsistenciaMapperImpl implements AsistenciaMapper {

    @Override
    public Asistencia requestToEntity(AsistenciaRequest request) {
        if ( request == null ) {
            return null;
        }

        Asistencia asistencia = new Asistencia();

        asistencia.setFecha( request.fecha() );
        asistencia.setEstado( request.estado() );
        asistencia.setInicioTurno( request.inicioTurno() );
        asistencia.setFinTurno( request.finTurno() );
        asistencia.setRegistroSalida( request.registroSalida() );
        asistencia.setLatitud( request.latitud() );
        asistencia.setLongitud( request.longitud() );
        asistencia.setRegistro( request.registro() );

        return asistencia;
    }

    @Override
    public AsistenciaResponse entityToResponse(Asistencia entity) {
        if ( entity == null ) {
            return null;
        }

        Long id = null;
        LocalDate fecha = null;
        EstadoAsistencia estado = null;
        LocalTime inicioTurno = null;
        LocalTime finTurno = null;
        LocalTime registroSalida = null;
        Double latitud = null;
        Double longitud = null;
        LocalTime registro = null;

        id = entity.getId();
        fecha = entity.getFecha();
        estado = entity.getEstado();
        inicioTurno = entity.getInicioTurno();
        finTurno = entity.getFinTurno();
        registroSalida = entity.getRegistroSalida();
        latitud = entity.getLatitud();
        longitud = entity.getLongitud();
        registro = entity.getRegistro();

        Long usuarioId = null;

        AsistenciaResponse asistenciaResponse = new AsistenciaResponse( id, fecha, estado, inicioTurno, finTurno, registroSalida, latitud, longitud, registro, usuarioId );

        return asistenciaResponse;
    }
}
