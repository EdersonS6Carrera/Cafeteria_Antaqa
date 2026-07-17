package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.DashboardDto;
import com.antaqa.cafe.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public DashboardDto getDashboardData() {
        // 1. Total Ventas Historico
        String sqlTotalVentas = "SELECT COALESCE(SUM(total), 0) FROM comprobante";
        BigDecimal totalVentas = jdbcTemplate.queryForObject(sqlTotalVentas, BigDecimal.class);

        // 2. Ventas de Hoy
        String sqlVentasHoy = "SELECT COALESCE(SUM(total), 0) FROM comprobante WHERE DATE(fecha_emision) = CURDATE()";
        BigDecimal ventasHoy = jdbcTemplate.queryForObject(sqlVentasHoy, BigDecimal.class);

        // 3. Mesas Activas
        String sqlMesasActivas = "SELECT COUNT(*) FROM atencion WHERE estado IN ('ABIERTA', 'PENDIENTE_COBRO', 'PAGADA') AND tipo_atencion = 'MESA'";
        Long mesasActivas = jdbcTemplate.queryForObject(sqlMesasActivas, Long.class);

        // 4. Comandas Pendientes
        String sqlComandasPendientes = "SELECT COUNT(*) FROM comanda WHERE estado IN ('PENDIENTE', 'ACEPTADA', 'EN_PREPARACION', 'LISTA')";
        Long comandasPendientes = jdbcTemplate.queryForObject(sqlComandasPendientes, Long.class);

        // 5. Productos más vendidos
        String sqlProductos = "SELECT nombre_producto as nombre, SUM(cantidad) as qty " +
                "FROM pedido_detalle pd " +
                "JOIN pedido p ON pd.id_pedido = p.id_pedido " +
                "WHERE p.estado = 'CONFIRMADO' " +
                "GROUP BY nombre_producto " +
                "ORDER BY qty DESC " +
                "LIMIT 5";
        List<DashboardDto.ProductoMasVendido> productosMasVendidos = new ArrayList<>();
        List<Map<String, Object>> rowsProd = jdbcTemplate.queryForList(sqlProductos);
        for (Map<String, Object> row : rowsProd) {
            String nombre = (String) row.get("nombre");
            Long cantidad = ((Number) row.get("qty")).longValue();
            productosMasVendidos.add(new DashboardDto.ProductoMasVendido(nombre, cantidad));
        }

        // 6. Ventas por método de pago
        String sqlMetodos = "SELECT mp.nombre as metodo, COALESCE(SUM(p.monto), 0) as total " +
                "FROM pago p " +
                "JOIN metodo_pago mp ON p.id_metodo_pago = mp.id_metodo_pago " +
                "GROUP BY mp.nombre";
        List<DashboardDto.VentasMetodoPago> ventasPorMetodoPago = new ArrayList<>();
        List<Map<String, Object>> rowsMet = jdbcTemplate.queryForList(sqlMetodos);
        for (Map<String, Object> row : rowsMet) {
            String metodo = (String) row.get("metodo");
            BigDecimal total = (BigDecimal) row.get("total");
            ventasPorMetodoPago.add(new DashboardDto.VentasMetodoPago(metodo, total));
        }

        // 7. Ventas de los últimos 7 días
        String sqlDaily =
        "SELECT DATE(fecha_emision) AS fecha, SUM(total) AS total " +
        "FROM comprobante " +
        "WHERE fecha_emision >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
        "GROUP BY DATE(fecha_emision) " +
        "ORDER BY DATE(fecha_emision) ASC";
        List<DashboardDto.VentasDiarias> ventasUltimos7Dias = new ArrayList<>();
        List<Map<String, Object>> rowsDaily = jdbcTemplate.queryForList(sqlDaily);
        for (Map<String, Object> row : rowsDaily) {
            String fecha = String.valueOf(row.get("fecha"));
            BigDecimal total = (BigDecimal) row.get("total");
            ventasUltimos7Dias.add(new DashboardDto.VentasDiarias(fecha, total));
        }

        return DashboardDto.builder()
                .totalVentas(totalVentas)
                .ventasHoy(ventasHoy)
                .mesasActivas(mesasActivas)
                .comandasPendientes(comandasPendientes)
                .productosMasVendidos(productosMasVendidos)
                .ventasPorMetodoPago(ventasPorMetodoPago)
                .ventasUltimos7Dias(ventasUltimos7Dias)
                .build();
    }

    @Override
    public List<Map<String, Object>> getSalesReport() {
        String sql = "SELECT c.id_comprobante, c.tipo_comprobante, c.serie, c.numero, c.fecha_emision, " +
                "c.numero_documento_cliente, c.nombre_razon_social, c.subtotal, c.igv, c.total, " +
                "u.nombres as cajero_nombre, a.tipo_atencion " +
                "FROM comprobante c " +
                "JOIN usuario u ON c.id_cajero = u.id_usuario " +
                "JOIN atencion a ON c.id_atencion = a.id_atencion " +
                "ORDER BY c.fecha_emision DESC";
        return jdbcTemplate.queryForList(sql);
    }
}
