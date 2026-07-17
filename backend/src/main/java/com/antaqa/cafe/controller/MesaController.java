package com.antaqa.cafe.controller;

import com.antaqa.cafe.dto.MesaDto;
import com.antaqa.cafe.service.MesaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mesas")
public class MesaController {

    @Autowired
    private MesaService mesaService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MESERO', 'CAJERO')")
    public ResponseEntity<List<MesaDto>> getAll() {
        return ResponseEntity.ok(mesaService.findAll());
    }

    @GetMapping("/activas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MESERO', 'CAJERO')")
    public ResponseEntity<List<MesaDto>> getActive() {
        return ResponseEntity.ok(mesaService.findActive());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MESERO', 'CAJERO')")
    public ResponseEntity<MesaDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(mesaService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<MesaDto> create(@RequestBody MesaDto dto) {
        return ResponseEntity.ok(mesaService.save(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<MesaDto> update(@PathVariable Long id, @RequestBody MesaDto dto) {
        return ResponseEntity.ok(mesaService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        mesaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
