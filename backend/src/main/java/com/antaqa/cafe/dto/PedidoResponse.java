package com.antaqa.cafe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedidoResponse {
    private Long idPedido;
    private Long idAtencion;
    private String estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaConfirmacion;
    private List<PedidoDetalleResponse> detalles;
    private BigDecimal total;
}
