package com.sap.backend.controller;

import com.sap.backend.dto.ServerRequest;
import com.sap.backend.dto.ServerResponse;
import com.sap.backend.dto.StatusRequest;
import com.sap.backend.model.Server;
import com.sap.backend.model.User;
import com.sap.backend.repository.ServerRepository;
import com.sap.backend.repository.ServiceItemRepository;
import com.sap.backend.repository.UserRepository;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/servers")
public class ServerController {

    private static final String ADMIN_ROLE = "ADMIN";

    private final ServerRepository servers;
    private final ServiceItemRepository services;
    private final UserRepository users;

    public ServerController(ServerRepository servers, ServiceItemRepository services, UserRepository users) {
        this.servers = servers;
        this.services = services;
        this.users = users;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<ServerResponse> list(@RequestParam(required = false) Integer userId) {
        List<Server> result;
        if (userId == null) {
            result = servers.findAll();
        } else {
            User user = findUser(userId);
            if (isAdmin(user)) {
                result = servers.findAll();
            } else if (user.getRol() == null) {
                result = List.of();
            } else {
                result = servers.findByRolId(user.getRol().getId());
            }
        }
        return result.stream().map(ServerResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ServerResponse get(@PathVariable Integer id, @RequestParam(required = false) Integer userId) {
        Server server = find(id);
        if (userId != null && !canSee(server, findUser(userId))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso para ver este servidor");
        }
        return ServerResponse.from(server);
    }

    // Si se indica userId, el rol del creador obtiene acceso al nuevo servidor
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ServerResponse create(@RequestBody ServerRequest request,
                                 @RequestParam(required = false) Integer userId) {
        Server server = new Server();
        apply(server, request);
        if (userId != null) {
            User user = findUser(userId);
            if (user.getRol() != null) {
                server.getRoles().add(user.getRol());
            }
        }
        return ServerResponse.from(servers.save(server));
    }

    @PutMapping("/{id}")
    @Transactional
    public ServerResponse update(@PathVariable Integer id, @RequestBody ServerRequest request) {
        Server server = find(id);
        apply(server, request);
        return ServerResponse.from(servers.save(server));
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public ServerResponse setStatus(@PathVariable Integer id, @RequestBody StatusRequest request) {
        if (!"online".equals(request.status()) && !"offline".equals(request.status())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado debe ser 'online' u 'offline'");
        }
        Server server = find(id);
        server.setOnline("online".equals(request.status()));
        return ServerResponse.from(servers.save(server));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Integer id) {
        Server server = find(id);
        services.deleteByServerId(id);
        servers.delete(server);
    }

    private Server find(Integer id) {
        return servers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servidor no encontrado: " + id));
    }

    private User findUser(Integer id) {
        return users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado: " + id));
    }

    private boolean isAdmin(User user) {
        return user.getRol() != null && (ADMIN_ROLE.equalsIgnoreCase(user.getRol().getRolName())
                || "usuario".equalsIgnoreCase(user.getRol().getRolName()));
    }

    private boolean canSee(Server server, User user) {
        if (isAdmin(user)) {
            return true;
        }
        if (user.getRol() == null) {
            return false;
        }
        return server.getRoles().stream().anyMatch(r -> r.getId().equals(user.getRol().getId()));
    }

    //  VALIDACION DE CAMPOS Y TRASPASO A LA ENTIDAD
    private void apply(Server s, ServerRequest r) {
        if (isBlank(r.name())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (isBlank(r.mac())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La MAC es obligatoria");
        }
        s.setName(r.name().trim());
        s.setMac(r.mac().trim());
        s.setIpv4(emptyToNull(r.ipv4()));
        s.setIpv6(emptyToNull(r.ipv6()));
        s.setOs(emptyToNull(r.os()));
        s.setCpu(emptyToNull(r.cpu()));
        s.setGpu(emptyToNull(r.gpu()));
        s.setRam(emptyToNull(r.ram()));
        s.setStorage(emptyToNull(r.storage()));
        s.setSystemUser(emptyToNull(r.systemUser()));
        s.setSystemPassword(isBlank(r.systemPassword()) ? null : r.systemPassword());
        s.setDbUser(emptyToNull(r.dbUser()));
        s.setDbPassword(isBlank(r.dbPassword()) ? null : r.dbPassword());
    }

    private static boolean isBlank(String v) {
        return v == null || v.isBlank();
    }

    private static String emptyToNull(String v) {
        return isBlank(v) ? null : v.trim();
    }
}