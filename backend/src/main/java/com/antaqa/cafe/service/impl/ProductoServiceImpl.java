package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.ProductoDto;
import com.antaqa.cafe.entity.CategoriaProducto;
import com.antaqa.cafe.entity.Producto;
import com.antaqa.cafe.repository.CategoriaProductoRepository;
import com.antaqa.cafe.repository.ProductoRepository;
import com.antaqa.cafe.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaProductoRepository categoryRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<ProductoDto> findAll() {
        return productoRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductoDto> findActive() {
        return productoRepository.findByActivoTrueOrderByNombreAsc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ProductoDto findById(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));
        return mapToDto(producto);
    }

    @Override
    public ProductoDto save(ProductoDto dto) {
        CategoriaProducto category = categoryRepository.findById(dto.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con id: " + dto.getIdCategoria()));

        Producto producto = Producto.builder()
                .categoria(category)
                .nombre(dto.getNombre())
                .descripcion(dto.getDescripcion())
                .precio(dto.getPrecio())
                .imagenUrl(dto.getImagenUrl())
                .disponible(dto.getDisponible() != null ? dto.getDisponible() : true)
                .activo(true)
                .build();

        return mapToDto(productoRepository.save(producto));
    }

    @Override
    public ProductoDto update(Long id, ProductoDto dto) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));

        CategoriaProducto category = categoryRepository.findById(dto.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con id: " + dto.getIdCategoria()));

        producto.setCategoria(category);
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setImagenUrl(dto.getImagenUrl());
        producto.setDisponible(dto.getDisponible() != null ? dto.getDisponible() : producto.getDisponible());
        
        Boolean newActivo = dto.getActivo() != null ? dto.getActivo() : producto.getActivo();
        producto.setActivo(newActivo);

        // Constraint check: active = TRUE OR disponible = FALSE
        if (!newActivo) {
            producto.setDisponible(false);
        }

        return mapToDto(productoRepository.save(producto));
    }

    @Override
    public void delete(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));

        if (isAssociatedWithSales(id)) {
            // Soft delete
            producto.setActivo(false);
            producto.setDisponible(false); // To satisfy DB constraint (activo=TRUE OR disponible=FALSE)
            productoRepository.save(producto);
        } else {
            // Hard delete
            productoRepository.delete(producto);
        }
    }

    @Override
    public List<ProductoDto> findByCategoria(Long idCategoria) {
        return productoRepository.findByCategoriaIdCategoria(idCategoria).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private boolean isAssociatedWithSales(Long idProducto) {
        String sql = "SELECT COUNT(*) FROM pedido_detalle WHERE id_producto = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, idProducto);
        return count != null && count > 0;
    }

    private ProductoDto mapToDto(Producto producto) {
        return ProductoDto.builder()
                .idProducto(producto.getIdProducto())
                .idCategoria(producto.getCategoria().getIdCategoria())
                .categoriaNombre(producto.getCategoria().getNombre())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .precio(producto.getPrecio())
                .imagenUrl(producto.getImagenUrl())
                .disponible(producto.getDisponible())
                .activo(producto.getActivo())
                .build();
    }
}
