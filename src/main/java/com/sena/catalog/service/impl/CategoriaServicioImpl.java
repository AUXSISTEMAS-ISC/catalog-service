package com.sena.catalog.service.impl;

import com.sena.catalog.domain.dto.CategoriaDTO;
import com.sena.catalog.domain.dto.SolicitudCategoriaDTO;
import com.sena.catalog.domain.model.Categoria;
import com.sena.catalog.exception.RecursoNoEncontradoException;
import com.sena.catalog.repository.CategoriaRepository;
import com.sena.catalog.service.ICategoriaServicio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaServicioImpl implements ICategoriaServicio {

    private final CategoriaRepository repositorioCategoria;

    public CategoriaServicioImpl(CategoriaRepository repositorioCategoria) {
        this.repositorioCategoria = repositorioCategoria;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaDTO> listarTodas() {
        return repositorioCategoria.findAll().stream()
                .map(this::convertirADto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaDTO buscarPorId(Long id) {
        return convertirADto(buscarCategoria(id));
    }

    @Override
    @Transactional
    public CategoriaDTO guardar(SolicitudCategoriaDTO solicitud) {
        Categoria categoria = new Categoria();
        categoria.setNombre(solicitud.getNombre().trim());
        return convertirADto(repositorioCategoria.save(categoria));
    }

    @Override
    @Transactional
    public CategoriaDTO actualizar(Long id, SolicitudCategoriaDTO solicitud) {
        Categoria categoria = buscarCategoria(id);
        categoria.setNombre(solicitud.getNombre().trim());
        return convertirADto(repositorioCategoria.save(categoria));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        repositorioCategoria.delete(buscarCategoria(id));
    }

    private Categoria buscarCategoria(Long id) {
        return repositorioCategoria.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La categoría con ID " + id + " no fue encontrada."));
    }

    private CategoriaDTO convertirADto(Categoria categoria) {
        return new CategoriaDTO(categoria.getId(), categoria.getNombre());
    }
}