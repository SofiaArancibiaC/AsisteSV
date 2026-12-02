package com.js.smartvolt.asiste_api.service;

import com.js.smartvolt.asiste_api.exception.ResourceNotFoundException;
import com.js.smartvolt.asiste_api.dto.request.TurnoRequest;
import com.js.smartvolt.asiste_api.dto.response.TurnoResponse;
import com.js.smartvolt.asiste_api.mapper.TurnoMapper;
import com.js.smartvolt.asiste_api.model.Turno;
import com.js.smartvolt.asiste_api.model.Usuario;
import com.js.smartvolt.asiste_api.repository.TurnoRepository;
import com.js.smartvolt.asiste_api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TurnoService {

    private final TurnoRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final TurnoMapper mapper;

    public TurnoService(TurnoRepository repository, UsuarioRepository usuarioRepository, TurnoMapper mapper) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.mapper = mapper;
    }

    public List<TurnoResponse> findAll() {
        return repository.findAllByOrderByDiaDesc().stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public TurnoResponse findById(Long id) {
        Turno entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turno no encontrado con id: " + id));
        return mapper.entityToResponse(entity);
    }

    public List<TurnoResponse> findByUsuario(Long usuarioId) {
        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));
        return repository.findByUsuario_IdOrderByDiaDesc(usuarioId).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public TurnoResponse findByUsuarioAndDia(Long usuarioId, LocalDate dia) {
        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));
        Turno entity = repository.findByUsuario_IdAndDia(usuarioId, dia)
                .orElseThrow(() -> new ResourceNotFoundException("Turno no encontrado para el usuario: " + usuarioId + " en el día: " + dia));
        return mapper.entityToResponse(entity);
    }

    public boolean existsByUsuarioAndDia(Long usuarioId, LocalDate dia) {
        return repository.existsByUsuario_IdAndDia(usuarioId, dia);
    }

    @Transactional
    public TurnoResponse create(TurnoRequest request) {
        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + request.usuarioId()));

        if (repository.existsByUsuario_IdAndDia(request.usuarioId(), request.dia())) {
            throw new IllegalArgumentException("Ya existe un turno para el usuario en la fecha: " + request.dia());
        }

        Turno entity = mapper.requestToEntity(request);
        entity.setUsuario(usuario);
        entity = repository.save(entity);
        return mapper.entityToResponse(entity);
    }

    @Transactional
    public TurnoResponse update(Long id, TurnoRequest request) {
        Turno entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turno no encontrado con id: " + id));

        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + request.usuarioId()));

        if (!entity.getUsuario().getId().equals(request.usuarioId()) || !entity.getDia().equals(request.dia())) {
            if (repository.existsByUsuario_IdAndDia(request.usuarioId(), request.dia())) {
                throw new IllegalArgumentException("Ya existe un turno para el usuario en la fecha: " + request.dia());
            }
        }

        Turno updated = mapper.requestToEntity(request);
        updated.setId(id);
        updated.setUsuario(usuario);
        updated = repository.save(updated);
        return mapper.entityToResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Turno no encontrado con id: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public void deleteByUsuario(Long usuarioId) {
        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));
        repository.deleteByUsuario_Id(usuarioId);
    }
}
