package com.js.smartvolt.asiste_api.controller;

import com.js.smartvolt.asiste_api.dto.request.HoraExtraRequest;
import com.js.smartvolt.asiste_api.dto.response.HoraExtraResponse;
import com.js.smartvolt.asiste_api.model.EstadoHorasExtras;
import com.js.smartvolt.asiste_api.service.HoraExtraService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Horas Extra", description = "Gestion de solicitudes y aprobacion de horas extra")
@RestController
@RequestMapping("/api/hora-extra")
public class HoraExtraController {

    private final HoraExtraService service;

    public HoraExtraController(HoraExtraService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<HoraExtraResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HoraExtraResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<HoraExtraResponse>> findByUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(service.findByUsuario(usuarioId));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<HoraExtraResponse>> findByEstado(@PathVariable EstadoHorasExtras estado) {
        return ResponseEntity.ok(service.findByEstado(estado));
    }

    @GetMapping("/usuario/{usuarioId}/fecha/{fecha}")
    public ResponseEntity<HoraExtraResponse> findFirstByUsuarioAndFecha(
            @PathVariable Long usuarioId,
            @PathVariable LocalDate fecha) {
        return ResponseEntity.ok(service.findFirstByUsuarioAndFecha(usuarioId, fecha));
    }

    @PostMapping
    public ResponseEntity<HoraExtraResponse> create(@RequestBody HoraExtraRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<HoraExtraResponse> update(@PathVariable Long id, @RequestBody HoraExtraRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PutMapping("/{id}/estado/{estado}")
    public ResponseEntity<HoraExtraResponse> updateEstado(
            @PathVariable Long id,
            @PathVariable EstadoHorasExtras estado) {
        return ResponseEntity.ok(service.updateEstado(id, estado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
