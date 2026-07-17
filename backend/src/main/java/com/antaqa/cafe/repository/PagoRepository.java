package com.antaqa.cafe.repository;

import com.antaqa.cafe.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByAtencionIdAtencion(Long idAtencion);
    List<Pago> findByTurnoCajaIdTurnoCaja(Long idTurnoCaja);
    List<Pago> findByTurnoCajaCajeroUsernameOrderByFechaPagoDesc(String username);
    
    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.atencion.idAtencion = :idAtencion")
    BigDecimal sumMontoByAtencionId(Long idAtencion);
}
