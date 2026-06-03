package upiicsa.dev.loginservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Estado_Usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadoUsuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_Estado_Usuario")
	private Integer idEstadoUsuario;

	@Column(name = "ID_Sujeto", nullable = false)
	private Integer idSujeto;

	@Column(name = "Estado", nullable = false, length = 20)
	private String estado; // DISPONIBLE, OCUPADO, INACTIVO

	@Column(name = "Fecha_Actualizacion")
	private LocalDateTime fechaActualizacion;

	// Constructor para crear rápidamente
	public EstadoUsuario(Integer idSujeto, String estado) {
		this.idSujeto = idSujeto;
		this.estado = estado;
		this.fechaActualizacion = LocalDateTime.now();
	}
}
