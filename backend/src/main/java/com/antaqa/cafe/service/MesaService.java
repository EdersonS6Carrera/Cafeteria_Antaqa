package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.MesaDto;
import java.util.List;

public interface MesaService {
    List<MesaDto> findAll();
    List<MesaDto> findActive();
    MesaDto findById(Long id);
    MesaDto save(MesaDto mesaDto);
    MesaDto update(Long id, MesaDto mesaDto);
    void delete(Long id);
}
