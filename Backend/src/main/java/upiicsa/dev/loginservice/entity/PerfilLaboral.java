package upiicsa.dev.loginservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Perfil_Laboral")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PerfilLaboral {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_Perfil")
	private Integer idPerfil;

	@Column(name = "ID_Sujeto", unique = true)
	private Integer idSujeto;

	@Column(name = "Matricula", unique = true, length = 20)
	private String matricula;

	@Column(name = "ID_Rol")
	private Integer idRol;

	@Column(name = "ID_Sucursal")
	private Integer idSucursal;

	@Column(name = "Fecha_Ingreso")
	private LocalDate fechaIngreso;

	@Column(name = "Creado_Por", length = 100)
	private String creadoPor;

	@Column(name = "Fecha_Creacion")
	private LocalDateTime fechaCreacion;

	@Column(name = "Modificado_Por", length = 100)
	private String modificadoPor;

	@Column(name = "Fecha_Modificacion")
	private LocalDateTime fechaModificacion;
}
