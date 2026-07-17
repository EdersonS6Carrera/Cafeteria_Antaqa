package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.PagoDto;
import java.util.List;

public interface PagoService {
    PagoDto registerPago(PagoDto request, String currentUsername);
    List<PagoDto> findByAtencion(Long idAtencion);
    List<PagoDto> findByTurno(Long idTurno);
    List<PagoDto> findByCurrentCashier(String username);
}
