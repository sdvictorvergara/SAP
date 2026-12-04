package com.sap.backend.controller;

import com.sap.backend.dto.RolResponse;
import com.sap.backend.repository.RolRepository;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
public class RolController {

    private final RolRepository roles;

    public RolController(RolRepository roles) {
        this.roles = roles;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<RolResponse> list() {
        return roles.findAll().stream().map(RolResponse::from).toList();
    }
}