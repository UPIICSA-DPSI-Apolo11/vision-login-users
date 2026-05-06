package com.clinica.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Credenciales")
public class Credenciales {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_Credencial")
	private Integer idCredencial;

	@Column(name = "ID_Sujeto", unique = true)
	private Integer idSujeto;

	@Column(name = "Username", nullable = false, unique = true, length = 50)
	private String username;

	@Column(name = "Password_Hash", nullable = false)
	private String passwordHash;

	@Column(name = "Salt", nullable = false, length = 100)
	private String salt;

	@Column(name = "Creado_Por", length = 100)
	private String creadoPor;

	@Column(name = "Fecha_Creacion")
	private LocalDateTime fechaCreacion;

	@Column(name = "Modificado_Por", length = 100)
	private String modificadoPor;

	@Column(name = "Fecha_Modificacion")
	private LocalDateTime fechaModificacion;

	// Getters y Setters
	public Integer getIdCredencial() { return idCredencial; }
	public void setIdCredencial(Integer idCredencial) { this.idCredencial = idCredencial; }

	public Integer getIdSujeto() { return idSujeto; }
	public void setIdSujeto(Integer idSujeto) { this.idSujeto = idSujeto; }

	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }

	public String getPasswordHash() { return passwordHash; }
	public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

	public String getSalt() { return salt; }
	public void setSalt(String salt) { this.salt = salt; }

	public String getCreadoPor() { return creadoPor; }
	public void setCreadoPor(String creadoPor) { this.creadoPor = creadoPor; }

	public LocalDateTime getFechaCreacion() { return fechaCreacion; }
	public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

	public String getModificadoPor() { return modificadoPor; }
	public void setModificadoPor(String modificadoPor) { this.modificadoPor = modificadoPor; }

	public LocalDateTime getFechaModificacion() { return fechaModificacion; }
	public void setFechaModificacion(LocalDateTime fechaModificacion) { this.fechaModificacion = fechaModificacion; }
}
