package upiicsa.dev.loginservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Sujeto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Sujeto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_Sujeto")
	private Integer idSujeto;

	@Column(name = "Nombre", nullable = false, length = 100)
	private String nombre;

	@Column(name = "Apellido_Paterno", nullable = false, length = 100)
	private String apellidoPaterno;

	@Column(name = "Apellido_Materno", length = 100)
	private String apellidoMaterno;

	@Column(name = "CURP", unique = true, length = 18)
	private String curp;

	@Column(name = "Fecha_Nacimiento")
	private LocalDate fechaNacimiento;

	@Column(name = "Genero", length = 1)
	private String genero;

	@Column(name = "ID_Estatus")
	private Integer idEstatus;

	@Column(name = "Creado_Por", length = 100)
	private String creadoPor;

	@Column(name = "Fecha_Creacion")
	private LocalDateTime fechaCreacion;

	@Column(name = "Modificado_Por", length = 100)
	private String modificadoPor;

	@Column(name = "Fecha_Modificacion")
	private LocalDateTime fechaModificacion;
}
