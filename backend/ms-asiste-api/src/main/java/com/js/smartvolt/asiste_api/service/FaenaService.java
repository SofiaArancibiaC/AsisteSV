package com.js.smartvolt.asiste_api.service;

import com.js.smartvolt.asiste_api.exception.ResourceNotFoundException;
import com.js.smartvolt.asiste_api.dto.request.FaenaRequest;
import com.js.smartvolt.asiste_api.dto.response.FaenaResponse;
import com.js.smartvolt.asiste_api.mapper.FaenaMapper;
import com.js.smartvolt.asiste_api.model.Faena;
import com.js.smartvolt.asiste_api.repository.FaenaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class FaenaService {

    private final FaenaRepository repository;
    private final FaenaMapper mapper;

    public FaenaService(FaenaRepository repository, FaenaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<FaenaResponse> findAll() {
        return repository.findAllByOrderByNombreAsc().stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public FaenaResponse findById(Long id) {
        Faena entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faena no encontrada con id: " + id));
        return mapper.entityToResponse(entity);
    }

    public FaenaResponse findByNombre(String nombre) {
        Faena entity = repository.findByNombre(nombre)
                .orElseThrow(() -> new ResourceNotFoundException("Faena no encontrada con nombre: " + nombre));
        return mapper.entityToResponse(entity);
    }

    public boolean existsByNombre(String nombre) {
        return repository.existsByNombre(nombre);
    }

    @Transactional
    public FaenaResponse create(FaenaRequest request) {
        if (repository.existsByNombre(request.nombre())) {
            throw new IllegalArgumentException("Ya existe una faena con el nombre: " + request.nombre());
        }
        Faena entity = mapper.requestToEntity(request);
        entity = repository.save(entity);
        return mapper.entityToResponse(entity);
    }

    @Transactional
    public FaenaResponse update(Long id, FaenaRequest request) {
        Faena entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faena no encontrada con id: " + id));

        if (!entity.getNombre().equals(request.nombre()) && repository.existsByNombre(request.nombre())) {
            throw new IllegalArgumentException("Ya existe una faena con el nombre: " + request.nombre());
        }

        Faena updated = mapper.requestToEntity(request);
        updated.setId(id);
        updated = repository.save(updated);
        return mapper.entityToResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Faena no encontrada con id: " + id);
        }
        repository.deleteById(id);
    }
}
