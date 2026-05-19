package upiicsa.dev.loginservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Cat_Estatus")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CatEstatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_Estatus")
	private Integer idEstatus;

	@Column(name = "Nombre", nullable = false, length = 50)
	private String nombre;

	@Column(name = "Modulo", length = 50)
	private String modulo;

	@Column(name = "Creado_Por", length = 100)
	private String creadoPor;

	@Column(name = "Fecha_Creacion")
	private LocalDateTime fechaCreacion;

	@Column(name = "Modificado_Por", length = 100)
	private String modificadoPor;

	@Column(name = "Fecha_Modificacion")
	private LocalDateTime fechaModificacion;
}
