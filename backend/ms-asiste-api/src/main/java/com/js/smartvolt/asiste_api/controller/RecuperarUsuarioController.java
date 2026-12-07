package com.js.smartvolt.asiste_api.controller;

import com.js.smartvolt.asiste_api.dto.request.RecuperarUsuarioRequest;
import com.js.smartvolt.asiste_api.dto.response.RecuperarUsuarioResponse;
import com.js.smartvolt.asiste_api.service.RecuperarUsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Tag(name = "Recuperar Usuario", description = "Recuperacion de cuenta y restablecimiento de clave")
@RestController
@RequestMapping("/api/recuperar-usuario")
public class RecuperarUsuarioController {

    private final RecuperarUsuarioService service;

    public RecuperarUsuarioController(RecuperarUsuarioService service) {
        this.service = service;
    }

    @GetMapping("/{correo}")
    public ResponseEntity<RecuperarUsuarioResponse> findByCorreo(@PathVariable String correo) {
        Optional<RecuperarUsuarioResponse> result = service.findByCorreo(correo);
        return result.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<RecuperarUsuarioResponse> create(@RequestBody RecuperarUsuarioRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PutMapping("/{correo}")
    public ResponseEntity<RecuperarUsuarioResponse> update(
            @PathVariable String correo,
            @RequestBody RecuperarUsuarioRequest request) {
        return ResponseEntity.ok(service.update(correo, request));
    }

    @DeleteMapping("/{correo}")
    public ResponseEntity<Void> delete(@PathVariable String correo) {
        service.delete(correo);
        return ResponseEntity.noContent().build();
    }
}
