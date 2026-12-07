package com.js.smartvolt.asiste_api.controller;

import com.js.smartvolt.asiste_api.dto.request.FaenaRequest;
import com.js.smartvolt.asiste_api.dto.response.FaenaResponse;
import com.js.smartvolt.asiste_api.service.FaenaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Faenas", description = "Gestion de faenas (lugares de trabajo) y su radio de operacion")
@RestController
@RequestMapping("/api/faenas")
public class FaenaController {

    private final FaenaService service;

    public FaenaController(FaenaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<FaenaResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FaenaResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<FaenaResponse> findByNombre(@PathVariable String nombre) {
        return ResponseEntity.ok(service.findByNombre(nombre));
    }

    @GetMapping("/existe")
    public ResponseEntity<Boolean> existsByNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(service.existsByNombre(nombre));
    }

    @PostMapping
    public ResponseEntity<FaenaResponse> create(@RequestBody FaenaRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FaenaResponse> update(@PathVariable Long id, @RequestBody FaenaRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
