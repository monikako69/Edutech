package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Curso;
import com.example.demo.service.CursoService;


@RestController
@RequestMapping("/api/cursos")
public class cursoController{
    @Autowired
    private CursoService cursoService;

    @GetMapping
    public List<Curso> listaCursos(){
        return cursoService.getCurso();
    }
    @PostMapping
    public Curso agregarCurso(@RequestBody Curso curso){
        return cursoService.saveCurso(curso);
    }
    @GetMapping("{id}")
    public Curso buscarCurso(@PathVariable int id){
        return cursoService.getCursoId(id);
    }

    @PutMapping("{id}")
    public Curso actualizarCurso(@PathVariable int id,@RequestBody Curso curso){
        return cursoService.updateCurso(curso);
    }
    @DeleteMapping("{id}")
    public String eliminarCurso(@PathVariable int id){
        return cursoService.deleteCurso(id);
    }
    @GetMapping("/total")
        public int totalCursoV2(){
            return cursoService.totalLibrosV2();
        } 
}