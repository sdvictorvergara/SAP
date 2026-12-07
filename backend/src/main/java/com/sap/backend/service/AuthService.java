package com.sap.backend.service;

import com.sap.backend.dto.LoginRequest;
import com.sap.backend.dto.UserResponse;
import com.sap.backend.model.User;
import com.sap.backend.dto.RegisterRequest;
import com.sap.backend.model.Rol;
import com.sap.backend.repository.RolRepository;
import com.sap.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

//  AUTENTIFICADOR DE USUARIO/EMAIL Y CONTRASEÑA
@Service
public class AuthService {

    private final UserRepository users;
    private final RolRepository roles;
    private final PasswordService passwordService;

    public AuthService(UserRepository users, RolRepository roles, PasswordService passwordService) {
        this.users = users;
        this.roles = roles;
        this.passwordService = passwordService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (isBlank(request.name()) || isBlank(request.email()) || isBlank(request.password())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre, email y contraseña son obligatorios");
        }
        String name = request.name().trim();
        String email = request.email().trim();
        if (users.findByEmail(email).isPresent() || users.findByName(name).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario o el email ya existen");
        }
        Rol rol = roles.findByName("usuario").orElseGet(() -> {
            Rol r = new Rol();
            r.setRolName("usuario");
            return roles.save(r);
        });
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordService.hash(request.password()));
        user.setRol(rol);
        return UserResponse.from(users.save(user));
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest request) {
        if (request.username() == null || request.password() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario y la contraseña son obligatorios");
        }

        User user = users.findByEmail(request.username())
                .or(() -> users.findByName(request.username()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos"));

        if (!passwordService.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos");
        }
        return UserResponse.from(user);
    }
}
