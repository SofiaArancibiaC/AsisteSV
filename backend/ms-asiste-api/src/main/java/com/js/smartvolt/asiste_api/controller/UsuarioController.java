package com.js.smartvolt.asiste_api.controller;

import com.js.smartvolt.asiste_api.dto.request.UsuarioRequest;
import com.js.smartvolt.asiste_api.dto.response.UsuarioResponse;
import com.js.smartvolt.asiste_api.model.Rol;
import com.js.smartvolt.asiste_api.service.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Usuarios", description = "Operaciones de gestion de usuarios del sistema (operarios, capatazes y administradores)")
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/correo/{correo}")
    public ResponseEntity<UsuarioResponse> findByCorreo(@PathVariable String correo) {
        return ResponseEntity.ok(service.findByCorreo(correo));
    }

    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<UsuarioResponse> findByCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(service.findByCodigo(codigo));
    }

    @GetMapping("/rol/{rol}")
    public ResponseEntity<List<UsuarioResponse>> findByRol(@PathVariable Rol rol) {
        return ResponseEntity.ok(service.findByRol(rol));
    }

    @GetMapping("/faena/{faenaId}")
    public ResponseEntity<List<UsuarioResponse>> findByFaena(@PathVariable Long faenaId) {
        return ResponseEntity.ok(service.findByFaena(faenaId));
    }

    @GetMapping("/existe/correo")
    public ResponseEntity<Boolean> existsByCorreo(@RequestParam String correo) {
        return ResponseEntity.ok(service.existsByCorreo(correo));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> create(@RequestBody UsuarioRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> update(@PathVariable Long id, @RequestBody UsuarioRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
