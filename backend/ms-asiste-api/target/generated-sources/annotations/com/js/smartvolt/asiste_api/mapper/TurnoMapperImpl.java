package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.TurnoRequest;
import com.js.smartvolt.asiste_api.dto.response.TurnoResponse;
import com.js.smartvolt.asiste_api.model.Turno;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-02T18:52:03-0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class TurnoMapperImpl implements TurnoMapper {

    @Override
    public Turno requestToEntity(TurnoRequest request) {
        if ( request == null ) {
            return null;
        }

        Turno turno = new Turno();

        turno.setDia( request.dia() );
        turno.setActivo( request.activo() );
        turno.setHorario( request.horario() );
        turno.setHorarioFin( request.horarioFin() );

        return turno;
    }

    @Override
    public TurnoResponse entityToResponse(Turno entity) {
        if ( entity == null ) {
            return null;
        }

        Long id = null;
        LocalDate dia = null;
        Boolean activo = null;
        LocalTime horario = null;
        LocalTime horarioFin = null;

        id = entity.getId();
        dia = entity.getDia();
        activo = entity.getActivo();
        horario = entity.getHorario();
        horarioFin = entity.getHorarioFin();

        Long usuarioId = null;

        TurnoResponse turnoResponse = new TurnoResponse( id, usuarioId, dia, activo, horario, horarioFin );

        return turnoResponse;
    }
}
