package com.sap.backend.controller;

import com.sap.backend.dto.RolRequest;
import com.sap.backend.dto.RolResponse;
import com.sap.backend.model.Rol;
import com.sap.backend.model.Server;
import com.sap.backend.repository.RolRepository;
import com.sap.backend.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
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
@RequestMapping("/api/roles")
public class RolController {

    private static final String ADMIN_ROLE = "ADMIN";
    private static final int NAME_MAX = 15;

    private final RolRepository roles;
    private final UserRepository users;

    public RolController(RolRepository roles, UserRepository users) {
        this.roles = roles;
        this.users = users;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<RolResponse> list() {
        return roles.findAll().stream().map(RolResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public RolResponse create(@RequestBody RolRequest request) {
        String name = validName(request);
        if (roles.findByName(name).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un rol con ese nombre");
        }
        Rol rol = new Rol();
        rol.setRolName(name);
        return RolResponse.from(roles.save(rol));
    }

    @PutMapping("/{id}")
    @Transactional
    public RolResponse update(@PathVariable Integer id, @RequestBody RolRequest request) {
        Rol rol = find(id);
        String name = validName(request);
        if (roles.findByName(name).filter(r -> !r.getId().equals(id)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un rol con ese nombre");
        }
        if (isAdminRol(rol) && !ADMIN_ROLE.equalsIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El rol ADMIN no se puede renombrar");
        }
        rol.setRolName(name);
        return RolResponse.from(rol);
    }

    // El rol solo tiene un campo editable, así que PATCH se comporta igual que PUT
    @PatchMapping("/{id}")
    @Transactional
    public RolResponse patch(@PathVariable Integer id, @RequestBody RolRequest request) {
        return update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Integer id) {
        Rol rol = find(id);
        if (isAdminRol(rol)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El rol ADMIN no se puede eliminar");
        }
        if (users.countByRolId(id) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar: hay usuarios con este rol");
        }
        // Quita el rol de los servidores a los que daba acceso (rol_server)
        for (Server server : new ArrayList<>(rol.getServers())) {
            server.getRoles().remove(rol);
        }
        roles.delete(rol);
    }

    private Rol find(Integer id) {
        return roles.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rol no encontrado: " + id));
    }

    private boolean isAdminRol(Rol rol) {
        return ADMIN_ROLE.equalsIgnoreCase(rol.getRolName());
    }

    private String validName(RolRequest request) {
        if (request == null || request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre del rol es obligatorio");
        }
        String name = request.name().trim();
        if (name.length() > NAME_MAX) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El nombre del rol no puede superar " + NAME_MAX + " caracteres");
        }
        return name;
    }
}
