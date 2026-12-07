package com.js.smartvolt.asiste_api.controller;

import com.js.smartvolt.asiste_api.dto.request.AlertaRequest;
import com.js.smartvolt.asiste_api.dto.response.AlertaResponse;
import com.js.smartvolt.asiste_api.service.AlertaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Alertas", description = "Alertas generadas por marcas de asistencia rechazadas (ubicacion simulada o fuera de la faena)")
@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaService service;

    public AlertaController(AlertaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AlertaResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertaResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<AlertaResponse>> findByEstado(@PathVariable String estado) {
        return ResponseEntity.ok(service.findByEstado(estado));
    }

    @GetMapping("/faena/{faenaId}")
    public ResponseEntity<List<AlertaResponse>> findByFaena(@PathVariable Long faenaId) {
        return ResponseEntity.ok(service.findByFaena(faenaId));
    }

    @GetMapping("/asistencia/{asistenciaId}")
    public ResponseEntity<List<AlertaResponse>> findByAsistencia(@PathVariable Long asistenciaId) {
        return ResponseEntity.ok(service.findByAsistencia(asistenciaId));
    }

    @GetMapping("/faena/{faenaId}/count")
    public ResponseEntity<Long> countByFaena(@PathVariable Long faenaId) {
        return ResponseEntity.ok(service.countByFaena(faenaId));
    }

    @GetMapping("/existe/asistencia/{asistenciaId}")
    public ResponseEntity<Boolean> existsByAsistencia(@PathVariable Long asistenciaId) {
        return ResponseEntity.ok(service.existsByAsistencia(asistenciaId));
    }

    @PostMapping
    public ResponseEntity<AlertaResponse> create(@RequestBody AlertaRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AlertaResponse> update(@PathVariable Long id, @RequestBody AlertaRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PutMapping("/{id}/estado/{estado}")
    public ResponseEntity<AlertaResponse> updateEstado(@PathVariable Long id, @PathVariable String estado) {
        return ResponseEntity.ok(service.updateEstado(id, estado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
