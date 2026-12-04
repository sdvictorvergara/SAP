package com.sap.backend.controller;

import com.sap.backend.dto.RolResponse;
import com.sap.backend.model.Rol;
import com.sap.backend.model.Server;
import com.sap.backend.repository.RolRepository;
import com.sap.backend.repository.ServerRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/servers/{serverId}/roles")
public class ServerRolController {

    private final ServerRepository servers;
    private final RolRepository roles;

    public ServerRolController(ServerRepository servers, RolRepository roles) {
        this.servers = servers;
        this.roles = roles;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<RolResponse> list(@PathVariable Integer serverId) {
        return findServer(serverId).getRoles().stream().map(RolResponse::from).toList();
    }

    @PostMapping("/{rolId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public List<RolResponse> grant(@PathVariable Integer serverId, @PathVariable Integer rolId) {
        Server server = findServer(serverId);
        if (!server.getRoles().add(findRol(rolId))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese rol ya tiene acceso a este servidor");
        }
        return server.getRoles().stream().map(RolResponse::from).toList();
    }

    @DeleteMapping("/{rolId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void revoke(@PathVariable Integer serverId, @PathVariable Integer rolId) {
        Server server = findServer(serverId);
        if (!server.getRoles().remove(findRol(rolId))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ese rol no tiene acceso a este servidor");
        }
    }

    private Server findServer(Integer id) {
        return servers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servidor no encontrado: " + id));
    }

    private Rol findRol(Integer id) {
        return roles.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rol no encontrado: " + id));
    }
}