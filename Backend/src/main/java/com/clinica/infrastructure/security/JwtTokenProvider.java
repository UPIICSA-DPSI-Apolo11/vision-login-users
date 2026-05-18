package com.clinica.infrastructure.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

	private final SecretKey key;
	private final long expirationMs;

	public JwtTokenProvider(
			@Value("${sigcao.jwt.secret}") String secret,
			@Value("${sigcao.jwt.expiration-hours:8}") long expirationHours) {
		byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
		if (bytes.length < 32) {
			throw new IllegalStateException("sigcao.jwt.secret debe medir al menos 32 bytes en UTF-8 (HS256).");
		}
		this.key = Keys.hmacShaKeyFor(bytes);
		this.expirationMs = expirationHours * 3600_000L;
	}

	public String generateToken(
			String username,
			Integer idSujeto,
			String nombreRolSistema,
			String rolApp,
			String nombreCompleto) {
		return Jwts.builder()
				.setSubject(username)
				.claim("idSujeto", idSujeto)
				.claim("nombreRol", nombreRolSistema)
				.claim("rolApp", rolApp)
				.claim("nombreCompleto", nombreCompleto)
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + expirationMs))
				.signWith(key, SignatureAlgorithm.HS256)
				.compact();
	}

	public long getExpirationMs() {
		return expirationMs;
	}
}
