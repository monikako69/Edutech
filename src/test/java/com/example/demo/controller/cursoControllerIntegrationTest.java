package com.example.demo.controller;

import com.example.demo.model.Curso;
import com.example.demo.service.CursoService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(cursoController.class)
public class cursoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CursoService cursoService;

    @Autowired
    private ObjectMapper objectMapper;

     @Test
    void listarCursos_debeRetornarListaJson() throws Exception {
        Curso curso1 = new Curso();
        curso1.setId(1);
        curso1.setNombre("ciberseguridad");
        curso1.setStock(10);

        Curso curso2 = new Curso();
        curso2.setId(2);
        curso2.setNombre("Java");
        curso2.setStock(5);

        List<Curso> cursos = List.of(curso1, curso2);

        when(cursoService.getCurso()).thenReturn(cursos);

        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("ciberseguridad"));
    }
    @Test
    void agregarCurso_debeGuardarYRetornarCurso() throws Exception {
        Curso curso = new Curso();
        curso.setId(0);
        curso.setNombre("Java");
        curso.setStock(12);

        when(cursoService.saveCurso(any(Curso.class))).thenReturn(curso);

        mockMvc.perform(post("/api/cursos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(curso)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Java"));
    }

    @Test
    void buscarCurso_porId_existente() throws Exception {
        Curso curso = new Curso();
        curso.setId(5);
        curso.setNombre("Java");
        curso.setStock(8);

        when(cursoService.getCursoId(5)).thenReturn(curso);

        mockMvc.perform(get("/api/cursos/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Java"));
    }

    @Test
    void eliminarCurso_existente() throws Exception {
        when(cursoService.deleteCurso(3)).thenReturn("curso eliminado");

        mockMvc.perform(delete("/api/cursos/3"))
                .andExpect(status().isOk())
                .andExpect(content().string("curso eliminado"));
    }

    @Test
    void totalCursosV2_debeRetornarCantidad() throws Exception {
        when(cursoService.totalLibrosV2()).thenReturn(10);

        mockMvc.perform(get("/api/cursos/total"))
                .andExpect(status().isOk())
                .andExpect(content().string("10"));
    }
}