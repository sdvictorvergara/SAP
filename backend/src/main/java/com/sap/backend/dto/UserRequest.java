package com.sap.backend.dto;

// En el PUT, password y rolId son opcionales: si no se envian se conservan los actuales
public record UserRequest(String name, String email, String password, Integer rolId) {
}
