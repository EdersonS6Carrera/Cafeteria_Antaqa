package com.antaqa.cafe.repository;

import com.antaqa.cafe.entity.Mesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface MesaRepository extends JpaRepository<Mesa, Long> {
    Optional<Mesa> findByCodigo(String codigo);
    Optional<Mesa> findByNumero(Integer numero);
    List<Mesa> findByActivoTrueOrderByNumeroAsc();
}
