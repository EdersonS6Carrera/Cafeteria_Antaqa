package com.antaqa.cafe.repository;

import com.antaqa.cafe.entity.Comanda;
import com.antaqa.cafe.entity.EstadoComanda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ComandaRepository extends JpaRepository<Comanda, Long> {
    List<Comanda> findByEstado(EstadoComanda estado);
    List<Comanda> findByEstadoInOrderByFechaGeneracionAsc(List<EstadoComanda> estados);
    List<Comanda> findByUsuarioCocinaUsernameAndEstadoInOrderByFechaGeneracionDesc(String username, List<EstadoComanda> estados);
    Optional<Comanda> findByPedidoIdPedido(Long idPedido);
}
