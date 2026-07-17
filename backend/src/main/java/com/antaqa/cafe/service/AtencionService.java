package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.AtencionRequest;
import com.antaqa.cafe.dto.AtencionResponse;
import java.math.BigDecimal;
import java.util.List;

public interface AtencionService {
    AtencionResponse openAttention(AtencionRequest request, String currentUsername);
    AtencionResponse requestPayment(Long idAtencion);
    AtencionResponse closeAttention(Long idAtencion);
    AtencionResponse anulateAttention(Long idAtencion);
    AtencionResponse findById(Long id);
    List<AtencionResponse> findAllActive();
    List<AtencionResponse> findByMesero(String username);
    List<AtencionResponse> findHistoryByMesero(String username);
    BigDecimal getAccumulatedTotal(Long idAtencion);
}
