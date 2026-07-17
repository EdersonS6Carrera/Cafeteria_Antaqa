package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.TurnoCajaDto;
import java.math.BigDecimal;
import java.util.List;

public interface TurnoCajaService {
    TurnoCajaDto openTurn(BigDecimal montoApertura, String cashierUsername);
    TurnoCajaDto closeTurn(Long idTurnoCaja, BigDecimal montoCierre);
    TurnoCajaDto findActiveTurn(String cashierUsername);
    BigDecimal getExpectedCierre(Long idTurnoCaja);
    List<TurnoCajaDto> findAll();
}
