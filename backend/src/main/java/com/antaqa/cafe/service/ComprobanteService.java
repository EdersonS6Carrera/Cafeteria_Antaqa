package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.ComprobanteRequest;
import com.antaqa.cafe.dto.ComprobanteResponse;

public interface ComprobanteService {
    ComprobanteResponse generateComprobante(ComprobanteRequest request, String cashierUsername);
    ComprobanteResponse findByAtencion(Long idAtencion);
    ComprobanteResponse findById(Long idComprobante);
}
