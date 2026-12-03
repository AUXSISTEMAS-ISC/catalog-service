package com.sena.catalog.service;

import com.sena.catalog.domain.dto.SolicitudProductoDTO;
import com.sena.catalog.domain.dto.RespuestaProductoDTO;
import com.sena.catalog.domain.model.Categoria;
import com.sena.catalog.domain.model.Producto;
import com.sena.catalog.exception.RecursoNoEncontradoException;
import com.sena.catalog.repository.CategoriaRepository;
import com.sena.catalog.repository.ProductoRepository;
import com.sena.catalog.service.impl.ProductoServicioImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServicioTest {

    @Mock
    private ProductoRepository repositorioProducto;

    @Mock
    private CategoriaRepository repositorioCategoria;

    @InjectMocks
    private ProductoServicioImpl productoServicio;

    private Producto productoPrueba;
    private Categoria categoriaPrueba;

    @BeforeEach
    void prepararDatos() {
        categoriaPrueba = new Categoria(1L, "Tecnología");
        productoPrueba = new Producto(1L, "Teclado RGB", 150000.0, 10, categoriaPrueba);
    }

    @Test
    @DisplayName("Crea un producto con la categoría existente")
    void creaProducto() {
        when(repositorioCategoria.findById(1L)).thenReturn(Optional.of(categoriaPrueba));
        when(repositorioProducto.save(any(Producto.class))).thenReturn(productoPrueba);

        RespuestaProductoDTO resultado = productoServicio.guardar(solicitudProducto());
        ArgumentCaptor<Producto> productoCaptor = ArgumentCaptor.forClass(Producto.class);

        assertEquals(1L, resultado.getId());
        assertEquals("Teclado RGB", resultado.getNombre());
        assertEquals(150000.0, resultado.getPrecio());
        assertEquals(10, resultado.getStock());
        assertEquals("Tecnología", resultado.getNombreCategoria());
        verify(repositorioCategoria).findById(1L);
        verify(repositorioProducto).save(productoCaptor.capture());
        assertEquals(categoriaPrueba, productoCaptor.getValue().getCategoria());
    }

    @Test
    @DisplayName("Lista productos convertidos a DTO")
    void listaProductos() {
        when(repositorioProducto.findAll()).thenReturn(List.of(productoPrueba));

        List<RespuestaProductoDTO> resultado = productoServicio.listarTodos();

        assertEquals(1, resultado.size());
        assertEquals("Teclado RGB", resultado.get(0).getNombre());
        assertEquals("Tecnología", resultado.get(0).getNombreCategoria());
        verify(repositorioProducto).findAll();
    }

    @Test
    @DisplayName("Busca un producto existente")
    void buscaProductoExistente() {
        when(repositorioProducto.findById(1L)).thenReturn(Optional.of(productoPrueba));

        RespuestaProductoDTO resultado = productoServicio.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
        assertEquals("Teclado RGB", resultado.getNombre());
        verify(repositorioProducto).findById(1L);
    }

    @Test
    @DisplayName("Falla al buscar un producto inexistente")
    void fallaAlBuscarProductoInexistente() {
        when(repositorioProducto.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> productoServicio.buscarPorId(99L));
        verify(repositorioProducto).findById(99L);
    }

    @Test
    @DisplayName("Actualiza producto y categoría")
    void actualizaProducto() {
        Categoria nuevaCategoria = new Categoria(2L, "Periféricos");
        SolicitudProductoDTO solicitud = solicitudProducto();
        solicitud.setNombre("Teclado mecánico");
        solicitud.setPrecio(180000.0);
        solicitud.setStock(5);
        solicitud.setCategoriaId(2L);
        when(repositorioProducto.findById(1L)).thenReturn(Optional.of(productoPrueba));
        when(repositorioCategoria.findById(2L)).thenReturn(Optional.of(nuevaCategoria));
        when(repositorioProducto.save(productoPrueba)).thenReturn(productoPrueba);

        RespuestaProductoDTO resultado = productoServicio.actualizar(1L, solicitud);

        assertEquals("Teclado mecánico", resultado.getNombre());
        assertEquals(180000.0, resultado.getPrecio());
        assertEquals(5, resultado.getStock());
        assertEquals("Periféricos", resultado.getNombreCategoria());
        verify(repositorioProducto).save(productoPrueba);
    }

    @Test
    @DisplayName("No actualiza si el producto no existe")
    void fallaAlActualizarProductoInexistente() {
        when(repositorioProducto.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> productoServicio.actualizar(99L, solicitudProducto()));

        verify(repositorioCategoria, never()).findById(any());
        verify(repositorioProducto, never()).save(any(Producto.class));
    }

    @Test
    @DisplayName("No actualiza si la categoría no existe")
    void fallaAlActualizarConCategoriaInexistente() {
        when(repositorioProducto.findById(1L)).thenReturn(Optional.of(productoPrueba));
        when(repositorioCategoria.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> productoServicio.actualizar(1L, solicitudProducto()));

        verify(repositorioProducto, never()).save(any(Producto.class));
    }

    @Test
    @DisplayName("Elimina un producto existente")
    void eliminaProducto() {
        when(repositorioProducto.findById(1L)).thenReturn(Optional.of(productoPrueba));

        productoServicio.eliminar(1L);

        verify(repositorioProducto).delete(productoPrueba);
    }

    @Test
    @DisplayName("Falla al eliminar un producto inexistente")
    void fallaAlEliminarProductoInexistente() {
        when(repositorioProducto.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> productoServicio.eliminar(99L));

        verify(repositorioProducto, never()).delete(any(Producto.class));
    }

    @Test
    @DisplayName("No crea un producto si la categoría no existe")
    void fallaAlCrearConCategoriaInexistente() {
        when(repositorioCategoria.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> productoServicio.guardar(solicitudProducto()));

        verify(repositorioProducto, never()).save(any(Producto.class));
    }

    private SolicitudProductoDTO solicitudProducto() {
        SolicitudProductoDTO solicitud = new SolicitudProductoDTO();
        solicitud.setNombre("Teclado RGB");
        solicitud.setPrecio(150000.0);
        solicitud.setStock(10);
        solicitud.setCategoriaId(1L);
        return solicitud;
    }
}
