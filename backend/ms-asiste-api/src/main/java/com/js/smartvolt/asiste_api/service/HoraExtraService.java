package com.js.smartvolt.asiste_api.service;

import com.js.smartvolt.asiste_api.exception.ResourceNotFoundException;
import com.js.smartvolt.asiste_api.dto.request.HoraExtraRequest;
import com.js.smartvolt.asiste_api.dto.response.HoraExtraResponse;
import com.js.smartvolt.asiste_api.mapper.HoraExtraMapper;
import com.js.smartvolt.asiste_api.model.HoraExtra;
import com.js.smartvolt.asiste_api.model.Usuario;
import com.js.smartvolt.asiste_api.repository.HoraExtraRepository;
import com.js.smartvolt.asiste_api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class HoraExtraService {

    private final HoraExtraRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final HoraExtraMapper mapper;

    public HoraExtraService(HoraExtraRepository repository, UsuarioRepository usuarioRepository, HoraExtraMapper mapper) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.mapper = mapper;
    }

    public List<HoraExtraResponse> findAll() {
        return repository.findAllByOrderByFechaDescIdDesc().stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public HoraExtraResponse findById(Long id) {
        HoraExtra entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hora extra no encontrada con id: " + id));
        return mapper.entityToResponse(entity);
    }

    public List<HoraExtraResponse> findByUsuario(Long usuarioId) {
        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));
        return repository.findByUsuario_IdOrderByFechaDesc(usuarioId).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public List<HoraExtraResponse> findByEstado(com.js.smartvolt.asiste_api.model.EstadoHorasExtras estado) {
        return repository.findByEstadoOrderByFechaDesc(estado).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    public HoraExtraResponse findFirstByUsuarioAndFecha(Long usuarioId, LocalDate fecha) {
        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));
        return repository.findFirstByUsuario_IdAndFechaOrderByIdDesc(usuarioId, fecha)
                .map(mapper::entityToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Hora extra no encontrada para el usuario: " + usuarioId + " en fecha: " + fecha));
    }

    @Transactional
    public HoraExtraResponse create(HoraExtraRequest request) {
        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + request.usuarioId()));

        HoraExtra entity = mapper.requestToEntity(request);
        entity.setUsuario(usuario);
        entity = repository.save(entity);
        return mapper.entityToResponse(entity);
    }

    @Transactional
    public HoraExtraResponse update(Long id, HoraExtraRequest request) {
        HoraExtra entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hora extra no encontrada con id: " + id));

        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + request.usuarioId()));

        HoraExtra updated = mapper.requestToEntity(request);
        updated.setId(id);
        updated.setUsuario(usuario);
        updated = repository.save(updated);
        return mapper.entityToResponse(updated);
    }

    @Transactional
    public HoraExtraResponse updateEstado(Long id, com.js.smartvolt.asiste_api.model.EstadoHorasExtras estado) {
        HoraExtra entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hora extra no encontrada con id: " + id));
        entity.setEstado(estado);
        entity = repository.save(entity);
        return mapper.entityToResponse(entity);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Hora extra no encontrada con id: " + id);
        }
        repository.deleteById(id);
    }
}
