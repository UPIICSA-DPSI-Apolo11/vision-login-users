package upiicsa.dev.loginservice.dto;

public record LoginCommand(String username, String password, String rolSolicitado) {
}
