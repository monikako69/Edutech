package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    private String mensaje;
    private String curso;
    private boolean leida = false;
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    
   
    public Notification() {}
    
   
    public Notification(String mensaje, String curso) {
        this.mensaje = mensaje;
        this.curso = curso;
        this.leida = false;
        this.fechaCreacion = LocalDateTime.now();
    }
}