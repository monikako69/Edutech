package com.example.demo.service;

import com.example.demo.model.Incidencia;
import com.example.demo.repository.IncidenciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class IncidenciaService {

    @Autowired
    private IncidenciaRepository incidenciaRepository;

    public List<Incidencia> findAllIncidencias() {
        return incidenciaRepository.findAll();
    }

    public Optional<Incidencia> findIncidenciaById(Long id) {
        return incidenciaRepository.findById(id);
    }

    public Incidencia saveIncidencia(Incidencia incidencia) {
        return incidenciaRepository.save(incidencia);
    }

    public void deleteIncidencia(Long id) {
        incidenciaRepository.deleteById(id);
    }

    public Incidencia updateIncidencia(Long id, Incidencia incidenciaDetails) {
        Optional<Incidencia> optionalIncidencia = incidenciaRepository.findById(id);
        if (optionalIncidencia.isPresent()) {
            Incidencia incidencia = optionalIncidencia.get();
            incidencia.setTitulo(incidenciaDetails.getTitulo());
            incidencia.setDescripcion(incidenciaDetails.getDescripcion());
            incidencia.setFechaHora(incidenciaDetails.getFechaHora());
            incidencia.setEstado(incidenciaDetails.getEstado());
            incidencia.setPrioridad(incidenciaDetails.getPrioridad());
            incidencia.setUsuario(incidenciaDetails.getUsuario());
            return incidenciaRepository.save(incidencia);
        } else {

            throw new RuntimeException("Incidencia no encontrada con id " + id);
        }
    }
}