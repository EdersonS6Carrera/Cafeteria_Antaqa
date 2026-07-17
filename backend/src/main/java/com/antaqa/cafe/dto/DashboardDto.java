package com.antaqa.cafe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDto {
    private BigDecimal totalVentas;
    private BigDecimal ventasHoy;
    private Long mesasActivas;
    private Long comandasPendientes;
    private List<ProductoMasVendido> productosMasVendidos;
    private List<VentasMetodoPago> ventasPorMetodoPago;
    private List<VentasDiarias> ventasUltimos7Dias;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductoMasVendido {
        private String nombre;
        private Long cantidad;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VentasMetodoPago {
        private String metodo;
        private BigDecimal total;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VentasDiarias {
        private String fecha;
        private BigDecimal total;
    }
}
