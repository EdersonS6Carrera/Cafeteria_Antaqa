package com.antaqa.cafe.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoDetalleRequest {
    private Long idProducto;
    private Integer cantidad;
    private String observacion;
}
