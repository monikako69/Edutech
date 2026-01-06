package com.example.demo.controller;

import com.example.demo.model.Curso;
import com.example.demo.service.CursoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(carritoController.class)
public class carritoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CursoService cursoService;

    private Curso cursoEjemplo;

    @BeforeEach
    @Test
    void setUp() throws Exception {
        cursoEjemplo = new Curso();
        cursoEjemplo.setId(1);
        cursoEjemplo.setNombre("Java");
        cursoEjemplo.setStock(5);
        when(cursoService.getCursoId(1)).thenReturn(cursoEjemplo);
        when(cursoService.updateCurso(any(Curso.class))).thenReturn(cursoEjemplo);

   
        mockMvc.perform(delete("/api/v2/carrito/vaciar"));
    }

    @Test
    void agregarCurso_alCarrito_debeResponderConfirmacion() throws Exception {
        when(cursoService.getCursoId(1)).thenReturn(cursoEjemplo);
        when(cursoService.updateCurso(any(Curso.class))).thenReturn(cursoEjemplo);

        mockMvc.perform(post("/api/v2/carrito/agregar/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Curso agregado al carrito Java"));
    }

    @Test
    void verCarrito_debeMostrarCursosAgregados() throws Exception {
        when(cursoService.getCursoId(1)).thenReturn(cursoEjemplo);
        when(cursoService.updateCurso(any(Curso.class))).thenReturn(cursoEjemplo);
        mockMvc.perform(post("/api/v2/carrito/agregar/1"));

        mockMvc.perform(get("/api/v2/carrito"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Java"));
    }

    @Test
    void eliminarCurso_delCarrito_debeEliminarCorrectamente() throws Exception {
        when(cursoService.getCursoId(1)).thenReturn(cursoEjemplo);
        when(cursoService.updateCurso(any(Curso.class))).thenReturn(cursoEjemplo);
        mockMvc.perform(post("/api/v2/carrito/agregar/1"));

        mockMvc.perform(delete("/api/v2/carrito/eliminar/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Curso eliminado del carrito y stock restaurado"));
    }

    @Test
    void vaciarCarrito_debeResponderCorrectamente() throws Exception {
        when(cursoService.getCursoId(1)).thenReturn(cursoEjemplo);
        when(cursoService.updateCurso(any(Curso.class))).thenReturn(cursoEjemplo);
        mockMvc.perform(post("/api/v2/carrito/agregar/1"));

        mockMvc.perform(delete("/api/v2/carrito/vaciar"))
                .andExpect(status().isOk())
                .andExpect(content().string("Carrito vaciado"));
    }

    @Test
    void totalCursosCarrito_debeRetornarCantidad() throws Exception {
        when(cursoService.getCursoId(1)).thenReturn(cursoEjemplo);
        when(cursoService.updateCurso(any(Curso.class))).thenReturn(cursoEjemplo);
        mockMvc.perform(post("/api/v2/carrito/agregar/1"));

        mockMvc.perform(get("/api/v2/carrito/total"))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));
    }
}
