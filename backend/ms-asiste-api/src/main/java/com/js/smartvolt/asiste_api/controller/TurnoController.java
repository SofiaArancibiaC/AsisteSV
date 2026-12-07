package com.js.smartvolt.asiste_api.controller;

import com.js.smartvolt.asiste_api.dto.request.TurnoRequest;
import com.js.smartvolt.asiste_api.dto.response.TurnoResponse;
import com.js.smartvolt.asiste_api.service.TurnoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Turnos", description = "Gestion de turnos de los usuarios")
@RestController
@RequestMapping("/api/turnos")
public class TurnoController {

    private final TurnoService service;

    public TurnoController(TurnoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<TurnoResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TurnoResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<TurnoResponse>> findByUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(service.findByUsuario(usuarioId));
    }

    @GetMapping("/usuario/{usuarioId}/dia/{dia}")
    public ResponseEntity<TurnoResponse> findByUsuarioAndDia(
            @PathVariable Long usuarioId,
            @PathVariable LocalDate dia) {
        return ResponseEntity.ok(service.findByUsuarioAndDia(usuarioId, dia));
    }

    @GetMapping("/existe")
    public ResponseEntity<Boolean> existsByUsuarioAndDia(
            @RequestParam Long usuarioId,
            @RequestParam LocalDate dia) {
        return ResponseEntity.ok(service.existsByUsuarioAndDia(usuarioId, dia));
    }

    @PostMapping
    public ResponseEntity<TurnoResponse> create(@RequestBody TurnoRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TurnoResponse> update(@PathVariable Long id, @RequestBody TurnoRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/usuario/{usuarioId}")
    public ResponseEntity<Void> deleteByUsuario(@PathVariable Long usuarioId) {
        service.deleteByUsuario(usuarioId);
        return ResponseEntity.noContent().build();
    }
}
