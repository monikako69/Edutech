package com.example.demo.controller;

import com.example.demo.model.Incidencia;
import com.example.demo.service.IncidenciaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IncidenciaController.class)
public class incidenciaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IncidenciaService incidenciaService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listarIncidencias_debeRetornarListaJson() throws Exception {
        List<Incidencia> incidencias = List.of(
                crearIncidencia(1L, "Incidencia 1", "Descripción 1", LocalDateTime.of(2023, 1, 1, 10, 0), "Abierto",
                        "Alta", "usuario1"),
                crearIncidencia(2L, "Incidencia 2", "Descripción 2", LocalDateTime.of(2023, 1, 2, 11, 0), "Cerrado",
                        "Media", "usuario2"));

        when(incidenciaService.findAllIncidencias()).thenReturn(incidencias);

        mockMvc.perform(get("/api/incidencias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(incidencias.size()))
                .andExpect(jsonPath("$[0].titulo").value("Incidencia 1"));
    }

    @Test
    void crearIncidencia_debeGuardarYRetornarIncidencia() throws Exception {
        Incidencia incidencia = crearIncidencia(0L, "Nueva Incidencia", "Nueva descripción",
                LocalDateTime.of(2023, 2, 1, 12, 0), "Abierto", "Baja", "usuarioNuevo");

        when(incidenciaService.saveIncidencia(any(Incidencia.class))).thenReturn(incidencia);

        mockMvc.perform(post("/api/incidencias")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(incidencia)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Nueva Incidencia"));
    }

    @Test
    void buscarIncidencia_porId_existente() throws Exception {
        Incidencia incidencia = crearIncidencia(5L, "Incidencia Buscada", "Descripción buscada",
                LocalDateTime.of(2023, 3, 1, 9, 0), "En progreso", "Alta", "usuarioBusqueda");

        when(incidenciaService.findIncidenciaById(5L)).thenReturn(Optional.of(incidencia));

        mockMvc.perform(get("/api/incidencias/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Incidencia Buscada"));
    }

    @Test
    void actualizarIncidencia_existe() throws Exception {
        Incidencia incidenciaActualizada = crearIncidencia(
                10L,
                "Incidencia Actualizada",
                "Descripción actualizada",
                LocalDateTime.of(2023, 4, 2, 15, 0),
                "Cerrado",
                "Alta",
                "usuarioActualizado");

        when(incidenciaService.updateIncidencia(eq(10L), any(Incidencia.class)))
                .thenReturn(incidenciaActualizada);

        mockMvc.perform(put("/api/incidencias/10")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(incidenciaActualizada)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Incidencia Actualizada"))
                .andExpect(jsonPath("$.estado").value("Cerrado"));
    }

    @Test
    void eliminarIncidencia_existente() throws Exception {
        // Simular eliminación sin excepción
        doNothing().when(incidenciaService).deleteIncidencia(3L);

        mockMvc.perform(delete("/api/incidencias/3"))
                .andExpect(status().isNoContent());
    }

    // Método auxiliar para crear instancias de Incidencia
    private Incidencia crearIncidencia(Long id, String titulo, String descripcion, LocalDateTime fechaHora,
            String estado, String prioridad, String usuario) {
        Incidencia incidencia = new Incidencia();
        incidencia.setId(id);
        incidencia.setTitulo(titulo);
        incidencia.setDescripcion(descripcion);
        incidencia.setFechaHora(fechaHora);
        incidencia.setEstado(estado);
        incidencia.setPrioridad(prioridad);
        incidencia.setUsuario(usuario);
        return incidencia;
    }
}
