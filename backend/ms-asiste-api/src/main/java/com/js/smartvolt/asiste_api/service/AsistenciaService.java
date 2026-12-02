package com.js.smartvolt.asiste_api.service;

import com.js.smartvolt.asiste_api.exception.ResourceNotFoundException;
import com.js.smartvolt.asiste_api.dto.request.AsistenciaRequest;
import com.js.smartvolt.asiste_api.dto.response.AsistenciaResponse;
import com.js.smartvolt.asiste_api.mapper.AsistenciaMapper;
import com.js.smartvolt.asiste_api.model.Asistencia;
import com.js.smartvolt.asiste_api.model.Usuario;
import com.js.smartvolt.asiste_api.repository.AsistenciaRepository;
import com.js.smartvolt.asiste_api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AsistenciaService {

    private final AsistenciaRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final AsistenciaMapper mapper;

    public AsistenciaService(AsistenciaRepository repository, UsuarioRepository usuarioRepository, AsistenciaMapper mapper) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.mapper = mapper;
    }

    public List<AsistenciaResponse> findAll() {
        return repository.findAllByOrderByFechaDescIdDesc().stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public AsistenciaResponse findById(Long id) {
        Asistencia entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Asistencia no encontrada con id: " + id));
        return mapper.entityToResponse(entity);
    }

    public List<AsistenciaResponse> findByFecha(LocalDate fecha) {
        return repository.findByFechaOrderByIdAsc(fecha).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public List<AsistenciaResponse> findByFechaBetween(LocalDate inicio, LocalDate fin) {
        return repository.findByFechaBetweenOrderByFechaAscIdAsc(inicio, fin).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public List<AsistenciaResponse> findByUsuarioAndFechaBetween(Long usuarioId, LocalDate inicio, LocalDate fin) {
        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));
        return repository.findByUsuario_IdAndFechaBetweenOrderByFechaAscIdAsc(usuarioId, inicio, fin).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public List<AsistenciaResponse> findByUsuarioAndFecha(Long usuarioId, LocalDate fecha) {
        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));
        return repository.findByUsuario_IdAndFechaOrderByIdAsc(usuarioId, fecha).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public List<AsistenciaResponse> findByUsuario(Long usuarioId) {
        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));
        return repository.findByUsuario_IdOrderByFechaDescIdDesc(usuarioId).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public long countByUsuarioAndFecha(Long usuarioId, LocalDate fecha) {
        return repository.countByUsuario_IdAndFecha(usuarioId, fecha);
    }

    @Transactional
    public AsistenciaResponse create(AsistenciaRequest request) {
        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + request.usuarioId()));

        Asistencia entity = mapper.requestToEntity(request);
        entity.setUsuario(usuario);
        entity = repository.save(entity);
        return mapper.entityToResponse(entity);
    }

    @Transactional
    public AsistenciaResponse update(Long id, AsistenciaRequest request) {
        Asistencia entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Asistencia no encontrada con id: " + id));

        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + request.usuarioId()));

        Asistencia updated = mapper.requestToEntity(request);
        updated.setId(id);
        updated.setUsuario(usuario);
        updated = repository.save(updated);
        return mapper.entityToResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Asistencia no encontrada con id: " + id);
        }
        repository.deleteById(id);
    }
}
