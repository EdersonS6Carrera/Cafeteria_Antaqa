package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.ComandaResponse;
import java.util.List;

public interface ComandaService {
    ComandaResponse acceptComanda(Long idComanda, String kitchenUsername);
    ComandaResponse startPreparation(Long idComanda);
    ComandaResponse readyComanda(Long idComanda);
    ComandaResponse deliverComanda(Long idComanda, String deliveryUsername);
    List<ComandaResponse> findActiveComandas();
    List<ComandaResponse> findCompletedByKitchen(String username);
    List<ComandaResponse> findAll();
    ComandaResponse findById(Long idComanda);
}
