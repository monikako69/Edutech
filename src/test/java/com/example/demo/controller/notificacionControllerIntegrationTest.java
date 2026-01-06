package com.example.demo.controller;

import com.example.demo.model.Notification;
import com.example.demo.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

  @Autowired MockMvc mockMvc;
  @Autowired ObjectMapper mapper;
  @MockBean NotificationService notificationService;

  private Notification sample;

  @BeforeEach
  void setUp() {

    sample = new Notification("Mensaje de prueba","Java");
    sample.setId(1);
    sample.setLeida(false);
    sample.setFechaCreacion(LocalDateTime.now());
    reset(notificationService);
  }

  @Test
  void getAll_debeRetornarLista() throws Exception {
    given(notificationService.obtenerTodasLasNotificaciones())
      .willReturn(List.of(sample));

    mockMvc.perform(get("/api/notificaciones"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$[0].id").value(1))
      .andExpect(jsonPath("$[0].mensaje").value("Mensaje de prueba"));

    then(notificationService).should().obtenerTodasLasNotificaciones();
  }

  @Test
  void getByCourse_debeFiltrarPorCurso() throws Exception {
    given(notificationService.obtenerNotificacionesPorCurso("Java"))
      .willReturn(List.of(sample));

    mockMvc.perform(get("/api/notificaciones/curso/Java"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$[0].curso").value("Java"));

    then(notificationService).should().obtenerNotificacionesPorCurso("Java");
  }

  @Test
  void getNoLeidas_debeRetornarSoloNoLeidas() throws Exception {
    given(notificationService.obtenerNotificacionesNoLeidas())
      .willReturn(List.of(sample));

    mockMvc.perform(get("/api/notificaciones/no-leidas"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$[0].leida").value(false));

    then(notificationService).should().obtenerNotificacionesNoLeidas();
  }

  @Test
  void countNoLeidas_debeRetornarUnLong() throws Exception {
    given(notificationService.contarNoLeidas()).willReturn(5L);

    mockMvc.perform(get("/api/notificaciones/count-no-leidas"))
      .andExpect(status().isOk())
      .andExpect(content().string("5"));

    then(notificationService).should().contarNoLeidas();
  }

  @Test
  void crearNotificacion_debeRetornar200YObjeto() throws Exception {
   
    given(notificationService.crearNotificacion("Hola","Spring"))
      .willReturn(new Notification("Hola","Spring"));

 
    String json = """
      {
        "mensaje":"Hola",
        "curso":"Spring"
      }
    """;

    mockMvc.perform(post("/api/notificaciones")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.mensaje").value("Hola"))
      .andExpect(jsonPath("$.curso").value("Spring"));

    then(notificationService).should()
      .crearNotificacion("Hola","Spring");
  }

  @Test
  void crearNotificacionCompra_debeRetornar200YObjeto() throws Exception {
    given(notificationService.crearNotificacionCompra("Java Avanzado"))
      .willReturn(new Notification("Compraste Java Avanzado","Java Avanzado"));

    String json = """
      {
        "nombreCurso":"Java Avanzado"
      }
    """;

    mockMvc.perform(post("/api/notificaciones/compra")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.curso").value("Java Avanzado"));

    then(notificationService).should()
      .crearNotificacionCompra("Java Avanzado");
  }

  @Test
  void markAsRead_debeRetornar200ConNotificacionLeida() throws Exception {
    sample.setLeida(true);
    given(notificationService.marcarComoLeida(1)).willReturn(sample);

    mockMvc.perform(put("/api/notificaciones/leer/1"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.leida").value(true));

    then(notificationService).should().marcarComoLeida(1);
  }

  @Test
  void markAsRead_idInexistente_debeRetornar404() throws Exception {
    given(notificationService.marcarComoLeida(99)).willReturn(null);

    mockMvc.perform(put("/api/notificaciones/leer/99"))
      .andExpect(status().isNotFound());

    then(notificationService).should().marcarComoLeida(99);
  }

  @Test
  void markAllAsRead_debeRetornar200() throws Exception {
    willDoNothing().given(notificationService).marcarTodasComoLeidas();

    mockMvc.perform(put("/api/notificaciones/leer-todas"))
      .andExpect(status().isOk())
      .andExpect(content().string("Todas las notificaciones marcadas como leídas"));

    then(notificationService).should().marcarTodasComoLeidas();
  }

  @Test
  void getById_debeRetornarNotificacion() throws Exception {
    given(notificationService.obtenerPorId(1)).willReturn(sample);

    mockMvc.perform(get("/api/notificaciones/1"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(1));

    then(notificationService).should().obtenerPorId(1);
  }

  @Test
  void getById_inexistente_debeRetornar404() throws Exception {
    given(notificationService.obtenerPorId(2)).willReturn(null);

    mockMvc.perform(get("/api/notificaciones/2"))
      .andExpect(status().isNotFound());

    then(notificationService).should().obtenerPorId(2);
  }

  @Test
  void delete_debeRetornar200() throws Exception {
    given(notificationService.eliminarNotificacion(1)).willReturn(true);

    mockMvc.perform(delete("/api/notificaciones/1"))
      .andExpect(status().isOk())
      .andExpect(content().string("Notificación eliminada exitosamente"));

    then(notificationService).should().eliminarNotificacion(1);
  }

  @Test
  void delete_inexistente_debeRetornar404() throws Exception {
    given(notificationService.eliminarNotificacion(2)).willReturn(false);

    mockMvc.perform(delete("/api/notificaciones/2"))
      .andExpect(status().isNotFound());

    then(notificationService).should().eliminarNotificacion(2);
  }

  @Test
  void update_debeRetornar200ConObjetoActualizado() throws Exception {
    Notification updated = new Notification("Modificado","Java");
    updated.setId(1);
    given(notificationService.actualizarNotificacion(any(Notification.class)))
      .willReturn(updated);

    String json = mapper.writeValueAsString(updated);

    mockMvc.perform(put("/api/notificaciones/1")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.mensaje").value("Modificado"));

    then(notificationService).should().actualizarNotificacion(any(Notification.class));
  }

  @Test
  void update_inexistente_debeRetornar404() throws Exception {
    given(notificationService.actualizarNotificacion(any(Notification.class)))
      .willReturn(null);

    String json = mapper.writeValueAsString(sample);

    mockMvc.perform(put("/api/notificaciones/1")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json)
      )
      .andExpect(status().isNotFound());

    then(notificationService).should().actualizarNotificacion(any(Notification.class));
  }
}
