package com.example.demo.controller;
import com.example.demo.model.usuario;
import com.example.demo.service.usuarioService;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v2/usuarios")
@CrossOrigin
public class usuarioController {
     @Autowired
      private usuarioService serv;

    //Metodo que permite registrar un usuario en la tabla usuario
    @PostMapping("/registrar") 
    public usuario registrar(@RequestBody usuario u){
        return serv.registrar(u);
    }

    @PostMapping("/login")
    public Map<String, String> login (@RequestBody usuario u){
        Optional<usuario> user = serv.autenticar(u.getEmail(), u.getPassword());
        Map<String, String> response = new HashMap<>();
        if (user.isPresent()){
            response.put("result", "OK");
            response.put("nombre", user.get().getNombre());

            //solo para el test
            response.put("email", user.get().getEmail());
            response.put("password", user.get().getPassword());

        } else {
            response.put("result", "ERROR");
        }
        return response;
    }
}
