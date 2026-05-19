package upiicsa.dev.loginservice.dto;

import org.springframework.http.HttpStatus;

public final class LoginAttemptResult {

	private final boolean success;
	private final LoginResponseDto response;
	private final LoginErrorDto error;
	private final HttpStatus httpStatus;

	private LoginAttemptResult(boolean success, LoginResponseDto response, LoginErrorDto error, HttpStatus httpStatus) {
		this.success = success;
		this.response = response;
		this.error = error;
		this.httpStatus = httpStatus;
	}

	public static LoginAttemptResult ok(LoginResponseDto response) {
		return new LoginAttemptResult(true, response, null, HttpStatus.OK);
	}

	public static LoginAttemptResult fail(HttpStatus status, String codigo, String mensaje) {
		return new LoginAttemptResult(false, null, new LoginErrorDto(codigo, mensaje), status);
	}

	public boolean isSuccess() {
		return success;
	}

	public LoginResponseDto getResponse() {
		return response;
	}

	public LoginErrorDto getError() {
		return error;
	}

	public HttpStatus getHttpStatus() {
		return httpStatus;
	}
}
