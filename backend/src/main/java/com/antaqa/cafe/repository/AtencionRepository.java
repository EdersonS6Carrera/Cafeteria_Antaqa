package com.antaqa.cafe.repository;

import com.antaqa.cafe.entity.Atencion;
import com.antaqa.cafe.entity.EstadoAtencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AtencionRepository extends JpaRepository<Atencion, Long> {
    
    @Query("SELECT a FROM Atencion a WHERE a.mesa.idMesa = :idMesa AND a.estado IN ('ABIERTA', 'PENDIENTE_COBRO', 'PAGADA')")
    Optional<Atencion> findActiveAttentionByMesa(Long idMesa);
    
    List<Atencion> findByEstado(EstadoAtencion estado);
    
    List<Atencion> findByMeseroIdUsuarioAndEstadoIn(Long idMesero, List<EstadoAtencion> estados);

    List<Atencion> findByMeseroUsernameOrderByFechaAperturaDesc(String username);

    @Query("SELECT a FROM Atencion a WHERE a.estado IN ('ABIERTA', 'PENDIENTE_COBRO', 'PAGADA')")
    List<Atencion> findAllActive();
}
