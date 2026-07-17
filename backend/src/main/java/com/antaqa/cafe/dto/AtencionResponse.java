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
public class AtencionResponse {
    private Long idAtencion;
    private Long idMesa;
    private Integer mesaNumero;
    private String mesaCodigo;
    private Long idMesero;
    private String meseroNombres;
    private String tipoAtencion;
    private String estado;
    private LocalDateTime fechaApertura;
    private LocalDateTime fechaSolicitudCobro;
    private LocalDateTime fechaCierre;
    private BigDecimal totalAcumulado;
}
