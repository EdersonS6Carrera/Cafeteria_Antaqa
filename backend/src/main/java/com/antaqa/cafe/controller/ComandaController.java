package com.antaqa.cafe.controller;

import com.antaqa.cafe.dto.ComandaResponse;
import com.antaqa.cafe.service.ComandaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/comandas")
public class ComandaController {

    @Autowired
    private ComandaService comandaService;

    @GetMapping("/activas")
    @PreAuthorize("hasAnyRole('COCINA', 'MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<List<ComandaResponse>> getActive() {
        return ResponseEntity.ok(comandaService.findActiveComandas());
    }

    @GetMapping("/mis-completadas")
    @PreAuthorize("hasAnyRole('COCINA', 'ADMINISTRADOR')")
    public ResponseEntity<List<ComandaResponse>> getCompletedByKitchen(Principal principal) {
        return ResponseEntity.ok(comandaService.findCompletedByKitchen(principal.getName()));
    }

    @PutMapping("/{id}/aceptar")
    @PreAuthorize("hasAnyRole('COCINA', 'ADMINISTRADOR')")
    public ResponseEntity<ComandaResponse> accept(@PathVariable Long id, Principal principal) {
        return ResponseEntity.ok(comandaService.acceptComanda(id, principal.getName()));
    }

    @PutMapping("/{id}/preparar")
    @PreAuthorize("hasAnyRole('COCINA', 'ADMINISTRADOR')")
    public ResponseEntity<ComandaResponse> startPreparation(@PathVariable Long id) {
        return ResponseEntity.ok(comandaService.startPreparation(id));
    }

    @PutMapping("/{id}/lista")
    @PreAuthorize("hasAnyRole('COCINA', 'ADMINISTRADOR')")
    public ResponseEntity<ComandaResponse> ready(@PathVariable Long id) {
        return ResponseEntity.ok(comandaService.readyComanda(id));
    }

    @PutMapping("/{id}/entregar")
    @PreAuthorize("hasAnyRole('MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<ComandaResponse> deliver(@PathVariable Long id, Principal principal) {
        return ResponseEntity.ok(comandaService.deliverComanda(id, principal.getName()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<ComandaResponse>> getAll() {
        return ResponseEntity.ok(comandaService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'COCINA', 'MESERO')")
    public ResponseEntity<ComandaResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(comandaService.findById(id));
    }
}
