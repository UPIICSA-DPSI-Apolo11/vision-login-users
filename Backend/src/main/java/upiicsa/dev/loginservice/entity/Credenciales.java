package upiicsa.dev.loginservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Credenciales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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
}
