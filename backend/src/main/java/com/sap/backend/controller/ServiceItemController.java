package com.sap.backend.controller;

import com.sap.backend.dto.ServiceItemRequest;
import com.sap.backend.dto.ServiceItemResponse;
import com.sap.backend.dto.StatusRequest;
import com.sap.backend.model.Server;
import com.sap.backend.model.ServiceItem;
import com.sap.backend.repository.ServerRepository;
import com.sap.backend.repository.ServiceItemRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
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
@RequestMapping("/api/services")
public class ServiceItemController {

    private final ServiceItemRepository services;
    private final ServerRepository servers;

    public ServiceItemController(ServiceItemRepository services, ServerRepository servers) {
        this.services = services;
        this.servers = servers;
    }

    @GetMapping
    public List<ServiceItemResponse> list(@RequestParam(required = false) Integer serverId) {
        return (serverId == null ? services.findAll() : services.findByServerId(serverId))
                .stream().map(ServiceItemResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ServiceItemResponse create(@RequestBody ServiceItemRequest request) {
        if (request == null || request.serverId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El servidor (serverId) es obligatorio");
        }
        ServiceItem service = new ServiceItem();
        service.setServer(findServer(request.serverId()));
        apply(service, request);
        return ServiceItemResponse.from(services.save(service));
    }

    // serverId y status son opcionales: si faltan se conservan los actuales
    @PutMapping("/{id}")
    @Transactional
    public ServiceItemResponse update(@PathVariable Integer id, @RequestBody ServiceItemRequest request) {
        ServiceItem service = services.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado: " + id));
        if (request != null && request.serverId() != null) {
            service.setServer(findServer(request.serverId()));
        }
        apply(service, request);
        return ServiceItemResponse.from(services.save(service));
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public ServiceItemResponse setStatus(@PathVariable Integer id, @RequestBody StatusRequest request) {
        if (request == null || (!"online".equals(request.status()) && !"offline".equals(request.status()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado debe ser 'online' u 'offline'");
        }
        ServiceItem service = services.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado: " + id));
        service.setStatus("online".equals(request.status()));
        return ServiceItemResponse.from(services.save(service));
    }

    private Server findServer(Integer id) {
        return servers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servidor no encontrado: " + id));
    }

    //  VALIDACION DE CAMPOS Y TRASPASO A LA ENTIDAD
    private void apply(ServiceItem s, ServiceItemRequest r) {
        if (r == null || r.name() == null || r.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (r.name().trim().length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre no puede superar 50 caracteres");
        }
        if (r.port() == null || r.port() < 1 || r.port() > 65535) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El puerto debe estar entre 1 y 65535");
        }
        if (r.description() != null && r.description().trim().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La descripción no puede superar 255 caracteres");
        }
        s.setName(r.name().trim());
        s.setPort(r.port());
        s.setDescription(r.description() == null || r.description().isBlank() ? null : r.description().trim());
        if (r.status() != null) {
            if (!"online".equals(r.status()) && !"offline".equals(r.status())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado debe ser 'online' u 'offline'");
            }
            s.setStatus("online".equals(r.status()));
        }
    }
}
