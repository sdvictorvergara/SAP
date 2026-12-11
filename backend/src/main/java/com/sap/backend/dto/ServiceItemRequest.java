package com.sap.backend.dto;

// status: "online" | "offline" (opcional). serverId es obligatorio al crear y opcional al actualizar
public record ServiceItemRequest(Integer serverId, String name, Integer port, String description, String status) {
}
