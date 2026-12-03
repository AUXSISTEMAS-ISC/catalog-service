package com.sena.catalog.service;

import com.sena.catalog.domain.dto.CategoriaDTO;
import com.sena.catalog.domain.dto.SolicitudCategoriaDTO;
import com.sena.catalog.domain.model.Categoria;
import com.sena.catalog.exception.RecursoNoEncontradoException;
import com.sena.catalog.repository.CategoriaRepository;
import com.sena.catalog.service.impl.CategoriaServicioImpl;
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
class CategoriaServicioTest {

    @Mock
    private CategoriaRepository repositorioCategoria;

    @InjectMocks
    private CategoriaServicioImpl categoriaServicio;

    private Categoria categoriaPrueba;

    @BeforeEach
    void prepararDatos() {
        categoriaPrueba = new Categoria(1L, "Tecnología");
    }

    @Test
    @DisplayName("Lista categorías convertidas a DTO")
    void listaCategorias() {
        when(repositorioCategoria.findAll()).thenReturn(List.of(categoriaPrueba));

        List<CategoriaDTO> resultado = categoriaServicio.listarTodas();

        assertEquals(1, resultado.size());
        assertEquals("Tecnología", resultado.get(0).getNombre());
        verify(repositorioCategoria).findAll();
    }

    @Test
    @DisplayName("Busca una categoría existente")
    void buscaCategoriaExistente() {
        when(repositorioCategoria.findById(1L)).thenReturn(Optional.of(categoriaPrueba));

        CategoriaDTO resultado = categoriaServicio.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
        assertEquals("Tecnología", resultado.getNombre());
    }

    @Test
    @DisplayName("Falla al buscar una categoría inexistente")
    void fallaAlBuscarCategoriaInexistente() {
        when(repositorioCategoria.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> categoriaServicio.buscarPorId(99L));
    }

    @Test
    @DisplayName("Crea una categoría y normaliza espacios externos")
    void creaCategoria() {
        SolicitudCategoriaDTO solicitud = solicitudCategoria("  Tecnología  ");
        when(repositorioCategoria.save(any(Categoria.class))).thenAnswer(invocacion -> {
            Categoria guardada = invocacion.getArgument(0);
            guardada.setId(1L);
            return guardada;
        });

        CategoriaDTO resultado = categoriaServicio.guardar(solicitud);
        ArgumentCaptor<Categoria> categoriaCaptor = ArgumentCaptor.forClass(Categoria.class);

        assertEquals(1L, resultado.getId());
        assertEquals("Tecnología", resultado.getNombre());
        verify(repositorioCategoria).save(categoriaCaptor.capture());
        assertEquals("Tecnología", categoriaCaptor.getValue().getNombre());
    }

    @Test
    @DisplayName("Actualiza una categoría existente")
    void actualizaCategoria() {
        when(repositorioCategoria.findById(1L)).thenReturn(Optional.of(categoriaPrueba));
        when(repositorioCategoria.save(categoriaPrueba)).thenReturn(categoriaPrueba);

        CategoriaDTO resultado = categoriaServicio.actualizar(1L, solicitudCategoria("Periféricos"));

        assertEquals("Periféricos", resultado.getNombre());
        verify(repositorioCategoria).save(categoriaPrueba);
    }

    @Test
    @DisplayName("Falla al actualizar una categoría inexistente")
    void fallaAlActualizarCategoriaInexistente() {
        when(repositorioCategoria.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> categoriaServicio.actualizar(99L, solicitudCategoria("Periféricos")));

        verify(repositorioCategoria, never()).save(any(Categoria.class));
    }

    @Test
    @DisplayName("Elimina una categoría existente")
    void eliminaCategoria() {
        when(repositorioCategoria.findById(1L)).thenReturn(Optional.of(categoriaPrueba));

        categoriaServicio.eliminar(1L);

        verify(repositorioCategoria).delete(categoriaPrueba);
    }

    @Test
    @DisplayName("Falla al eliminar una categoría inexistente")
    void fallaAlEliminarCategoriaInexistente() {
        when(repositorioCategoria.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> categoriaServicio.eliminar(99L));

        verify(repositorioCategoria, never()).delete(any(Categoria.class));
    }

    private SolicitudCategoriaDTO solicitudCategoria(String nombre) {
        SolicitudCategoriaDTO solicitud = new SolicitudCategoriaDTO();
        solicitud.setNombre(nombre);
        return solicitud;
    }
}
