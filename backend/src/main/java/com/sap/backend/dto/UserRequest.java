package com.sap.backend.dto;

public record UserRequest(String name, String email, String password, Integer rolId) {
}
