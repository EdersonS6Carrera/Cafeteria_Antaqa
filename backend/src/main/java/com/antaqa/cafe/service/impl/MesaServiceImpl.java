package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.MesaDto;
import com.antaqa.cafe.entity.Mesa;
import com.antaqa.cafe.repository.MesaRepository;
import com.antaqa.cafe.service.MesaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class MesaServiceImpl implements MesaService {

    @Autowired
    private MesaRepository mesaRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<MesaDto> findAll() {
        return mesaRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<MesaDto> findActive() {
        return mesaRepository.findByActivoTrueOrderByNumeroAsc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public MesaDto findById(Long id) {
        Mesa mesa = mesaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mesa no encontrada con id: " + id));
        return mapToDto(mesa);
    }

    @Override
    public MesaDto save(MesaDto dto) {
        validateUniqueFields(null, dto.getCodigo(), dto.getNumero());

        Mesa mesa = Mesa.builder()
                .codigo(dto.getCodigo())
                .numero(dto.getNumero())
                .capacidad(dto.getCapacidad())
                .ubicacion(dto.getUbicacion())
                .activo(true)
                .build();

        return mapToDto(mesaRepository.save(mesa));
    }

    @Override
    public MesaDto update(Long id, MesaDto dto) {
        Mesa mesa = mesaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mesa no encontrada con id: " + id));

        validateUniqueFields(id, dto.getCodigo(), dto.getNumero());

        mesa.setCodigo(dto.getCodigo());
        mesa.setNumero(dto.getNumero());
        mesa.setCapacidad(dto.getCapacidad());
        mesa.setUbicacion(dto.getUbicacion());
        mesa.setActivo(dto.getActivo() != null ? dto.getActivo() : mesa.getActivo());

        return mapToDto(mesaRepository.save(mesa));
    }

    @Override
    public void delete(Long id) {
        Mesa mesa = mesaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mesa no encontrada con id: " + id));

        if (isAssociatedWithSales(id)) {
            // Soft delete
            mesa.setActivo(false);
            mesaRepository.save(mesa);
        } else {
            // Hard delete
            mesaRepository.delete(mesa);
        }
    }

    private boolean isAssociatedWithSales(Long idMesa) {
        String sql = "SELECT COUNT(*) FROM atencion WHERE id_mesa = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, idMesa);
        return count != null && count > 0;
    }

    private void validateUniqueFields(Long id, String codigo, Integer numero) {
        Optional<Mesa> byCodigo = mesaRepository.findByCodigo(codigo);
        if (byCodigo.isPresent() && (id == null || !byCodigo.get().getIdMesa().equals(id))) {
            throw new RuntimeException("El código de mesa ya está registrado");
        }

        Optional<Mesa> byNumero = mesaRepository.findByNumero(numero);
        if (byNumero.isPresent() && (id == null || !byNumero.get().getIdMesa().equals(id))) {
            throw new RuntimeException("El número de mesa ya está registrado");
        }
    }

    private MesaDto mapToDto(Mesa mesa) {
        return MesaDto.builder()
                .idMesa(mesa.getIdMesa())
                .codigo(mesa.getCodigo())
                .numero(mesa.getNumero())
                .capacidad(mesa.getCapacidad())
                .ubicacion(mesa.getUbicacion())
                .activo(mesa.getActivo())
                .build();
    }
}
