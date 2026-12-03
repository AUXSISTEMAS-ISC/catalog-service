package com.sena.catalog.service;

import com.sena.catalog.domain.dto.SolicitudProductoDTO;
import com.sena.catalog.domain.dto.RespuestaProductoDTO;

import java.util.List;

public interface IProductoServicio {

    List<RespuestaProductoDTO> listarTodos();

    RespuestaProductoDTO buscarPorId(Long id);

    RespuestaProductoDTO guardar(SolicitudProductoDTO solicitud);

    RespuestaProductoDTO actualizar(Long id, SolicitudProductoDTO solicitud);

    void eliminar(Long id);
}