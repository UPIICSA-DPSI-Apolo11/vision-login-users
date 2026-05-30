package upiicsa.dev.loginservice.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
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

	/**
	 * Valida un token JWT y retorna true si es válido, false si no.
	 */
	public boolean validateToken(String token) {
		try {
			Jwts.parserBuilder()
					.setSigningKey(key)
					.build()
					.parseClaimsJws(token);
			return true;
		} catch (ExpiredJwtException | MalformedJwtException | SignatureException | IllegalArgumentException e) {
			return false;
		}
	}

	/**
	 * Extrae los claims de un token JWT válido.
	 */
	public Claims extractClaims(String token) {
		try {
			return Jwts.parserBuilder()
					.setSigningKey(key)
					.build()
					.parseClaimsJws(token)
					.getBody();
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * Extrae el ID de Sujeto del token.
	 */
	public Integer getIdSujetoFromToken(String token) {
		Claims claims = extractClaims(token);
		if (claims != null) {
			Object idSujetoObj = claims.get("idSujeto");
			if (idSujetoObj instanceof Integer) {
				return (Integer) idSujetoObj;
			}
		}
		return null;
	}

	/**
	 * Extrae el nombre del rol del token.
	 */
	public String getNombreRolFromToken(String token) {
		Claims claims = extractClaims(token);
		if (claims != null) {
			return (String) claims.get("nombreRol");
		}
		return null;
	}

	/**
	 * Extrae el rol de aplicación del token.
	 */
	public String getRolAppFromToken(String token) {
		Claims claims = extractClaims(token);
		if (claims != null) {
			return (String) claims.get("rolApp");
		}
		return null;
	}

	/**
	 * Extrae el nombre completo del token.
	 */
	public String getNombreCompletoFromToken(String token) {
		Claims claims = extractClaims(token);
		if (claims != null) {
			return (String) claims.get("nombreCompleto");
		}
		return null;
	}

	/**
	 * Extrae el username (subject) del token.
	 */
	public String getUsernameFromToken(String token) {
		Claims claims = extractClaims(token);
		if (claims != null) {
			return claims.getSubject();
		}
		return null;
	}
}
