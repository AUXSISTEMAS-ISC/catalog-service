package com.sena.catalog.controller;

import com.sena.catalog.domain.dto.CategoriaDTO;
import com.sena.catalog.domain.dto.SolicitudCategoriaDTO;
import com.sena.catalog.service.ICategoriaServicio;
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
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final ICategoriaServicio categoriaServicio;

    public CategoriaController(ICategoriaServicio categoriaServicio) {
        this.categoriaServicio = categoriaServicio;
    }

    @GetMapping
    public List<CategoriaDTO> listarCategorias() {
        return categoriaServicio.listarTodas();
    }

    @GetMapping("/{id}")
    public CategoriaDTO buscarCategoria(@PathVariable Long id) {
        return categoriaServicio.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<CategoriaDTO> crearCategoria(@Valid @RequestBody SolicitudCategoriaDTO solicitud) {
        CategoriaDTO categoria = categoriaServicio.guardar(solicitud);
        return ResponseEntity.created(URI.create("/api/categorias/" + categoria.getId())).body(categoria);
    }

    @PutMapping("/{id}")
    public CategoriaDTO actualizarCategoria(
            @PathVariable Long id,
            @Valid @RequestBody SolicitudCategoriaDTO solicitud) {
        return categoriaServicio.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {
        categoriaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
