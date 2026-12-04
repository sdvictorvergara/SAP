package com.sap.backend.dto;

import com.sap.backend.model.Rol;

public record RolResponse(Integer id, String name) {

    public static RolResponse from(Rol r) {
        return new RolResponse(r.getId(), r.getRolName());
    }
}