package com.antaqa.cafe.repository;

import com.antaqa.cafe.entity.TurnoCaja;
import com.antaqa.cafe.entity.EstadoTurno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TurnoCajaRepository extends JpaRepository<TurnoCaja, Long> {
    
    @Query("SELECT t FROM TurnoCaja t WHERE t.cajero.idUsuario = :idCajero AND t.estado = 'ABIERTO'")
    Optional<TurnoCaja> findActiveTurnByCajero(Long idCajero);
    
    List<TurnoCaja> findByEstado(EstadoTurno estado);
    
    Optional<TurnoCaja> findFirstByEstadoOrderByFechaHoraAperturaDesc(EstadoTurno estado);
}
