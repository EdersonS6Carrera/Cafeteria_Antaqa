package com.antaqa.cafe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComprobanteResponse {
    private Long idComprobante;
    private Long idAtencion;
    private Long idCajero;
    private String cajeroNombres;
    private String tipoComprobante;
    private String serie;
    private String numero;
    private String numeroDocumentoCliente;
    private String nombreRazonSocial;
    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal total;
    private LocalDateTime fechaEmision;
}
