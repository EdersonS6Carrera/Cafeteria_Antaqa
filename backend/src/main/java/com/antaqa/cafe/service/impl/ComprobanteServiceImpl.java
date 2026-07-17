package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.ComprobanteRequest;
import com.antaqa.cafe.dto.ComprobanteResponse;
import com.antaqa.cafe.entity.*;
import com.antaqa.cafe.repository.AtencionRepository;
import com.antaqa.cafe.repository.ComprobanteRepository;
import com.antaqa.cafe.repository.UsuarioRepository;
import com.antaqa.cafe.service.AtencionService;
import com.antaqa.cafe.service.ComprobanteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class ComprobanteServiceImpl implements ComprobanteService {

    @Autowired
    private ComprobanteRepository comprobanteRepository;

    @Autowired
    private AtencionRepository atencionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AtencionService atencionService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public ComprobanteResponse generateComprobante(ComprobanteRequest request, String cashierUsername) {
        Usuario cajero = usuarioRepository.findByUsername(cashierUsername)
                .orElseThrow(() -> new RuntimeException("Cajero no encontrado: " + cashierUsername));

        if (!cajero.getActivo() || !cajero.getRol().getNombre().equals("CAJERO") && !cajero.getRol().getNombre().equals("ADMINISTRADOR")) {
            throw new RuntimeException("El usuario no tiene permisos de cajero.");
        }

        Atencion atencion = atencionRepository.findById(request.getIdAtencion())
                .orElseThrow(() -> new RuntimeException("Atención no encontrada: " + request.getIdAtencion()));

        // Rule 16: Registrar comprobante solamente para una atencion completamente pagada
        if (atencion.getEstado() != EstadoAtencion.PAGADA) {
            throw new RuntimeException("No se puede emitir comprobante: La atención debe estar en estado PAGADA.");
        }

        TipoComprobante tipo = TipoComprobante.valueOf(request.getTipoComprobante());

        // Validate Factura requirements
        if (tipo == TipoComprobante.FACTURA) {
            String doc = request.getNumeroDocumentoCliente();
            if (doc == null || !doc.matches("^[0-9]{11}$")) {
                throw new RuntimeException("Para Factura se requiere RUC de 11 dígitos.");
            }
            if (request.getNombreRazonSocial() == null || request.getNombreRazonSocial().trim().isEmpty()) {
                throw new RuntimeException("Para Factura se requiere Razón Social.");
            }
        } else {
            // Boleta validation (DNI optional, but if present must be 8-11 digits)
            String doc = request.getNumeroDocumentoCliente();
            if (doc != null && !doc.trim().isEmpty() && !doc.matches("^[0-9]{8,11}$")) {
                throw new RuntimeException("El documento del cliente debe tener entre 8 y 11 dígitos.");
            }
        }

        // Calculate pricing
        BigDecimal total = atencionService.getAccumulatedTotal(atencion.getIdAtencion());
        BigDecimal subtotal = total.divide(BigDecimal.valueOf(1.18), 2, RoundingMode.HALF_UP);
        BigDecimal igv = total.subtract(subtotal);

        // Generate Series and Sequential Number
        String serie = (tipo == TipoComprobante.BOLETA) ? "B001" : "F001";
        String numero = generateNextNumber(tipo);

        Comprobante comprobante = Comprobante.builder()
                .atencion(atencion)
                .cajero(cajero)
                .tipoComprobante(tipo)
                .serie(serie)
                .numero(numero)
                .numeroDocumentoCliente(request.getNumeroDocumentoCliente())
                .nombreRazonSocial(request.getNombreRazonSocial())
                .subtotal(subtotal)
                .igv(igv)
                .total(total)
                .fechaEmision(LocalDateTime.now())
                .build();

        comprobante = comprobanteRepository.save(comprobante);

        // Automatically finalize table attention
        atencion.setEstado(EstadoAtencion.FINALIZADA);
        atencion.setFechaCierre(LocalDateTime.now());
        atencionRepository.save(atencion);

        return mapToResponse(comprobante);
    }

    @Override
    public ComprobanteResponse findByAtencion(Long idAtencion) {
        Comprobante comp = comprobanteRepository.findByAtencionIdAtencion(idAtencion)
                .orElseThrow(() -> new RuntimeException("Comprobante no encontrado para la atención id: " + idAtencion));
        return mapToResponse(comp);
    }

    @Override
    public ComprobanteResponse findById(Long idComprobante) {
        Comprobante comp = comprobanteRepository.findById(idComprobante)
                .orElseThrow(() -> new RuntimeException("Comprobante no encontrado con id: " + idComprobante));
        return mapToResponse(comp);
    }

    private String generateNextNumber(TipoComprobante tipo) {
        String sql = "SELECT MAX(numero) FROM comprobante WHERE tipo_comprobante = ?";
        String maxNumStr = jdbcTemplate.queryForObject(sql, String.class, tipo.name());
        
        int nextNum = 1;
        if (maxNumStr != null) {
            try {
                nextNum = Integer.parseInt(maxNumStr) + 1;
            } catch (NumberFormatException e) {
                // Ignore and start with 1
            }
        }
        return String.format("%08d", nextNum);
    }

    private ComprobanteResponse mapToResponse(Comprobante c) {
        return ComprobanteResponse.builder()
                .idComprobante(c.getIdComprobante())
                .idAtencion(c.getAtencion().getIdAtencion())
                .idCajero(c.getCajero().getIdUsuario())
                .cajeroNombres(c.getCajero().getNombres() + " " + c.getCajero().getApellidos())
                .tipoComprobante(c.getTipoComprobante().name())
                .serie(c.getSerie())
                .numero(c.getNumero())
                .numeroDocumentoCliente(c.getNumeroDocumentoCliente())
                .nombreRazonSocial(c.getNombreRazonSocial())
                .subtotal(c.getSubtotal())
                .igv(c.getIgv())
                .total(c.getTotal())
                .fechaEmision(c.getFechaEmision())
                .build();
    }
}
