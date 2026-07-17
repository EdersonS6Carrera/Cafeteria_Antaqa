package com.antaqa.cafe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComandaResponse {
    private Long idComanda;
    private Long idPedido;
    private String estado;
    private Integer mesaNumero;
    private String mesaCodigo;
    private String tipoAtencion;
    private String meseroNombres;
    private LocalDateTime fechaGeneracion;
    private LocalDateTime fechaAceptacion;
    private LocalDateTime fechaInicioPreparacion;
    private LocalDateTime fechaLista;
    private LocalDateTime fechaEntrega;
    private List<PedidoDetalleResponse> detalles;
    private String usuarioCocinaNombres;
    private String usuarioEntregaNombres;
}
