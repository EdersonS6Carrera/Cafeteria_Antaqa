package com.antaqa.cafe.controller;

import com.antaqa.cafe.dto.PagoDto;
import com.antaqa.cafe.entity.MetodoPago;
import com.antaqa.cafe.repository.MetodoPagoRepository;
import com.antaqa.cafe.service.PagoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    @Autowired
    private PagoService pagoService;

    @Autowired
    private MetodoPagoRepository metodoPagoRepository;

    @PostMapping
    @PreAuthorize("hasAnyRole('CAJERO', 'ADMINISTRADOR')")
    public ResponseEntity<PagoDto> register(@RequestBody PagoDto dto, Principal principal) {
        return ResponseEntity.ok(pagoService.registerPago(dto, principal.getName()));
    }

    @GetMapping("/atencion/{idAtencion}")
    @PreAuthorize("hasAnyRole('CAJERO', 'MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<List<PagoDto>> getByAtencion(@PathVariable Long idAtencion) {
        return ResponseEntity.ok(pagoService.findByAtencion(idAtencion));
    }

    @GetMapping("/mis-cobros")
    @PreAuthorize("hasAnyRole('CAJERO', 'ADMINISTRADOR')")
    public ResponseEntity<List<PagoDto>> getMyPayments(Principal principal) {
        return ResponseEntity.ok(pagoService.findByCurrentCashier(principal.getName()));
    }

    @GetMapping("/metodos")
    @PreAuthorize("hasAnyRole('CAJERO', 'ADMINISTRADOR')")
    public ResponseEntity<List<MetodoPago>> getMetodos() {
        return ResponseEntity.ok(metodoPagoRepository.findByActivoTrue());
    }
}
