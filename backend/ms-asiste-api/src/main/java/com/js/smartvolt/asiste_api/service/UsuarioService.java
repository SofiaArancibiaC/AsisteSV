package com.js.smartvolt.asiste_api.service;

import com.js.smartvolt.asiste_api.exception.ResourceNotFoundException;
import com.js.smartvolt.asiste_api.dto.request.UsuarioRequest;
import com.js.smartvolt.asiste_api.dto.response.UsuarioResponse;
import com.js.smartvolt.asiste_api.mapper.UsuarioMapper;
import com.js.smartvolt.asiste_api.model.Faena;
import com.js.smartvolt.asiste_api.model.Usuario;
import com.js.smartvolt.asiste_api.repository.FaenaRepository;
import com.js.smartvolt.asiste_api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository repository;
    private final FaenaRepository faenaRepository;
    private final UsuarioMapper mapper;

    public UsuarioService(UsuarioRepository repository, FaenaRepository faenaRepository, UsuarioMapper mapper) {
        this.repository = repository;
        this.faenaRepository = faenaRepository;
        this.mapper = mapper;
    }

    public List<UsuarioResponse> findAll() {
        return repository.findAll().stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public UsuarioResponse findById(Long id) {
        Usuario entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
        return mapper.entityToResponse(entity);
    }

    public UsuarioResponse findByCorreo(String correo) {
        Usuario entity = repository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con correo: " + correo));
        return mapper.entityToResponse(entity);
    }

    public UsuarioResponse findByCodigo(String codigo) {
        Usuario entity = repository.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con código: " + codigo));
        return mapper.entityToResponse(entity);
    }

    public List<UsuarioResponse> findByRol(com.js.smartvolt.asiste_api.model.Rol rol) {
        return repository.findByRol(rol).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public List<UsuarioResponse> findByFaena(Long faenaId) {
        faenaRepository.findById(faenaId)
                .orElseThrow(() -> new ResourceNotFoundException("Faena no encontrada con id: " + faenaId));
        return repository.findByFaena_Id(faenaId).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public boolean existsByCorreo(String correo) {
        return repository.existsByCorreoIgnoreCase(correo);
    }

    @Transactional
    public UsuarioResponse create(UsuarioRequest request) {
        if (repository.existsByCorreoIgnoreCase(request.correo())) {
            throw new IllegalArgumentException("Ya existe un usuario con el correo: " + request.correo());
        }
        if (repository.findByCodigo(request.codigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un usuario con el código: " + request.codigo());
        }
        Faena faena = faenaRepository.findById(request.faenaId())
                .orElseThrow(() -> new ResourceNotFoundException("Faena no encontrada con id: " + request.faenaId()));

        Usuario entity = mapper.requestToEntity(request);
        entity.setFaena(faena);
        entity = repository.save(entity);
        return mapper.entityToResponse(entity);
    }

    @Transactional
    public UsuarioResponse update(Long id, UsuarioRequest request) {
        Usuario entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));

        if (!entity.getCorreo().equalsIgnoreCase(request.correo()) && repository.existsByCorreoIgnoreCase(request.correo())) {
            throw new IllegalArgumentException("Ya existe un usuario con el correo: " + request.correo());
        }
        if (!entity.getCodigo().equals(request.codigo()) && repository.findByCodigo(request.codigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un usuario con el código: " + request.codigo());
        }

        Faena faena = faenaRepository.findById(request.faenaId())
                .orElseThrow(() -> new ResourceNotFoundException("Faena no encontrada con id: " + request.faenaId()));

        Usuario updated = mapper.requestToEntity(request);
        updated.setId(id);
        updated.setFaena(faena);
        updated = repository.save(updated);
        return mapper.entityToResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario no encontrado con id: " + id);
        }
        repository.deleteById(id);
    }
}
