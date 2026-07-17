package com.antaqa.cafe.repository;

import com.antaqa.cafe.entity.Pedido;
import com.antaqa.cafe.entity.EstadoPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByAtencionIdAtencion(Long idAtencion);
    List<Pedido> findByAtencionIdAtencionAndEstado(Long idAtencion, EstadoPedido estado);
}
