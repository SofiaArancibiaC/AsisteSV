package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.AlertaRequest;
import com.js.smartvolt.asiste_api.dto.response.AlertaResponse;
import com.js.smartvolt.asiste_api.model.Alerta;
import com.js.smartvolt.asiste_api.model.TipoMarca;
import java.time.LocalTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-02T18:52:03-0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class AlertaMapperImpl implements AlertaMapper {

    @Override
    public Alerta requestToEntity(AlertaRequest request) {
        if ( request == null ) {
            return null;
        }

        Alerta alerta = new Alerta();

        alerta.setCodigoOperario( request.codigoOperario() );
        alerta.setTipoMarca( request.tipoMarca() );
        alerta.setHora( request.hora() );
        alerta.setMotivo( request.motivo() );
        alerta.setEstado( request.estado() );

        return alerta;
    }

    @Override
    public AlertaResponse entityToResponse(Alerta entity) {
        if ( entity == null ) {
            return null;
        }

        Long id = null;
        String codigoOperario = null;
        TipoMarca tipoMarca = null;
        LocalTime hora = null;
        String motivo = null;
        String estado = null;

        id = entity.getId();
        codigoOperario = entity.getCodigoOperario();
        tipoMarca = entity.getTipoMarca();
        hora = entity.getHora();
        motivo = entity.getMotivo();
        estado = entity.getEstado();

        Long faenaId = null;
        Long asistenciaId = null;

        AlertaResponse alertaResponse = new AlertaResponse( id, codigoOperario, tipoMarca, hora, faenaId, motivo, estado, asistenciaId );

        return alertaResponse;
    }
}
