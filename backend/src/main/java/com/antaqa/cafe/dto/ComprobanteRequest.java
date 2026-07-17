package com.antaqa.cafe.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComprobanteRequest {
    private Long idAtencion;
    private String tipoComprobante; // BOLETA, FACTURA
    private String numeroDocumentoCliente;
    private String nombreRazonSocial;
}
