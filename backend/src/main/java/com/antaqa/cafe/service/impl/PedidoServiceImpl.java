package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.*;
import com.antaqa.cafe.entity.*;
import com.antaqa.cafe.repository.*;
import com.antaqa.cafe.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PedidoServiceImpl implements PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private PedidoDetalleRepository pedidoDetalleRepository;

    @Autowired
    private AtencionRepository atencionRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ComandaRepository comandaRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Override
    public PedidoResponse createDraft(PedidoRequest request) {
        Atencion atencion = atencionRepository.findById(request.getIdAtencion())
                .orElseThrow(() -> new RuntimeException("Atención no encontrada: " + request.getIdAtencion()));

        if (atencion.getEstado() != EstadoAtencion.ABIERTA) {
            throw new RuntimeException("No se pueden agregar pedidos si la atención no está ABIERTA.");
        }

        Pedido pedido = Pedido.builder()
                .atencion(atencion)
                .estado(EstadoPedido.BORRADOR)
                .fechaCreacion(LocalDateTime.now())
                .build();
        pedido = pedidoRepository.save(pedido);

        List<PedidoDetalle> detalles = new ArrayList<>();
        if (request.getDetalles() != null && !request.getDetalles().isEmpty()) {
            for (PedidoDetalleRequest detReq : request.getDetalles()) {
                detalles.add(createDetalleFromRequest(pedido, detReq));
            }
        }

        pedidoDetalleRepository.saveAll(detalles);
        return mapToResponse(pedido, detalles);
    }

    @Override
    public PedidoResponse addItemsToDraft(Long idPedido, PedidoRequest request) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado: " + idPedido));

        if (pedido.getEstado() != EstadoPedido.BORRADOR) {
            throw new RuntimeException("Regla 7: Impedir adición de detalles cuando el pedido ya está confirmado o anulado.");
        }

        List<PedidoDetalle> detalles = new ArrayList<>();
        if (request.getDetalles() != null && !request.getDetalles().isEmpty()) {
            for (PedidoDetalleRequest detReq : request.getDetalles()) {
                detalles.add(createDetalleFromRequest(pedido, detReq));
            }
        }

        pedidoDetalleRepository.saveAll(detalles);
        
        // Reload details
        List<PedidoDetalle> allDetalles = pedidoDetalleRepository.findByPedidoIdPedido(idPedido);
        return mapToResponse(pedido, allDetalles);
    }

    @Override
    public PedidoResponse confirmPedido(Long idPedido) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado: " + idPedido));

        if (pedido.getEstado() != EstadoPedido.BORRADOR) {
            throw new RuntimeException("Solo se pueden confirmar pedidos en estado BORRADOR.");
        }

        List<PedidoDetalle> detalles = pedidoDetalleRepository.findByPedidoIdPedido(idPedido);
        
        // Rule 6: Exigir al menos un detalle antes de confirmar un pedido.
        if (detalles.isEmpty()) {
            throw new RuntimeException("No se puede confirmar un pedido sin detalles.");
        }

        pedido.setEstado(EstadoPedido.CONFIRMADO);
        pedido.setFechaConfirmacion(LocalDateTime.now());
        pedido = pedidoRepository.save(pedido);

        // Rule 8: Crear exactamente una comanda al confirmar un pedido.
        Comanda comanda = Comanda.builder()
                .pedido(pedido)
                .estado(EstadoComanda.PENDIENTE)
                .fechaGeneracion(LocalDateTime.now())
                .build();
        comandaRepository.save(comanda);

        // Notify real-time WebSockets
        sendRealtimeUpdates(pedido, comanda, detalles);

        return mapToResponse(pedido, detalles);
    }

    @Override
    public PedidoResponse anulatePedido(Long idPedido) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado: " + idPedido));

        // If confirmed, check if comanda has started preparing
        if (pedido.getEstado() == EstadoPedido.CONFIRMADO) {
            Comanda comanda = comandaRepository.findByPedidoIdPedido(idPedido)
                    .orElse(null);
            if (comanda != null && comanda.getEstado() != EstadoComanda.PENDIENTE && comanda.getEstado() != EstadoComanda.ACEPTADA) {
                throw new RuntimeException("No se puede anular el pedido: la cocina ya inició la preparación.");
            }
            if (comanda != null) {
                comandaRepository.delete(comanda);
            }
        }

        pedido.setEstado(EstadoPedido.ANULADO);
        pedido = pedidoRepository.save(pedido);
        
        List<PedidoDetalle> detalles = pedidoDetalleRepository.findByPedidoIdPedido(idPedido);

        // Notify real-time WebSockets
        messagingTemplate.convertAndSend("/topic/pedidos/updates", "Pedido " + idPedido + " anulado");

        return mapToResponse(pedido, detalles);
    }

    @Override
    public List<PedidoResponse> findByAtencion(Long idAtencion) {
        return pedidoRepository.findByAtencionIdAtencion(idAtencion).stream()
                .map(p -> {
                    List<PedidoDetalle> dets = pedidoDetalleRepository.findByPedidoIdPedido(p.getIdPedido());
                    return mapToResponse(p, dets);
                })
                .collect(Collectors.toList());
    }

    @Override
    public PedidoResponse findById(Long idPedido) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado: " + idPedido));
        List<PedidoDetalle> dets = pedidoDetalleRepository.findByPedidoIdPedido(idPedido);
        return mapToResponse(pedido, dets);
    }

    private PedidoDetalle createDetalleFromRequest(Pedido pedido, PedidoDetalleRequest detReq) {
        Producto prod = productoRepository.findById(detReq.getIdProducto())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + detReq.getIdProducto()));

        // Rule 5: No agregar productos desactivados o no disponibles a nuevos pedidos
        if (!prod.getActivo() || !prod.getDisponible()) {
            throw new RuntimeException("El producto " + prod.getNombre() + " no está disponible o está inactivo.");
        }

        return PedidoDetalle.builder()
                .pedido(pedido)
                .producto(prod)
                // Rule 17: Copiar producto.nombre a pedido_detalle.nombre_producto al agregar el item (snapshot)
                .nombreProducto(prod.getNombre())
                .cantidad(detReq.getCantidad())
                .precioUnitario(prod.getPrecio()) // Snapshot of price
                .observacion(detReq.getObservacion())
                .build();
    }

    private PedidoResponse mapToResponse(Pedido p, List<PedidoDetalle> dets) {
        BigDecimal total = BigDecimal.ZERO;
        List<PedidoDetalleResponse> details = new ArrayList<>();
        
        for (PedidoDetalle d : dets) {
            BigDecimal sub = d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad()));
            total = total.add(sub);
            details.add(PedidoDetalleResponse.builder()
                    .idPedidoDetalle(d.getIdPedidoDetalle())
                    .idProducto(d.getProducto().getIdProducto())
                    .nombreProducto(d.getNombreProducto())
                    .cantidad(d.getCantidad())
                    .precioUnitario(d.getPrecioUnitario())
                    .observacion(d.getObservacion())
                    .subtotal(sub)
                    .build());
        }

        return PedidoResponse.builder()
                .idPedido(p.getIdPedido())
                .idAtencion(p.getAtencion().getIdAtencion())
                .estado(p.getEstado().name())
                .fechaCreacion(p.getFechaCreacion())
                .fechaConfirmacion(p.getFechaConfirmacion())
                .detalles(details)
                .total(total)
                .build();
    }

    private void sendRealtimeUpdates(Pedido pedido, Comanda comanda, List<PedidoDetalle> detalles) {
        try {
            // Build ComandaResponse
            List<PedidoDetalleResponse> detResponses = detalles.stream().map(d -> {
                BigDecimal sub = d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad()));
                return PedidoDetalleResponse.builder()
                        .idPedidoDetalle(d.getIdPedidoDetalle())
                        .idProducto(d.getProducto().getIdProducto())
                        .nombreProducto(d.getNombreProducto())
                        .cantidad(d.getCantidad())
                        .precioUnitario(d.getPrecioUnitario())
                        .observacion(d.getObservacion())
                        .subtotal(sub)
                        .build();
            }).collect(Collectors.toList());

            ComandaResponse comResp = ComandaResponse.builder()
                    .idComanda(comanda.getIdComanda())
                    .idPedido(pedido.getIdPedido())
                    .estado(comanda.getEstado().name())
                    .mesaNumero(pedido.getAtencion().getMesa() != null ? pedido.getAtencion().getMesa().getNumero() : null)
                    .mesaCodigo(pedido.getAtencion().getMesa() != null ? pedido.getAtencion().getMesa().getCodigo() : null)
                    .tipoAtencion(pedido.getAtencion().getTipoAtencion().name())
                    .meseroNombres(pedido.getAtencion().getMesero().getNombres() + " " + pedido.getAtencion().getMesero().getApellidos())
                    .fechaGeneracion(comanda.getFechaGeneracion())
                    .detalles(detResponses)
                    .build();

            // Send to Kitchen channel
            messagingTemplate.convertAndSend("/topic/comandas", comResp);

            // Send to General session channel for cashiers & waiters to see updated balances
            messagingTemplate.convertAndSend("/topic/pedidos/updates", "Pedido confirmado");
        } catch (Exception e) {
            // Log error but don't break transaction
            System.err.println("Error sending WebSocket update: " + e.getMessage());
        }
    }
}
