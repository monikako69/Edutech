package com.example.demo.controller;
//importar las clases del backend necesarias 1
import com.example.demo.model.usuario;
import com.example.demo.service.usuarioService;

//importar clase ObjectMapper para convertir objetos a JSON
import com.fasterxml.jackson.databind.ObjectMapper;

//importar las anotaciones de las pruebas JUNIT
import org.junit.jupiter.api.Test;

//importar las anotaciones spring para inyectar las dependencias Maven
import org.springframework.beans.factory.annotation.Autowired;

//importar la anotacion para las pruebas de los controladores web
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.boot.test.mock.mockito.MockBean;

//importar el tipo de contenido MediaType para las peticiones HTTP
import org.springframework.http.MediaType;

//importar MockMvc para realizar las peticiones HTTP
import org.springframework.test.web.servlet.MockMvc;

//importar las clases necesarias para realizar la peticiones HTTP simuladas
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

//importar las clases necesarias para verificar los resultados de las peticiones HTTP simuladas

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//import any para simular los argumentos en los metodos del servicio de usuario
import static org.mockito.ArgumentMatchers.any;
//importar mockito para simular el comportamiento de los metodos del sericio usuario con when
import static org.mockito.Mockito.when;

import java.util.Optional;

//usar la anotacion webMvcTest para crear una prueba a un controlador especifico(usuarioController)
@WebMvcTest(usuarioController.class)

public class usuarioControllerIntegrationTest {
    //inyectar MockMvc para realizar las peticiones HTTP simulados 
    @Autowired
    private MockMvc mockMvc;

    //simular le servicio de usuario
    @MockBean
    private usuarioService usuarioService;

    //usar ObjectMapper para canvertir los objetos de JSON
    @Autowired
    private ObjectMapper objectMapper;

    //test para simular el registro de un nuevo usuario
    @Test
    void registrarUsuario_ReturnGuardar() throws Exception {        
        usuario newUser = new usuario(); //crear una instancia de usuario
        newUser.setNombre("Camilo"); //establecer usuario de simulacion
        newUser.setEmail("camilo@gmail.com");//establecer email de simulacion
        newUser.setPassword("1234");//establecer password de simulacion

        //simular el comportamiento del metoo registrar de usuarioService con un usuario registrado
        when(usuarioService.registrar(any(usuario.class)))
            .thenReturn(newUser);

        //simular la peticion POST de usuarioController para registrar un nuevo usuario
        mockMvc.perform(post("/api/v2/usuarios/registrar")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(newUser)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Camilo"))
            .andExpect(jsonPath("$.email").value("camilo@gmail.com"))
            .andExpect(jsonPath("$.password").value("1234"));
    }

    //test para simular el inicio de sesion de un usuario registrado
    @Test
    void loginUsuario_ReturnOK() throws Exception {
        usuario userExistente = new usuario();
        userExistente.setNombre("Camilo");
        userExistente.setEmail("camilo@gmail.com");
        userExistente.setPassword("1234");

        //simular el conportamiento del metodo autenticar del servicio de usuario  service con un usuario registrado 
        when(usuarioService.autenticar("camilo@gmail.com", "1234"))
            .thenReturn(Optional.of(userExistente));

        //simular la peticion POST en usuarioController para autenticar el logni de un usuario registrado 
        mockMvc.perform(post("/api/v2/usuarios/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(userExistente)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result").value("OK"))
            .andExpect(jsonPath("$.nombre").value("Camilo"))
            .andExpect(jsonPath("$.email").value("camilo@gmail.com"))
            .andExpect(jsonPath("$.password").value("1234"));
    }

    //test para simular el login de un usuario no registrado
    @Test
    void loginUsuario_ReturnError() throws Exception {
        usuario userInexistente = new usuario();
        userInexistente.setEmail("noexiste@gmail.com");
        userInexistente.setPassword("1234");

        //simular el comportamiento del metodo autenticar con un usuario no registrado
        when(usuarioService.autenticar("noexiste@gmail.com","1234"))
            .thenReturn(Optional.empty());

        //simular la peticion POST del usuarioController para iniciar session con un usuario no registrado
        mockMvc.perform(post("/api/v2/usuarios/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(userInexistente)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result").value("ERROR"));
    }

}
