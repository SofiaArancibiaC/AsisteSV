package com.js.smartvolt.asiste_api.service;

import com.js.smartvolt.asiste_api.exception.ResourceNotFoundException;
import com.js.smartvolt.asiste_api.dto.request.AlertaRequest;
import com.js.smartvolt.asiste_api.dto.response.AlertaResponse;
import com.js.smartvolt.asiste_api.mapper.AlertaMapper;
import com.js.smartvolt.asiste_api.model.Alerta;
import com.js.smartvolt.asiste_api.model.Asistencia;
import com.js.smartvolt.asiste_api.model.Faena;
import com.js.smartvolt.asiste_api.repository.AlertaRepository;
import com.js.smartvolt.asiste_api.repository.AsistenciaRepository;
import com.js.smartvolt.asiste_api.repository.FaenaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AlertaService {

    private final AlertaRepository repository;
    private final FaenaRepository faenaRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final AlertaMapper mapper;

    public AlertaService(AlertaRepository repository, FaenaRepository faenaRepository,
                         AsistenciaRepository asistenciaRepository, AlertaMapper mapper) {
        this.repository = repository;
        this.faenaRepository = faenaRepository;
        this.asistenciaRepository = asistenciaRepository;
        this.mapper = mapper;
    }

    public List<AlertaResponse> findAll() {
        return repository.findAllByOrderByIdDesc().stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public AlertaResponse findById(Long id) {
        Alerta entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta no encontrada con id: " + id));
        return mapper.entityToResponse(entity);
    }

    public List<AlertaResponse> findByEstado(String estado) {
        return repository.findByEstadoOrderByIdDesc(estado).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public List<AlertaResponse> findByFaena(Long faenaId) {
        faenaRepository.findById(faenaId)
                .orElseThrow(() -> new ResourceNotFoundException("Faena no encontrada con id: " + faenaId));
        return repository.findByFaena_IdOrderByIdDesc(faenaId).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public List<AlertaResponse> findByAsistencia(Long asistenciaId) {
        asistenciaRepository.findById(asistenciaId)
                .orElseThrow(() -> new ResourceNotFoundException("Asistencia no encontrada con id: " + asistenciaId));
        return repository.findByAsistencia_Id(asistenciaId).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public long countByFaena(Long faenaId) {
        return repository.countByFaena_Id(faenaId);
    }

    public boolean existsByAsistencia(Long asistenciaId) {
        return repository.existsByAsistencia_Id(asistenciaId);
    }

    @Transactional
    public AlertaResponse create(AlertaRequest request) {
        Faena faena = faenaRepository.findById(request.faenaId())
                .orElseThrow(() -> new ResourceNotFoundException("Faena no encontrada con id: " + request.faenaId()));

        Asistencia asistencia = null;
        if (request.asistenciaId() != null) {
            asistencia = asistenciaRepository.findById(request.asistenciaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Asistencia no encontrada con id: " + request.asistenciaId()));
        }

        Alerta entity = mapper.requestToEntity(request);
        entity.setFaena(faena);
        entity.setAsistencia(asistencia);
        entity = repository.save(entity);
        return mapper.entityToResponse(entity);
    }

    @Transactional
    public AlertaResponse update(Long id, AlertaRequest request) {
        Alerta entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta no encontrada con id: " + id));

        Faena faena = faenaRepository.findById(request.faenaId())
                .orElseThrow(() -> new ResourceNotFoundException("Faena no encontrada con id: " + request.faenaId()));

        Asistencia asistencia = null;
        if (request.asistenciaId() != null) {
            asistencia = asistenciaRepository.findById(request.asistenciaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Asistencia no encontrada con id: " + request.asistenciaId()));
        }

        Alerta updated = mapper.requestToEntity(request);
        updated.setId(id);
        updated.setFaena(faena);
        updated.setAsistencia(asistencia);
        updated = repository.save(updated);
        return mapper.entityToResponse(updated);
    }

    @Transactional
    public AlertaResponse updateEstado(Long id, String estado) {
        Alerta entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta no encontrada con id: " + id));
        entity.setEstado(estado);
        entity = repository.save(entity);
        return mapper.entityToResponse(entity);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Alerta no encontrada con id: " + id);
        }
        repository.deleteById(id);
    }
}
