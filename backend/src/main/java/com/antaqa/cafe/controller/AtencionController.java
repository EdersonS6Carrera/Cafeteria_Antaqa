package com.antaqa.cafe.controller;

import com.antaqa.cafe.dto.AtencionRequest;
import com.antaqa.cafe.dto.AtencionResponse;
import com.antaqa.cafe.service.AtencionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/atenciones")
public class AtencionController {

    @Autowired
    private AtencionService atencionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<AtencionResponse> open(@RequestBody AtencionRequest request, Principal principal) {
        return ResponseEntity.ok(atencionService.openAttention(request, principal.getName()));
    }

    @PutMapping("/{id}/solicitar-cobro")
    @PreAuthorize("hasAnyRole('MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<AtencionResponse> requestPayment(@PathVariable Long id) {
        return ResponseEntity.ok(atencionService.requestPayment(id));
    }

    @PutMapping("/{id}/cerrar")
    @PreAuthorize("hasAnyRole('CAJERO', 'ADMINISTRADOR')")
    public ResponseEntity<AtencionResponse> close(@PathVariable Long id) {
        return ResponseEntity.ok(atencionService.closeAttention(id));
    }

    @PutMapping("/{id}/anular")
    @PreAuthorize("hasAnyRole('MESERO', 'CAJERO', 'ADMINISTRADOR')")
    public ResponseEntity<AtencionResponse> anulate(@PathVariable Long id) {
        return ResponseEntity.ok(atencionService.anulateAttention(id));
    }

    @GetMapping("/activas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MESERO', 'CAJERO')")
    public ResponseEntity<List<AtencionResponse>> getActive() {
        return ResponseEntity.ok(atencionService.findAllActive());
    }

    @GetMapping("/mis-atenciones")
    @PreAuthorize("hasAnyRole('MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<List<AtencionResponse>> getByMesero(Principal principal) {
        return ResponseEntity.ok(atencionService.findByMesero(principal.getName()));
    }

    @GetMapping("/mis-atenciones/historial")
    @PreAuthorize("hasAnyRole('MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<List<AtencionResponse>> getHistoryByMesero(Principal principal) {
        return ResponseEntity.ok(atencionService.findHistoryByMesero(principal.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MESERO', 'CAJERO')")
    public ResponseEntity<AtencionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(atencionService.findById(id));
    }
}
