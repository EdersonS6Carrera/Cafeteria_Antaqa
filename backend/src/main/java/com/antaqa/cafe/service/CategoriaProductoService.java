package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.CategoriaProductoDto;
import java.util.List;

public interface CategoriaProductoService {
    List<CategoriaProductoDto> findAll();
    List<CategoriaProductoDto> findActive();
    CategoriaProductoDto findById(Long id);
    CategoriaProductoDto save(CategoriaProductoDto categoryDto);
    CategoriaProductoDto update(Long id, CategoriaProductoDto categoryDto);
    void delete(Long id);
}
