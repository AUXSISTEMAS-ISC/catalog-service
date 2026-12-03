package com.sena.catalog.service.impl;

import com.sena.catalog.domain.dto.SolicitudProductoDTO;
import com.sena.catalog.domain.dto.RespuestaProductoDTO;
import com.sena.catalog.domain.model.Categoria;
import com.sena.catalog.domain.model.Producto;
import com.sena.catalog.exception.RecursoNoEncontradoException;
import com.sena.catalog.repository.CategoriaRepository;
import com.sena.catalog.repository.ProductoRepository;
import com.sena.catalog.service.IProductoServicio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoServicioImpl implements IProductoServicio {

    private final ProductoRepository repositorioProducto;
    private final CategoriaRepository repositorioCategoria;

    public ProductoServicioImpl(ProductoRepository repositorioProducto, CategoriaRepository repositorioCategoria) {
        this.repositorioProducto = repositorioProducto;
        this.repositorioCategoria = repositorioCategoria;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RespuestaProductoDTO> listarTodos() {
        return repositorioProducto.findAll().stream()
                .map(this::convertirADto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RespuestaProductoDTO buscarPorId(Long id) {
        Producto producto = repositorioProducto.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El producto con ID " + id + " no fue encontrado."));
        return convertirADto(producto);
    }

    @Override
    @Transactional
    public RespuestaProductoDTO guardar(SolicitudProductoDTO solicitud) {
        Categoria categoria = buscarCategoria(solicitud.getCategoriaId());
        Producto producto = new Producto();
        actualizarDatos(producto, solicitud, categoria);
        return convertirADto(repositorioProducto.save(producto));
    }

    @Override
    @Transactional
    public RespuestaProductoDTO actualizar(Long id, SolicitudProductoDTO solicitud) {
        Producto producto = repositorioProducto.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El producto con ID " + id + " no fue encontrado."));
        Categoria categoria = buscarCategoria(solicitud.getCategoriaId());
        actualizarDatos(producto, solicitud, categoria);
        return convertirADto(repositorioProducto.save(producto));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Producto producto = repositorioProducto.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El producto con ID " + id + " no fue encontrado."));
        repositorioProducto.delete(producto);
    }

    private Categoria buscarCategoria(Long id) {
        return repositorioCategoria.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La categoría con ID " + id + " no fue encontrada."));
    }

    private void actualizarDatos(Producto producto, SolicitudProductoDTO solicitud, Categoria categoria) {
        producto.setNombre(solicitud.getNombre().trim());
        producto.setPrecio(solicitud.getPrecio());
        producto.setStock(solicitud.getStock());
        producto.setCategoria(categoria);
    }

    private RespuestaProductoDTO convertirADto(Producto producto) {
        return new RespuestaProductoDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getCategoria() != null ? producto.getCategoria().getNombre() : "Sin categoría"
        );
    }
}