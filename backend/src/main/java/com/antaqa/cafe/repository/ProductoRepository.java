package com.antaqa.cafe.repository;

import com.antaqa.cafe.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoriaIdCategoria(Long idCategoria);
    List<Producto> findByActivoTrueAndDisponibleTrueOrderByNombreAsc();
    List<Producto> findByActivoTrueOrderByNombreAsc();
}
