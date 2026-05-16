package com.flyaway.controller;

import com.flyaway.model.User;
import com.flyaway.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String firstName = body.get("firstName");
        String lastName = body.get("lastName");
        String email = body.get("email");
        String password = body.get("password");

        if (firstName == null || lastName == null || email == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Todos los campos son requeridos"));
        }
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email inválido"));
        }
        if (!firstName.matches(".*[A-Z].*") || !lastName.matches(".*[A-Z].*")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Nombre y apellido deben tener al menos una mayúscula"));
        }
        if (!password.matches("^(?=.*[a-zA-Z])(?=.*\\d).{8,}$")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Contraseña debe tener mínimo 8 caracteres, una letra y un número"));
        }

        try {
            User user = userService.register(firstName, lastName, email, password);
            return ResponseEntity.ok(Map.of("id", user.getId()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        try {
            User user = userService.findById(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}