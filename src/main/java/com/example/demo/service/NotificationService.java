package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.demo.model.Notification;
import com.example.demo.repository.NotificationRepository;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    

    public Notification crearNotificacion(String mensaje, String curso) {
        Notification notificacion = new Notification(mensaje, curso);
        return notificationRepository.save(notificacion);
    }
    
    
    public Notification crearNotificacionCompra(String nombreCurso) {
        String mensaje = "Realizaste la compra de " + nombreCurso;
        return crearNotificacion(mensaje, nombreCurso);
    }
    
  
    public List<Notification> obtenerTodasLasNotificaciones() {
        return notificationRepository.findAllByOrderByFechaCreacionDesc();
    }
    
    
    public List<Notification> obtenerNotificacionesPorCurso(String curso) {
        return notificationRepository.findByCurso(curso);
    }
    
   
    public List<Notification> obtenerNotificacionesNoLeidas() {
        return notificationRepository.findByLeidaFalseOrderByFechaCreacionDesc();
    }
    
    public Notification marcarComoLeida(int id) {
        Optional<Notification> notificacion = notificationRepository.findById(id);
        if (notificacion.isPresent()) {
            Notification n = notificacion.get();
            n.setLeida(true);
            return notificationRepository.save(n);
        }
        return null;
    }
    
    public void marcarTodasComoLeidas() {
        List<Notification> notificaciones = notificationRepository.findByLeidaFalse();
        for (Notification n : notificaciones) {
            n.setLeida(true);
            notificationRepository.save(n);
        }
    }
  
    public long contarNoLeidas() {
        return notificationRepository.countUnread();
    }
    
    public Notification obtenerPorId(int id) {
        return notificationRepository.findById(id).orElse(null);
    }
    
    public boolean eliminarNotificacion(int id) {
        if (notificationRepository.existsById(id)) {
            notificationRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    public Notification actualizarNotificacion(Notification notificacion) {
        if (notificationRepository.existsById(notificacion.getId())) {
            return notificationRepository.save(notificacion);
        }
        return null;
    }
}