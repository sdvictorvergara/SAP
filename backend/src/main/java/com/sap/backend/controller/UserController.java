package com.sap.backend.controller;

import com.sap.backend.dto.UserRequest;
import com.sap.backend.dto.UserResponse;
import com.sap.backend.model.Rol;
import com.sap.backend.model.User;
import com.sap.backend.repository.RolRepository;
import com.sap.backend.repository.UserRepository;
import com.sap.backend.service.PasswordService;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final String ADMIN_ROLE = "ADMIN";
    private static final String DEFAULT_ROLE = "usuario";
    private static final int NAME_MAX = 50;
    private static final int EMAIL_MAX = 255;

    private final UserRepository users;
    private final RolRepository roles;
    private final PasswordService passwordService;

    public UserController(UserRepository users, RolRepository roles, PasswordService passwordService) {
        this.users = users;
        this.roles = roles;
        this.passwordService = passwordService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        return users.findAll().stream().map(UserResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public UserResponse get(@PathVariable Integer id) {
        return UserResponse.from(find(id));
    }

    // Si no se indica rolId se asigna el rol por defecto "usuario" (igual que en /api/auth/register)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public UserResponse create(@RequestBody UserRequest request) {
        validate(request);
        if (isBlank(request.password())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria");
        }
        String name = request.name().trim();
        String email = request.email().trim();
        checkUnique(name, email, null);

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordService.hash(request.password()));
        user.setRol(request.rolId() != null ? findRol(request.rolId()) : defaultRol());
        return UserResponse.from(users.save(user));
    }

    // password y rolId son opcionales: si faltan se conservan los actuales
    @PutMapping("/{id}")
    @Transactional
    public UserResponse update(@PathVariable Integer id, @RequestBody UserRequest request) {
        User user = find(id);
        validate(request);
        String name = request.name().trim();
        String email = request.email().trim();
        checkUnique(name, email, id);

        user.setName(name);
        user.setEmail(email);
        if (!isBlank(request.password())) {
            user.setPasswordHash(passwordService.hash(request.password()));
        }
        if (request.rolId() != null) {
            user.setRol(findRol(request.rolId()));
        }
        return UserResponse.from(user);
    }

    // Actualización parcial: solo se modifican los campos que se envían (name, email, password, rolId)
    @PatchMapping("/{id}")
    @Transactional
    public UserResponse patch(@PathVariable Integer id, @RequestBody UserRequest request) {
        User user = find(id);
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El body es obligatorio");
        }
        String name = isBlank(request.name()) ? user.getName() : request.name().trim();
        String email = isBlank(request.email()) ? user.getEmail() : request.email().trim();
        validate(new UserRequest(name, email, null, null));
        checkUnique(name, email, id);

        user.setName(name);
        user.setEmail(email);
        if (!isBlank(request.password())) {
            user.setPasswordHash(passwordService.hash(request.password()));
        }
        if (request.rolId() != null) {
            user.setRol(findRol(request.rolId()));
        }
        return UserResponse.from(user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Integer id) {
        User user = find(id);
        Rol rol = user.getRol();
        if (rol != null && ADMIN_ROLE.equalsIgnoreCase(rol.getRolName()) && users.countByRolId(rol.getId()) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar al último administrador");
        }
        users.delete(user);
    }

    private User find(Integer id) {
        return users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado: " + id));
    }

    private Rol findRol(Integer id) {
        return roles.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rol no encontrado: " + id));
    }

    private Rol defaultRol() {
        return roles.findByName(DEFAULT_ROLE).orElseGet(() -> {
            Rol r = new Rol();
            r.setRolName(DEFAULT_ROLE);
            return roles.save(r);
        });
    }

    private void validate(UserRequest r) {
        if (r == null || isBlank(r.name()) || isBlank(r.email())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre y email son obligatorios");
        }
        if (r.name().trim().length() > NAME_MAX) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El nombre no puede superar " + NAME_MAX + " caracteres");
        }
        if (r.email().trim().length() > EMAIL_MAX) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El email no puede superar " + EMAIL_MAX + " caracteres");
        }
    }

    // selfId = usuario que se está editando (se ignora a sí mismo); null al crear
    private void checkUnique(String name, String email, Integer selfId) {
        boolean emailTaken = users.findByEmail(email).filter(u -> !Objects.equals(u.getId(), selfId)).isPresent();
        boolean nameTaken = users.findByName(name).filter(u -> !Objects.equals(u.getId(), selfId)).isPresent();
        if (emailTaken || nameTaken) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario o el email ya existen");
        }
    }

    private static boolean isBlank(String v) {
        return v == null || v.isBlank();
    }
}
