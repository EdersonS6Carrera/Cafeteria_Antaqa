package com.antaqa.cafe.controller;

import com.antaqa.cafe.dto.PedidoRequest;
import com.antaqa.cafe.dto.PedidoResponse;
import com.antaqa.cafe.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @PostMapping
    @PreAuthorize("hasAnyRole('MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<PedidoResponse> createDraft(@RequestBody PedidoRequest request) {
        return ResponseEntity.ok(pedidoService.createDraft(request));
    }

    @PutMapping("/{id}/items")
    @PreAuthorize("hasAnyRole('MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<PedidoResponse> addItems(@PathVariable Long id, @RequestBody PedidoRequest request) {
        return ResponseEntity.ok(pedidoService.addItemsToDraft(id, request));
    }

    @PutMapping("/{id}/confirmar")
    @PreAuthorize("hasAnyRole('MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<PedidoResponse> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.confirmPedido(id));
    }

    @PutMapping("/{id}/anular")
    @PreAuthorize("hasAnyRole('MESERO', 'ADMINISTRADOR')")
    public ResponseEntity<PedidoResponse> anulate(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.anulatePedido(id));
    }

    @GetMapping("/atencion/{idAtencion}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MESERO', 'CAJERO')")
    public ResponseEntity<List<PedidoResponse>> getByAtencion(@PathVariable Long idAtencion) {
        return ResponseEntity.ok(pedidoService.findByAtencion(idAtencion));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'MESERO', 'CAJERO')")
    public ResponseEntity<PedidoResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.findById(id));
    }
}
