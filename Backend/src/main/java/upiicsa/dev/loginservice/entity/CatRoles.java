package upiicsa.dev.loginservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Cat_Roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CatRoles {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_Rol")
	private Integer idRol;

	@Column(name = "Nombre_Rol", nullable = false, unique = true, length = 50)
	private String nombreRol;

	@Column(name = "Descripcion", columnDefinition = "TEXT")
	private String descripcion;

	@Column(name = "Creado_Por", length = 100)
	private String creadoPor;

	@Column(name = "Fecha_Creacion")
	private LocalDateTime fechaCreacion;

	@Column(name = "Modificado_Por", length = 100)
	private String modificadoPor;

	@Column(name = "Fecha_Modificacion")
	private LocalDateTime fechaModificacion;
}
