package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class Incidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String descripcion;
    @Column(name = "fecha_creacion")
    private LocalDateTime fechaHora;

    private String estado;

    private String prioridad;

    @Column(name = "reportado_por")
    private String usuario;

}
