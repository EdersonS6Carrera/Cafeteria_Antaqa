package com.antaqa.cafe.repository;

import com.antaqa.cafe.entity.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {
    Optional<Comprobante> findByAtencionIdAtencion(Long idAtencion);
    Optional<Comprobante> findFirstByTipoComprobanteOrderByFechaEmisionDesc(com.antaqa.cafe.entity.TipoComprobante tipoComprobante);
}
