package com.example.demo.controller;

import com.example.demo.model.Incidencia;
import com.example.demo.service.IncidenciaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/incidencias")
public class IncidenciaController {

    @Autowired
    private IncidenciaService incidenciaService;

    @GetMapping
    public ResponseEntity<List<Incidencia>> getAllIncidencias() {
        List<Incidencia> incidencias = incidenciaService.findAllIncidencias();
        return new ResponseEntity<>(incidencias, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Incidencia> getIncidenciaById(@PathVariable Long id) {
        Optional<Incidencia> incidencia = incidenciaService.findIncidenciaById(id);
        return incidencia.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<Incidencia> createIncidencia(@RequestBody Incidencia incidencia) {
        Incidencia newIncidencia = incidenciaService.saveIncidencia(incidencia);
        return new ResponseEntity<>(newIncidencia, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Incidencia> updateIncidencia(@PathVariable Long id,
            @RequestBody Incidencia incidenciaDetails) {
        try {
            Incidencia updatedIncidencia = incidenciaService.updateIncidencia(id, incidenciaDetails);
            return new ResponseEntity<>(updatedIncidencia, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteIncidencia(@PathVariable Long id) {
        try {
            incidenciaService.deleteIncidencia(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}