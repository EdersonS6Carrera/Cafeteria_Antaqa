package com.antaqa.cafe.controller;

import com.antaqa.cafe.dto.TurnoCajaDto;
import com.antaqa.cafe.service.TurnoCajaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/turno-caja")
public class TurnoCajaController {

    @Autowired
    private TurnoCajaService turnService;

    @PostMapping("/abrir")
    @PreAuthorize("hasAnyRole('CAJERO', 'ADMINISTRADOR')")
    public ResponseEntity<TurnoCajaDto> open(@RequestParam BigDecimal montoApertura, Principal principal) {
        return ResponseEntity.ok(turnService.openTurn(montoApertura, principal.getName()));
    }

    @PostMapping("/{id}/cerrar")
    @PreAuthorize("hasAnyRole('CAJERO', 'ADMINISTRADOR')")
    public ResponseEntity<TurnoCajaDto> close(@PathVariable Long id, @RequestParam BigDecimal montoCierre) {
        return ResponseEntity.ok(turnService.closeTurn(id, montoCierre));
    }

    @GetMapping("/activo")
    @PreAuthorize("hasAnyRole('CAJERO', 'ADMINISTRADOR')")
    public ResponseEntity<TurnoCajaDto> getActive(Principal principal) {
        return ResponseEntity.ok(turnService.findActiveTurn(principal.getName()));
    }

    @GetMapping("/{id}/esperado")
    @PreAuthorize("hasAnyRole('CAJERO', 'ADMINISTRADOR')")
    public ResponseEntity<BigDecimal> getExpected(@PathVariable Long id) {
        return ResponseEntity.ok(turnService.getExpectedCierre(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<TurnoCajaDto>> getAll() {
        return ResponseEntity.ok(turnService.findAll());
    }
}
