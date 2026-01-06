package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.model.Notification;
import com.example.demo.service.NotificationService;
import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
@CrossOrigin(origins = "*")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping
    public List<Notification> obtenerTodasLasNotificaciones() {
        return notificationService.obtenerTodasLasNotificaciones();
    }
    

    @GetMapping("/curso/{curso}")
    public List<Notification> obtenerNotificacionesPorCurso(@PathVariable String curso) {
        return notificationService.obtenerNotificacionesPorCurso(curso);
    }
    
    @GetMapping("/no-leidas")
    public List<Notification> obtenerNotificacionesNoLeidas() {
        return notificationService.obtenerNotificacionesNoLeidas();
    }
    
    @GetMapping("/count-no-leidas")
    public long contarNotificacionesNoLeidas() {
        return notificationService.contarNoLeidas();
    }
    
    @PostMapping
    public ResponseEntity<Notification> crearNotificacion(@RequestBody NotificationRequest request) {
        try {
            Notification notificacion = notificationService.crearNotificacion(
                request.getMensaje(), 
                request.getCurso()
            );
            return ResponseEntity.ok(notificacion);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/compra")
    public ResponseEntity<Notification> crearNotificacionCompra(@RequestBody CompraRequest request) {
        try {
            Notification notificacion = notificationService.crearNotificacionCompra(request.getNombreCurso());
            return ResponseEntity.ok(notificacion);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/leer/{id}")
    public ResponseEntity<Notification> marcarComoLeida(@PathVariable int id) {
        Notification notificacion = notificationService.marcarComoLeida(id);
        if (notificacion != null) {
            return ResponseEntity.ok(notificacion);
        }
        return ResponseEntity.notFound().build();
    }
 
    @PutMapping("/leer-todas")
    public ResponseEntity<String> marcarTodasComoLeidas() {
        notificationService.marcarTodasComoLeidas();
        return ResponseEntity.ok("Todas las notificaciones marcadas como leídas");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Notification> obtenerNotificacion(@PathVariable int id) {
        Notification notificacion = notificationService.obtenerPorId(id);
        if (notificacion != null) {
            return ResponseEntity.ok(notificacion);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarNotificacion(@PathVariable int id) {
        if (notificationService.eliminarNotificacion(id)) {
            return ResponseEntity.ok("Notificación eliminada exitosamente");
        }
        return ResponseEntity.notFound().build();
    }
    

    @PutMapping("/{id}")
    public ResponseEntity<Notification> actualizarNotificacion(
            @PathVariable int id, 
            @RequestBody Notification notificacion) {
        notificacion.setId(id);
        Notification actualizada = notificationService.actualizarNotificacion(notificacion);
        if (actualizada != null) {
            return ResponseEntity.ok(actualizada);
        }
        return ResponseEntity.notFound().build();
    }
    

    public static class NotificationRequest {
        private String mensaje;
        private String curso;
        
        public String getMensaje() { return mensaje; }
        public void setMensaje(String mensaje) { this.mensaje = mensaje; }
        
        public String getCurso() { return curso; }
        public void setCurso(String curso) { this.curso = curso; }
    }
    
    public static class CompraRequest {
        private String nombreCurso;
        
        public String getNombreCurso() { return nombreCurso; }
        public void setNombreCurso(String nombreCurso) { this.nombreCurso = nombreCurso; }
    }
}