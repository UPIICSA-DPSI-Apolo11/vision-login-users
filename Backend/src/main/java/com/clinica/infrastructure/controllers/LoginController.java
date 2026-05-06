package com.clinica.infrastructure.controllers;

import com.clinica.application.usecases.LoginService;
import com.clinica.domain.model.Credenciales;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/login")
public class LoginController {
    @Autowired
    private LoginService loginService;

    @PostMapping
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        Optional<Credenciales> credOpt = loginService.authenticate(username, password);
        if (credOpt.isPresent()) {
            // Aquí puedes devolver más datos del usuario si lo deseas
            return ResponseEntity.ok("Login exitoso");
        } else {
            return ResponseEntity.status(401).body("Credenciales incorrectas");
        }
    }
}
