package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.PedidoRequest;
import com.antaqa.cafe.dto.PedidoResponse;
import java.util.List;

public interface PedidoService {
    PedidoResponse createDraft(PedidoRequest request);
    PedidoResponse addItemsToDraft(Long idPedido, PedidoRequest request);
    PedidoResponse confirmPedido(Long idPedido);
    PedidoResponse anulatePedido(Long idPedido);
    List<PedidoResponse> findByAtencion(Long idAtencion);
    PedidoResponse findById(Long idPedido);
}
