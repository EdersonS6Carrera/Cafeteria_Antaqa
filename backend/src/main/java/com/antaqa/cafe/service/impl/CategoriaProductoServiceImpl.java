package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.CategoriaProductoDto;
import com.antaqa.cafe.entity.CategoriaProducto;
import com.antaqa.cafe.repository.CategoriaProductoRepository;
import com.antaqa.cafe.service.CategoriaProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CategoriaProductoServiceImpl implements CategoriaProductoService {

    @Autowired
    private CategoriaProductoRepository categoryRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<CategoriaProductoDto> findAll() {
        return categoryRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CategoriaProductoDto> findActive() {
        return categoryRepository.findByActivoTrueOrderByNombreAsc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public CategoriaProductoDto findById(Long id) {
        CategoriaProducto category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con id: " + id));
        return mapToDto(category);
    }

    @Override
    public CategoriaProductoDto save(CategoriaProductoDto dto) {
        validateUniqueFields(null, dto.getNombre());

        CategoriaProducto category = CategoriaProducto.builder()
                .nombre(dto.getNombre())
                .descripcion(dto.getDescripcion())
                .activo(true)
                .build();

        return mapToDto(categoryRepository.save(category));
    }

    @Override
    public CategoriaProductoDto update(Long id, CategoriaProductoDto dto) {
        CategoriaProducto category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con id: " + id));

        validateUniqueFields(id, dto.getNombre());

        category.setNombre(dto.getNombre());
        category.setDescripcion(dto.getDescripcion());
        category.setActivo(dto.getActivo() != null ? dto.getActivo() : category.getActivo());

        return mapToDto(categoryRepository.save(category));
    }

    @Override
    public void delete(Long id) {
        CategoriaProducto category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con id: " + id));

        if (isAssociatedWithSales(id)) {
            // Soft delete
            category.setActivo(false);
            categoryRepository.save(category);
        } else {
            // If there are products inside, MySQL's foreign key restrict will trigger.
            // Better to delete if empty, otherwise soft delete or throw.
            categoryRepository.delete(category);
        }
    }

    private boolean isAssociatedWithSales(Long idCategoria) {
        // Check if there are sales details for products belonging to this category
        String sql = "SELECT COUNT(*) FROM pedido_detalle pd JOIN producto p ON pd.id_producto = p.id_producto WHERE p.id_categoria = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, idCategoria);
        if (count != null && count > 0) return true;

        // Also if products exist inside this category, we can soft-delete as well to avoid foreign key violations.
        String sqlProducts = "SELECT COUNT(*) FROM producto WHERE id_categoria = ?";
        Integer countProducts = jdbcTemplate.queryForObject(sqlProducts, Integer.class, idCategoria);
        return countProducts != null && countProducts > 0;
    }

    private void validateUniqueFields(Long id, String nombre) {
        Optional<CategoriaProducto> byNombre = categoryRepository.findByNombre(nombre);
        if (byNombre.isPresent() && (id == null || !byNombre.get().getIdCategoria().equals(id))) {
            throw new RuntimeException("El nombre de la categoría ya está registrado");
        }
    }

    private CategoriaProductoDto mapToDto(CategoriaProducto category) {
        return CategoriaProductoDto.builder()
                .idCategoria(category.getIdCategoria())
                .nombre(category.getNombre())
                .descripcion(category.getDescripcion())
                .activo(category.getActivo())
                .build();
    }
}
