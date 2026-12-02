package com.js.smartvolt.asiste_api.service;

import com.js.smartvolt.asiste_api.exception.ResourceNotFoundException;
import com.js.smartvolt.asiste_api.dto.request.RecuperarUsuarioRequest;
import com.js.smartvolt.asiste_api.dto.response.RecuperarUsuarioResponse;
import com.js.smartvolt.asiste_api.mapper.RecuperarUsuarioMapper;
import com.js.smartvolt.asiste_api.model.RecuperarUsuario;
import com.js.smartvolt.asiste_api.repository.RecuperarUsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class RecuperarUsuarioService {

    private final RecuperarUsuarioRepository repository;
    private final RecuperarUsuarioMapper mapper;

    public RecuperarUsuarioService(RecuperarUsuarioRepository repository, RecuperarUsuarioMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Optional<RecuperarUsuarioResponse> findByCorreo(String correo) {
        return repository.findByCorreoIgnoreCase(correo)
                .map(mapper::entityToResponse);
    }

    @Transactional
    public RecuperarUsuarioResponse create(RecuperarUsuarioRequest request) {
        if (repository.existsById(request.correo())) {
            throw new IllegalArgumentException("Ya existe un registro de recuperación para el correo: " + request.correo());
        }
        RecuperarUsuario entity = mapper.requestToEntity(request);
        entity = repository.save(entity);
        return mapper.entityToResponse(entity);
    }

    @Transactional
    public RecuperarUsuarioResponse update(String correo, RecuperarUsuarioRequest request) {
        if (!repository.existsById(correo)) {
            throw new ResourceNotFoundException("Registro de recuperación no encontrado para el correo: " + correo);
        }
        RecuperarUsuario entity = mapper.requestToEntity(request);
        entity = repository.save(entity);
        return mapper.entityToResponse(entity);
    }

    @Transactional
    public void delete(String correo) {
        if (!repository.existsById(correo)) {
            throw new ResourceNotFoundException("Registro de recuperación no encontrado para el correo: " + correo);
        }
        repository.deleteByCorreoIgnoreCase(correo);
    }
}
