package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.FaenaRequest;
import com.js.smartvolt.asiste_api.dto.response.FaenaResponse;
import com.js.smartvolt.asiste_api.model.Faena;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-02T16:50:39-0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class FaenaMapperImpl implements FaenaMapper {

    @Override
    public Faena requestToEntity(FaenaRequest request) {
        if ( request == null ) {
            return null;
        }

        Faena faena = new Faena();

        faena.setNombre( request.nombre() );
        faena.setFrente( request.frente() );
        faena.setLatitud( request.latitud() );
        faena.setLongitud( request.longitud() );
        faena.setRadioMetros( request.radioMetros() );
        faena.setBalizaUuid( request.balizaUuid() );
        faena.setBalizaMajor( request.balizaMajor() );
        faena.setBalizaMinor( request.balizaMinor() );
        faena.setBalizaRssiMin( request.balizaRssiMin() );

        return faena;
    }

    @Override
    public FaenaResponse entityToResponse(Faena entity) {
        if ( entity == null ) {
            return null;
        }

        Long id = null;
        String nombre = null;
        String frente = null;
        Integer presentes = null;
        Integer total = null;
        Double latitud = null;
        Double longitud = null;
        Double radioMetros = null;
        String balizaUuid = null;
        Integer balizaMajor = null;
        Integer balizaMinor = null;
        Integer balizaRssiMin = null;

        id = entity.getId();
        nombre = entity.getNombre();
        frente = entity.getFrente();
        presentes = entity.getPresentes();
        total = entity.getTotal();
        latitud = entity.getLatitud();
        longitud = entity.getLongitud();
        radioMetros = entity.getRadioMetros();
        balizaUuid = entity.getBalizaUuid();
        balizaMajor = entity.getBalizaMajor();
        balizaMinor = entity.getBalizaMinor();
        balizaRssiMin = entity.getBalizaRssiMin();

        FaenaResponse faenaResponse = new FaenaResponse( id, nombre, frente, presentes, total, latitud, longitud, radioMetros, balizaUuid, balizaMajor, balizaMinor, balizaRssiMin );

        return faenaResponse;
    }
}
