package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.HoraExtraRequest;
import com.js.smartvolt.asiste_api.dto.response.HoraExtraResponse;
import com.js.smartvolt.asiste_api.model.EstadoHorasExtras;
import com.js.smartvolt.asiste_api.model.HoraExtra;
import java.time.LocalDate;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-02T18:52:03-0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class HoraExtraMapperImpl implements HoraExtraMapper {

    @Override
    public HoraExtra requestToEntity(HoraExtraRequest request) {
        if ( request == null ) {
            return null;
        }

        HoraExtra horaExtra = new HoraExtra();

        horaExtra.setFecha( request.fecha() );
        horaExtra.setHoras( request.horas() );
        horaExtra.setMotivo( request.motivo() );
        horaExtra.setEstado( request.estado() );
        horaExtra.setNota( request.nota() );

        return horaExtra;
    }

    @Override
    public HoraExtraResponse entityToResponse(HoraExtra entity) {
        if ( entity == null ) {
            return null;
        }

        Long id = null;
        LocalDate fecha = null;
        Double horas = null;
        String motivo = null;
        EstadoHorasExtras estado = null;
        String nota = null;

        id = entity.getId();
        fecha = entity.getFecha();
        horas = entity.getHoras();
        motivo = entity.getMotivo();
        estado = entity.getEstado();
        nota = entity.getNota();

        Long usuarioId = null;

        HoraExtraResponse horaExtraResponse = new HoraExtraResponse( id, usuarioId, fecha, horas, motivo, estado, nota );

        return horaExtraResponse;
    }
}
