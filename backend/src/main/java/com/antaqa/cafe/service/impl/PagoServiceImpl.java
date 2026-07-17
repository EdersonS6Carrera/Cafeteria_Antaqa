package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.AtencionResponse;
import com.antaqa.cafe.dto.PagoDto;
import com.antaqa.cafe.entity.*;
import com.antaqa.cafe.repository.*;
import com.antaqa.cafe.service.AtencionService;
import com.antaqa.cafe.service.PagoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PagoServiceImpl implements PagoService {

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private AtencionRepository atencionRepository;

    @Autowired
    private TurnoCajaRepository turnRepository;

    @Autowired
    private MetodoPagoRepository metodoPagoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AtencionService atencionService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Override
    public PagoDto registerPago(PagoDto request, String currentUsername) {
        // Resolve cashier
        Usuario cajero = usuarioRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Cajero no encontrado: " + currentUsername));

        // Rule 11: Registrar pagos solamente cuando el turno de caja este ABIERTO.
        TurnoCaja activeTurn = turnRepository.findActiveTurnByCajero(cajero.getIdUsuario())
                .orElseThrow(() -> new RuntimeException("No se pueden registrar pagos: El cajero no tiene un turno de caja ABIERTO."));

        // Resolve attention
        Atencion atencion = atencionRepository.findById(request.getIdAtencion())
                .orElseThrow(() -> new RuntimeException("Atención no encontrada: " + request.getIdAtencion()));

        if (atencion.getEstado() != EstadoAtencion.PENDIENTE_COBRO && atencion.getEstado() != EstadoAtencion.ABIERTA) {
            throw new RuntimeException("La atención debe estar ABIERTA o PENDIENTE_COBRO para registrar un pago.");
        }

        // Resolve payment method
        MetodoPago metodo = metodoPagoRepository.findById(request.getIdMetodoPago())
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado con id: " + request.getIdMetodoPago()));

        if (!metodo.getActivo()) {
            throw new RuntimeException("El método de pago está inactivo.");
        }

        // Rule 12: Exigir referencia cuando requiere_referencia = TRUE
        if (metodo.getRequiereReferencia()) {
            if (request.getReferencia() == null || request.getReferencia().trim().isEmpty()) {
                throw new RuntimeException("El método de pago " + metodo.getNombre() + " requiere código de referencia.");
            }
        }

        BigDecimal montoPago = request.getMonto();
        BigDecimal montoRecibido = request.getMontoRecibido();
        BigDecimal vuelto = BigDecimal.ZERO;

        // Rule 13: Permitir monto_recibido y vuelto solamente para EFECTIVO
        if (metodo.getNombre().equalsIgnoreCase("EFECTIVO")) {
            if (montoRecibido == null) {
                montoRecibido = montoPago;
            }
            if (montoRecibido.compareTo(montoPago) < 0) {
                throw new RuntimeException("El monto recibido no puede ser menor al monto de pago.");
            }
            vuelto = montoRecibido.subtract(montoPago);
        } else {
            // For card, yape, plin: recibido must equal monto, vuelto must be zero
            montoRecibido = montoPago;
            vuelto = BigDecimal.ZERO;
        }

        // Rule 14: Evitar que la suma de pagos exceda el total calculado de la atencion
        BigDecimal totalAtencion = atencionService.getAccumulatedTotal(atencion.getIdAtencion());
        BigDecimal totalPagadoAnteriormente = pagoRepository.sumMontoByAtencionId(atencion.getIdAtencion());
        BigDecimal saldoRestante = totalAtencion.subtract(totalPagadoAnteriormente);

        if (montoPago.compareTo(saldoRestante) > 0) {
            throw new RuntimeException("El monto del pago (" + montoPago + ") excede el saldo restante de la cuenta (" + saldoRestante + ").");
        }

        // Save Pago
        Pago pago = Pago.builder()
                .atencion(atencion)
                .turnoCaja(activeTurn)
                .metodoPago(metodo)
                .monto(montoPago)
                .montoRecibido(montoRecibido)
                .vuelto(vuelto)
                .referencia(request.getReferencia())
                .fechaPago(LocalDateTime.now())
                .build();

        pago = pagoRepository.save(pago);

        // Rule 15: Marcar la atencion PAGADA cuando la suma de pagos cubra el total
        BigDecimal totalPagadoActual = totalPagadoAnteriormente.add(montoPago);
        if (totalPagadoActual.compareTo(totalAtencion) >= 0) {
            atencion.setEstado(EstadoAtencion.PAGADA);
            atencionRepository.save(atencion);
        }

        // Broadcast to WebSockets
        sendRealtimeUpdate(atencion);

        return mapToDto(pago);
    }

    @Override
    public List<PagoDto> findByAtencion(Long idAtencion) {
        return pagoRepository.findByAtencionIdAtencion(idAtencion).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<PagoDto> findByTurno(Long idTurno) {
        return pagoRepository.findByTurnoCajaIdTurnoCaja(idTurno).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<PagoDto> findByCurrentCashier(String username) {
        Usuario cajero = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Cajero no encontrado: " + username));
        return turnRepository.findActiveTurnByCajero(cajero.getIdUsuario())
                .map(turno -> pagoRepository.findByTurnoCajaIdTurnoCaja(turno.getIdTurnoCaja()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList()))
                .orElseGet(List::of);
    }

    private PagoDto mapToDto(Pago pago) {
        return PagoDto.builder()
                .idPago(pago.getIdPago())
                .idAtencion(pago.getAtencion().getIdAtencion())
                .idTurnoCaja(pago.getTurnoCaja().getIdTurnoCaja())
                .idMetodoPago(pago.getMetodoPago().getIdMetodoPago())
                .metodoPagoNombre(pago.getMetodoPago().getNombre())
                .monto(pago.getMonto())
                .montoRecibido(pago.getMontoRecibido())
                .vuelto(pago.getVuelto())
                .referencia(pago.getReferencia())
                .fechaPago(pago.getFechaPago())
                .build();
    }

    private void sendRealtimeUpdate(Atencion at) {
        try {
            // Build response
            AtencionResponse resp = AtencionResponse.builder()
                    .idAtencion(at.getIdAtencion())
                    .idMesa(at.getMesa() != null ? at.getMesa().getIdMesa() : null)
                    .mesaNumero(at.getMesa() != null ? at.getMesa().getNumero() : null)
                    .mesaCodigo(at.getMesa() != null ? at.getMesa().getCodigo() : null)
                    .idMesero(at.getMesero().getIdUsuario())
                    .meseroNombres(at.getMesero().getNombres() + " " + at.getMesero().getApellidos())
                    .tipoAtencion(at.getTipoAtencion().name())
                    .estado(at.getEstado().name())
                    .fechaApertura(at.getFechaApertura())
                    .totalAcumulado(ationTotal(at.getIdAtencion()))
                    .build();

            messagingTemplate.convertAndSend("/topic/atenciones", resp);
        } catch (Exception e) {
            System.err.println("Error sending WebSocket update: " + e.getMessage());
        }
    }

    private BigDecimal ationTotal(Long idAtencion) {
        try {
            return atencionService.getAccumulatedTotal(idAtencion);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}
