package com.antaqa.cafe.controller;

import com.antaqa.cafe.dto.ComprobanteRequest;
import com.antaqa.cafe.dto.ComprobanteResponse;
import com.antaqa.cafe.service.ComprobanteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/comprobantes")
public class ComprobanteController {

    @Autowired
    private ComprobanteService comprobanteService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CAJERO', 'ADMINISTRADOR')")
    public ResponseEntity<ComprobanteResponse> generate(@RequestBody ComprobanteRequest request, Principal principal) {
        return ResponseEntity.ok(comprobanteService.generateComprobante(request, principal.getName()));
    }

    @GetMapping("/atencion/{idAtencion}")
    @PreAuthorize("hasAnyRole('CAJERO', 'MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<ComprobanteResponse> getByAtencion(@PathVariable Long idAtencion) {
        return ResponseEntity.ok(comprobanteService.findByAtencion(idAtencion));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CAJERO', 'MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<ComprobanteResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(comprobanteService.findById(id));
    }
}
