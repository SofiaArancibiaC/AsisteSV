package com.js.smartvolt.asiste_api.controller;

import com.js.smartvolt.asiste_api.dto.request.AsistenciaRequest;
import com.js.smartvolt.asiste_api.dto.response.AsistenciaResponse;
import com.js.smartvolt.asiste_api.service.AsistenciaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Asistencias", description = "Marcas de entrada y salida de operarios y sus estados")
@RestController
@RequestMapping("/api/asistencias")
public class AsistenciaController {

    private final AsistenciaService service;

    public AsistenciaController(AsistenciaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AsistenciaResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AsistenciaResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<List<AsistenciaResponse>> findByFecha(@PathVariable LocalDate fecha) {
        return ResponseEntity.ok(service.findByFecha(fecha));
    }

    @GetMapping("/fecha/rango")
    public ResponseEntity<List<AsistenciaResponse>> findByFechaBetween(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fin) {
        return ResponseEntity.ok(service.findByFechaBetween(inicio, fin));
    }

    @GetMapping("/usuario/{usuarioId}/fecha")
    public ResponseEntity<List<AsistenciaResponse>> findByUsuarioAndFecha(
            @PathVariable Long usuarioId,
            @RequestParam LocalDate fecha) {
        return ResponseEntity.ok(service.findByUsuarioAndFecha(usuarioId, fecha));
    }

    @GetMapping("/usuario/{usuarioId}/fecha/rango")
    public ResponseEntity<List<AsistenciaResponse>> findByUsuarioAndFechaBetween(
            @PathVariable Long usuarioId,
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fin) {
        return ResponseEntity.ok(service.findByUsuarioAndFechaBetween(usuarioId, inicio, fin));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<AsistenciaResponse>> findByUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(service.findByUsuario(usuarioId));
    }

    @GetMapping("/usuario/{usuarioId}/count")
    public ResponseEntity<Long> countByUsuarioAndFecha(
            @PathVariable Long usuarioId,
            @RequestParam LocalDate fecha) {
        return ResponseEntity.ok(service.countByUsuarioAndFecha(usuarioId, fecha));
    }

    @PostMapping
    public ResponseEntity<AsistenciaResponse> create(@RequestBody AsistenciaRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AsistenciaResponse> update(@PathVariable Long id, @RequestBody AsistenciaRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
