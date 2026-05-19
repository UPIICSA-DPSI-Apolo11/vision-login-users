package upiicsa.dev.loginservice.service;

import upiicsa.dev.loginservice.dto.LoginAttemptResult;
import upiicsa.dev.loginservice.dto.LoginCommand;

public interface AuthService {
	LoginAttemptResult autenticar(LoginCommand command);
}
