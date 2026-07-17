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
public class TurnoCajaDto {
    private Long idTurnoCaja;
    private Long idCajero;
    private String cajeroNombres;
    private LocalDateTime fechaHoraApertura;
    private BigDecimal montoApertura;
    private LocalDateTime fechaHoraCierre;
    private BigDecimal montoCierre;
    private String estado;
}
