package com.antaqa.cafe.repository;

import com.antaqa.cafe.entity.CategoriaProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface CategoriaProductoRepository extends JpaRepository<CategoriaProducto, Long> {
    Optional<CategoriaProducto> findByNombre(String nombre);
    List<CategoriaProducto> findByActivoTrueOrderByNombreAsc();
}
