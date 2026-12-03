package com.sena.catalog.controller;

import com.sena.catalog.domain.dto.SolicitudProductoDTO;
import com.sena.catalog.domain.dto.RespuestaProductoDTO;
import com.sena.catalog.service.IProductoServicio;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final IProductoServicio productoServicio;

    public ProductoController(IProductoServicio productoServicio) {
        this.productoServicio = productoServicio;
    }

    @GetMapping
    public List<RespuestaProductoDTO> listarProductos() {
        return productoServicio.listarTodos();
    }

    @GetMapping("/{id}")
    public RespuestaProductoDTO buscarProducto(@PathVariable Long id) {
        return productoServicio.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<RespuestaProductoDTO> crearProducto(
            @Valid @RequestBody SolicitudProductoDTO solicitud) {
        RespuestaProductoDTO producto = productoServicio.guardar(solicitud);
        return ResponseEntity.created(URI.create("/api/productos/" + producto.getId())).body(producto);
    }

    @PutMapping("/{id}")
    public RespuestaProductoDTO actualizarProducto(
            @PathVariable Long id,
            @Valid @RequestBody SolicitudProductoDTO solicitud) {
        return productoServicio.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        productoServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
