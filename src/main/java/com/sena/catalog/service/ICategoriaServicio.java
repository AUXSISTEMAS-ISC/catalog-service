package com.sena.catalog.service;

import com.sena.catalog.domain.dto.CategoriaDTO;
import com.sena.catalog.domain.dto.SolicitudCategoriaDTO;

import java.util.List;

public interface ICategoriaServicio {

    List<CategoriaDTO> listarTodas();

    CategoriaDTO buscarPorId(Long id);

    CategoriaDTO guardar(SolicitudCategoriaDTO solicitud);

    CategoriaDTO actualizar(Long id, SolicitudCategoriaDTO solicitud);

    void eliminar(Long id);
}