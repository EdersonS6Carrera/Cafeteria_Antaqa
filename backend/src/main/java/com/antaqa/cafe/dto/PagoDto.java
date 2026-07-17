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
public class PagoDto {
    private Long idPago;
    private Long idAtencion;
    private Long idTurnoCaja;
    private Integer idMetodoPago;
    private String metodoPagoNombre;
    private BigDecimal monto;
    private BigDecimal montoRecibido;
    private BigDecimal vuelto;
    private String referencia;
    private LocalDateTime fechaPago;
}
