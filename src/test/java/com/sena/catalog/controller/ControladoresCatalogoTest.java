package com.sena.catalog.controller;

import com.sena.catalog.domain.dto.CategoriaDTO;
import com.sena.catalog.domain.dto.RespuestaProductoDTO;
import com.sena.catalog.exception.RecursoNoEncontradoException;
import com.sena.catalog.service.ICategoriaServicio;
import com.sena.catalog.service.IProductoServicio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ProductoController.class, CategoriaController.class})
class ControladoresCatalogoTest {

    @Autowired
    private MockMvc solicitudHttp;

    @MockitoBean
    private IProductoServicio productoServicio;

    @MockitoBean
    private ICategoriaServicio categoriaServicio;

    @Test
    @DisplayName("Expone productos y categorías mediante sus endpoints de consulta")
    void consultaProductosYCategorias() throws Exception {
        when(productoServicio.listarTodos())
                .thenReturn(List.of(new RespuestaProductoDTO(1L, "Teclado RGB", 150000.0, 10, "Tecnología")));
        when(productoServicio.buscarPorId(1L))
                .thenReturn(new RespuestaProductoDTO(1L, "Teclado RGB", 150000.0, 10, "Tecnología"));
        when(categoriaServicio.listarTodas()).thenReturn(List.of(new CategoriaDTO(1L, "Tecnología")));
        when(categoriaServicio.buscarPorId(1L)).thenReturn(new CategoriaDTO(1L, "Tecnología"));

        solicitudHttp.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Teclado RGB"));
        solicitudHttp.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Tecnología"));
        solicitudHttp.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
        solicitudHttp.perform(get("/api/categorias/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("Crea, actualiza y elimina un producto con los códigos HTTP correspondientes")
    void administraProductos() throws Exception {
        RespuestaProductoDTO producto = new RespuestaProductoDTO(3L, "Teclado RGB", 150000.0, 10, "Tecnología");
        when(productoServicio.guardar(any())).thenReturn(producto);
        when(productoServicio.actualizar(org.mockito.ArgumentMatchers.eq(3L), any())).thenReturn(producto);
        doNothing().when(productoServicio).eliminar(3L);
        String cuerpo = """
                {
                  "nombre": "Teclado RGB",
                  "precio": 150000,
                  "stock": 10,
                  "categoriaId": 1
                }
                """;

        solicitudHttp.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/productos/3"))
                .andExpect(jsonPath("$.nombre").value("Teclado RGB"));
        solicitudHttp.perform(put("/api/productos/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3));
        solicitudHttp.perform(delete("/api/productos/3"))
                .andExpect(status().isNoContent());

        verify(productoServicio).guardar(any());
        verify(productoServicio).actualizar(org.mockito.ArgumentMatchers.eq(3L), any());
        verify(productoServicio).eliminar(3L);
    }

    @Test
    @DisplayName("Rechaza una solicitud de producto inválida con ErrorRespuestaDTO")
    void rechazaProductoInvalido() throws Exception {
        solicitudHttp.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "",
                                  "precio": 0,
                                  "stock": -1,
                                  "categoriaId": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigoEstado").value(400))
                .andExpect(jsonPath("$.error").value("DATOS_INVALIDOS"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    @DisplayName("Devuelve ErrorRespuestaDTO 404 para un producto inexistente")
    void informaProductoInexistente() throws Exception {
        when(productoServicio.buscarPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("El producto con ID 99 no fue encontrado."));

        solicitudHttp.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigoEstado").value(404))
                .andExpect(jsonPath("$.error").value("RECURSO_NO_ENCONTRADO"))
                .andExpect(jsonPath("$.mensaje").value("El producto con ID 99 no fue encontrado."));
    }

    @Test
    @DisplayName("Crea, actualiza y elimina una categoría con los códigos HTTP correspondientes")
    void administraCategorias() throws Exception {
        CategoriaDTO categoria = new CategoriaDTO(4L, "Tecnología");
        when(categoriaServicio.guardar(any())).thenReturn(categoria);
        when(categoriaServicio.actualizar(org.mockito.ArgumentMatchers.eq(4L), any())).thenReturn(categoria);
        doNothing().when(categoriaServicio).eliminar(4L);
        String cuerpo = "{\"nombre\":\"Tecnología\"}";

        solicitudHttp.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/categorias/4"))
                .andExpect(jsonPath("$.nombre").value("Tecnología"));
        solicitudHttp.perform(put("/api/categorias/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4));
        solicitudHttp.perform(delete("/api/categorias/4"))
                .andExpect(status().isNoContent());

        verify(categoriaServicio).guardar(any());
        verify(categoriaServicio).actualizar(org.mockito.ArgumentMatchers.eq(4L), any());
        verify(categoriaServicio).eliminar(4L);
    }

    @Test
    @DisplayName("Rechaza una solicitud de categoría inválida")
    void rechazaCategoriaInvalida() throws Exception {
        solicitudHttp.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigoEstado").value(400))
                .andExpect(jsonPath("$.error").value("DATOS_INVALIDOS"));
    }

    @Test
    @DisplayName("Devuelve 404 para una categoría inexistente")
    void informaCategoriaInexistente() throws Exception {
        when(categoriaServicio.buscarPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("La categoría con ID 99 no fue encontrada."));

        solicitudHttp.perform(get("/api/categorias/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigoEstado").value(404));
    }
}
