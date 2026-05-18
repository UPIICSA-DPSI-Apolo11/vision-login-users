package com.clinica.application.dto;

public record LoginCommand(String username, String password, String rolSolicitado) {
}
