package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.ProductoDto;
import java.util.List;

public interface ProductoService {
    List<ProductoDto> findAll();
    List<ProductoDto> findActive();
    ProductoDto findById(Long id);
    ProductoDto save(ProductoDto productoDto);
    ProductoDto update(Long id, ProductoDto productoDto);
    void delete(Long id);
    List<ProductoDto> findByCategoria(Long idCategoria);
}
