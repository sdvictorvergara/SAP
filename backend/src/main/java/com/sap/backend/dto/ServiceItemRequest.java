package com.sap.backend.dto;

public record ServiceItemRequest(Integer serverId, String name, Integer port, String description, String status) {
}
