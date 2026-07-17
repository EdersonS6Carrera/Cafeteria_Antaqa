package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.ComandaResponse;
import com.antaqa.cafe.dto.PedidoDetalleResponse;
import com.antaqa.cafe.entity.*;
import com.antaqa.cafe.repository.ComandaRepository;
import com.antaqa.cafe.repository.PedidoDetalleRepository;
import com.antaqa.cafe.repository.UsuarioRepository;
import com.antaqa.cafe.service.ComandaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ComandaServiceImpl implements ComandaService {

    @Autowired
    private ComandaRepository comandaRepository;

    @Autowired
    private PedidoDetalleRepository pedidoDetalleRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Override
    public ComandaResponse acceptComanda(Long idComanda, String kitchenUsername) {
        Comanda comanda = comandaRepository.findById(idComanda)
                .orElseThrow(() -> new RuntimeException("Comanda no encontrada: " + idComanda));

        if (comanda.getEstado() != EstadoComanda.PENDIENTE) {
            throw new RuntimeException("Solo se pueden aceptar comandas en estado PENDIENTE.");
        }

        Usuario cocina = usuarioRepository.findByUsername(kitchenUsername)
                .orElseThrow(() -> new RuntimeException("Cocinero no encontrado: " + kitchenUsername));

        if (!cocina.getActivo() || !cocina.getRol().getNombre().equals("COCINA") && !cocina.getRol().getNombre().equals("ADMINISTRADOR")) {
            throw new RuntimeException("El usuario no tiene permisos de cocina.");
        }

        comanda.setEstado(EstadoComanda.ACEPTADA);
        comanda.setUsuarioCocina(cocina);
        comanda.setFechaAceptacion(LocalDateTime.now());
        
        comanda = comandaRepository.save(comanda);
        ComandaResponse resp = mapToResponse(comanda);
        broadcastUpdate(resp);
        return resp;
    }

    @Override
    public ComandaResponse startPreparation(Long idComanda) {
        Comanda comanda = comandaRepository.findById(idComanda)
                .orElseThrow(() -> new RuntimeException("Comanda no encontrada: " + idComanda));

        if (comanda.getEstado() != EstadoComanda.ACEPTADA) {
            throw new RuntimeException("Solo se pueden preparar comandas en estado ACEPTADA.");
        }

        comanda.setEstado(EstadoComanda.EN_PREPARACION);
        comanda.setFechaInicioPreparacion(LocalDateTime.now());

        comanda = comandaRepository.save(comanda);
        ComandaResponse resp = mapToResponse(comanda);
        broadcastUpdate(resp);
        return resp;
    }

    @Override
    public ComandaResponse readyComanda(Long idComanda) {
        Comanda comanda = comandaRepository.findById(idComanda)
                .orElseThrow(() -> new RuntimeException("Comanda no encontrada: " + idComanda));

        if (comanda.getEstado() != EstadoComanda.EN_PREPARACION && comanda.getEstado() != EstadoComanda.ACEPTADA) {
            throw new RuntimeException("Solo se pueden marcar como listas las comandas en preparación o aceptadas.");
        }

        if (comanda.getFechaInicioPreparacion() == null) {
            comanda.setFechaInicioPreparacion(LocalDateTime.now());
        }

        comanda.setEstado(EstadoComanda.LISTA);
        comanda.setFechaLista(LocalDateTime.now());

        comanda = comandaRepository.save(comanda);
        ComandaResponse resp = mapToResponse(comanda);
        broadcastUpdate(resp);
        return resp;
    }

    @Override
    public ComandaResponse deliverComanda(Long idComanda, String deliveryUsername) {
        Comanda comanda = comandaRepository.findById(idComanda)
                .orElseThrow(() -> new RuntimeException("Comanda no encontrada: " + idComanda));

        if (comanda.getEstado() != EstadoComanda.LISTA) {
            throw new RuntimeException("Solo se pueden entregar comandas en estado LISTA.");
        }

        Usuario mesero = usuarioRepository.findByUsername(deliveryUsername)
                .orElseThrow(() -> new RuntimeException("Mesero no encontrado: " + deliveryUsername));

        if (!mesero.getActivo() || !mesero.getRol().getNombre().equals("MESERO") && !mesero.getRol().getNombre().equals("ADMINISTRADOR")) {
            throw new RuntimeException("El usuario debe tener el rol de mesero para entregar.");
        }

        comanda.setEstado(EstadoComanda.ENTREGADA);
        comanda.setUsuarioEntrega(mesero);
        comanda.setFechaEntrega(LocalDateTime.now());

        comanda = comandaRepository.save(comanda);
        ComandaResponse resp = mapToResponse(comanda);
        broadcastUpdate(resp);
        return resp;
    }

    @Override
    public List<ComandaResponse> findActiveComandas() {
        return comandaRepository.findByEstadoInOrderByFechaGeneracionAsc(Arrays.asList(
                EstadoComanda.PENDIENTE,
                EstadoComanda.ACEPTADA,
                EstadoComanda.EN_PREPARACION,
                EstadoComanda.LISTA
        )).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<ComandaResponse> findCompletedByKitchen(String username) {
        usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario de cocina no encontrado: " + username));
        return comandaRepository.findByUsuarioCocinaUsernameAndEstadoInOrderByFechaGeneracionDesc(
                username,
                Arrays.asList(EstadoComanda.LISTA, EstadoComanda.ENTREGADA)
        ).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<ComandaResponse> findAll() {
        return comandaRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ComandaResponse findById(Long idComanda) {
        Comanda comanda = comandaRepository.findById(idComanda)
                .orElseThrow(() -> new RuntimeException("Comanda no encontrada: " + idComanda));
        return mapToResponse(comanda);
    }

    private ComandaResponse mapToResponse(Comanda c) {
        List<PedidoDetalle> dets = pedidoDetalleRepository.findByPedidoIdPedido(c.getPedido().getIdPedido());
        List<PedidoDetalleResponse> detResponses = dets.stream().map(d -> {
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

        return ComandaResponse.builder()
                .idComanda(c.getIdComanda())
                .idPedido(c.getPedido().getIdPedido())
                .estado(c.getEstado().name())
                .mesaNumero(c.getPedido().getAtencion().getMesa() != null ? c.getPedido().getAtencion().getMesa().getNumero() : null)
                .mesaCodigo(c.getPedido().getAtencion().getMesa() != null ? c.getPedido().getAtencion().getMesa().getCodigo() : null)
                .tipoAtencion(c.getPedido().getAtencion().getTipoAtencion().name())
                .meseroNombres(c.getPedido().getAtencion().getMesero().getNombres() + " " + c.getPedido().getAtencion().getMesero().getApellidos())
                .fechaGeneracion(c.getFechaGeneracion())
                .fechaAceptacion(c.getFechaAceptacion())
                .fechaInicioPreparacion(c.getFechaInicioPreparacion())
                .fechaLista(c.getFechaLista())
                .fechaEntrega(c.getFechaEntrega())
                .usuarioCocinaNombres(c.getUsuarioCocina() != null ? c.getUsuarioCocina().getNombres() + " " + c.getUsuarioCocina().getApellidos() : null)
                .usuarioEntregaNombres(c.getUsuarioEntrega() != null ? c.getUsuarioEntrega().getNombres() + " " + c.getUsuarioEntrega().getApellidos() : null)
                .detalles(detResponses)
                .build();
    }

    private void broadcastUpdate(ComandaResponse resp) {
        try {
            messagingTemplate.convertAndSend("/topic/comandas", resp);
        } catch (Exception e) {
            System.err.println("Error broadcasting comanda update: " + e.getMessage());
        }
    }
}
