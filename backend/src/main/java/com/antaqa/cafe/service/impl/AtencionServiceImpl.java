package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.AtencionRequest;
import com.antaqa.cafe.dto.AtencionResponse;
import com.antaqa.cafe.entity.*;
import com.antaqa.cafe.repository.AtencionRepository;
import com.antaqa.cafe.repository.MesaRepository;
import com.antaqa.cafe.repository.UsuarioRepository;
import com.antaqa.cafe.service.AtencionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class AtencionServiceImpl implements AtencionService {

    @Autowired
    private AtencionRepository atencionRepository;

    @Autowired
    private MesaRepository mesaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public AtencionResponse openAttention(AtencionRequest request, String currentUsername) {
        Usuario mesero = usuarioRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Mesero no encontrado: " + currentUsername));

        if (!mesero.getActivo() || !mesero.getRol().getNombre().equals("MESERO") && !mesero.getRol().getNombre().equals("ADMINISTRADOR")) {
            throw new RuntimeException("El usuario no tiene permisos de mesero o está inactivo.");
        }

        TipoAtencion tipo = TipoAtencion.valueOf(request.getTipoAtencion());
        Mesa mesa = null;

        if (tipo == TipoAtencion.MESA) {
            if (request.getIdMesa() == null) {
                throw new RuntimeException("Debe especificar una mesa para atención en salón.");
            }
            mesa = mesaRepository.findById(request.getIdMesa())
                    .orElseThrow(() -> new RuntimeException("Mesa no encontrada con id: " + request.getIdMesa()));
            if (!mesa.getActivo()) {
                throw new RuntimeException("La mesa está desactivada.");
            }
            
            // Check if mesa has an active attention
            Optional<Atencion> activeAtt = atencionRepository.findActiveAttentionByMesa(mesa.getIdMesa());
            if (activeAtt.isPresent()) {
                throw new RuntimeException("La mesa " + mesa.getNumero() + " ya tiene una atención activa.");
            }
        } else {
            if (request.getIdMesa() != null) {
                throw new RuntimeException("No debe especificar mesa para una atención para llevar.");
            }
        }

        Atencion atencion = Atencion.builder()
                .mesero(mesero)
                .mesa(mesa)
                .tipoAtencion(tipo)
                .estado(EstadoAtencion.ABIERTA)
                .fechaApertura(LocalDateTime.now())
                .build();

        return mapToResponse(atencionRepository.save(atencion));
    }

    @Override
    public AtencionResponse requestPayment(Long idAtencion) {
        Atencion atencion = atencionRepository.findById(idAtencion)
                .orElseThrow(() -> new RuntimeException("Atención no encontrada: " + idAtencion));

        if (atencion.getEstado() != EstadoAtencion.ABIERTA) {
            throw new RuntimeException("La atención no se encuentra ABIERTA.");
        }

        // Rule 10: No solicitar cobro si existen pedidos en BORRADOR o comandas sin finalizar
        // Check orders in BORRADOR
        String sqlBorrador = "SELECT COUNT(*) FROM pedido WHERE id_atencion = ? AND estado = 'BORRADOR'";
        Integer countBorrador = jdbcTemplate.queryForObject(sqlBorrador, Integer.class, idAtencion);
        if (countBorrador != null && countBorrador > 0) {
            throw new RuntimeException("No se puede solicitar cobro: Hay pedidos pendientes en BORRADOR.");
        }

        // Check comandas not ENTREGADA for confirmed orders in this attention
        String sqlComandas = "SELECT COUNT(*) FROM comanda c " +
                "JOIN pedido p ON c.id_pedido = p.id_pedido " +
                "WHERE p.id_atencion = ? AND c.estado <> 'ENTREGADA'";
        Integer countComandas = jdbcTemplate.queryForObject(sqlComandas, Integer.class, idAtencion);
        if (countComandas != null && countComandas > 0) {
            throw new RuntimeException("No se puede solicitar cobro: Hay comandas en cocina sin finalizar/entregar.");
        }

        // Confirm we have at least one confirmed item ordered
        BigDecimal total = getAccumulatedTotal(idAtencion);
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("No se puede solicitar cobro de una atención sin productos registrados.");
        }

        atencion.setEstado(EstadoAtencion.PENDIENTE_COBRO);
        atencion.setFechaSolicitudCobro(LocalDateTime.now());
        return mapToResponse(atencionRepository.save(atencion));
    }

    @Override
    public AtencionResponse closeAttention(Long idAtencion) {
        Atencion atencion = atencionRepository.findById(idAtencion)
                .orElseThrow(() -> new RuntimeException("Atención no encontrada: " + idAtencion));

        if (atencion.getEstado() != EstadoAtencion.PAGADA) {
            throw new RuntimeException("La atención debe estar en estado PAGADA antes de finalizarla.");
        }

        // Verify that invoice is generated
        String sqlComprobante = "SELECT COUNT(*) FROM comprobante WHERE id_atencion = ?";
        Integer countComp = jdbcTemplate.queryForObject(sqlComprobante, Integer.class, idAtencion);
        if (countComp == null || countComp == 0) {
            throw new RuntimeException("Debe emitir el comprobante (boleta/factura) antes de cerrar la atención.");
        }

        atencion.setEstado(EstadoAtencion.FINALIZADA);
        atencion.setFechaCierre(LocalDateTime.now());
        return mapToResponse(atencionRepository.save(atencion));
    }

    @Override
    public AtencionResponse anulateAttention(Long idAtencion) {
        Atencion atencion = atencionRepository.findById(idAtencion)
                .orElseThrow(() -> new RuntimeException("Atención no encontrada: " + idAtencion));

        if (atencion.getEstado() == EstadoAtencion.FINALIZADA || atencion.getEstado() == EstadoAtencion.PAGADA) {
            throw new RuntimeException("No se puede anular una atención finalizada o pagada.");
        }

        atencion.setEstado(EstadoAtencion.ANULADA);
        atencion.setFechaCierre(LocalDateTime.now());
        
        // Also cancel associated non-confirmed orders
        String sqlAnularPedidos = "UPDATE pedido SET estado = 'ANULADO' WHERE id_atencion = ? AND estado = 'BORRADOR'";
        jdbcTemplate.update(sqlAnularPedidos, idAtencion);

        return mapToResponse(atencionRepository.save(atencion));
    }

    @Override
    public AtencionResponse findById(Long id) {
        Atencion atencion = atencionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Atención no encontrada: " + id));
        return mapToResponse(atencion);
    }

    @Override
    public List<AtencionResponse> findAllActive() {
        return atencionRepository.findAllActive().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AtencionResponse> findByMesero(String username) {
        Usuario mesero = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return atencionRepository.findByMeseroIdUsuarioAndEstadoIn(
                mesero.getIdUsuario(),
                Arrays.asList(EstadoAtencion.ABIERTA, EstadoAtencion.PENDIENTE_COBRO, EstadoAtencion.PAGADA)
        ).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<AtencionResponse> findHistoryByMesero(String username) {
        usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return atencionRepository.findByMeseroUsernameOrderByFechaAperturaDesc(username).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal getAccumulatedTotal(Long idAtencion) {
        String sql = "SELECT COALESCE(SUM(pd.cantidad * pd.precio_unitario), 0) " +
                "FROM pedido_detalle pd " +
                "JOIN pedido p ON pd.id_pedido = p.id_pedido " +
                "WHERE p.id_atencion = ? AND p.estado = 'CONFIRMADO'";
        return jdbcTemplate.queryForObject(sql, BigDecimal.class, idAtencion);
    }

    private AtencionResponse mapToResponse(Atencion at) {
        return AtencionResponse.builder()
                .idAtencion(at.getIdAtencion())
                .idMesa(at.getMesa() != null ? at.getMesa().getIdMesa() : null)
                .mesaNumero(at.getMesa() != null ? at.getMesa().getNumero() : null)
                .mesaCodigo(at.getMesa() != null ? at.getMesa().getCodigo() : null)
                .idMesero(at.getMesero().getIdUsuario())
                .meseroNombres(at.getMesero().getNombres() + " " + at.getMesero().getApellidos())
                .tipoAtencion(at.getTipoAtencion().name())
                .estado(at.getEstado().name())
                .fechaApertura(at.getFechaApertura())
                .fechaSolicitudCobro(at.getFechaSolicitudCobro())
                .fechaCierre(at.getFechaCierre())
                .totalAcumulado(getAccumulatedTotal(at.getIdAtencion()))
                .build();
    }
}
