package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.*;

import com.example.demo.model.Curso;
import com.example.demo.service.CursoService;
import com.example.demo.service.NotificationService;

@RestController
@RequestMapping("/api/v2/carrito")
public class carritoController {

    private final List<Curso> carrito = new ArrayList<>();

    @Autowired
    private CursoService cursoServ;
    
    @Autowired
    private NotificationService notificationService;

    @PostMapping("/agregar/{id}")
    public String agregarCurso(@PathVariable int id) {
        Curso curso = cursoServ.getCursoId(id);
        if (curso != null && curso.getStock() >= 0) {
            curso.setStock(curso.getStock() - 1);     
            cursoServ.updateCurso(curso); 
            carrito.add(curso); 
            return "Curso agregado al carrito " + curso.getNombre();
        }

        return "Curso no fue encontrado o sin stock";
    }

    @GetMapping()
    public List<Curso> verCarrito() {
        return carrito;
    }

    @DeleteMapping("/eliminar/{id}")
    public String eliminarCurso(@PathVariable int id) {
        Iterator<Curso> iterator = carrito.iterator();
        while (iterator.hasNext()) {
            Curso cursoEnCarrito = iterator.next();
            if (cursoEnCarrito.getId() == id) {
               
                Curso original = cursoServ.getCursoId(id);
                if (original != null) {
                    original.setStock(original.getStock() + 1);
                    cursoServ.updateCurso(original);
                }

               
                iterator.remove();
                return "Curso eliminado del carrito y stock restaurado";
            }
        }
        return "Curso no estaba en el carrito";
    }

    @DeleteMapping("/vaciar")
    public String vaciarCarrito() {
        carrito.clear(); 
        return "Carrito vaciado";
    }

    @PostMapping("/confirmar")
    public String confirmarCompra() {
        if (carrito.isEmpty()) {
            return "El carrito está vacío";
        }
        
        Map<Integer, Integer> cantidadPorCurso = new HashMap<>();
        Map<Integer, String> nombresPorCurso = new HashMap<>();

     
        for (Curso curso : carrito) {
            cantidadPorCurso.put(curso.getId(), cantidadPorCurso.getOrDefault(curso.getId(), 0) + 1);
            nombresPorCurso.put(curso.getId(), curso.getNombre());
        }

      
        for (Map.Entry<Integer, Integer> entry : cantidadPorCurso.entrySet()) {
            Curso original = cursoServ.getCursoId(entry.getKey());
            int cantidad = entry.getValue();

            if (original == null || original.getStock() < cantidad) {
                return "No hay stock suficiente para el curso: " + (original != null ? original.getNombre() : "ID " + entry.getKey());
            }
        }

  
        try {
           
            String usuario = "Usuario"; 
            
            for (Map.Entry<Integer, Integer> entry : cantidadPorCurso.entrySet()) {
                String nombreCurso = nombresPorCurso.get(entry.getKey());
                int cantidad = entry.getValue();
                
                
                for (int i = 0; i < cantidad; i++) {
                    notificationService.crearNotificacion(nombreCurso, usuario);
                }
            }
        } catch (Exception e) {
            System.err.println("Error al crear notificaciones: " + e.getMessage());
           
        }

     
        carrito.clear();
        return "Compra confirmada con éxito. Se han generado las notificaciones correspondientes.";
    }

    @GetMapping("/total")
    public int totalCursos() {
        return carrito.size();
    }
}