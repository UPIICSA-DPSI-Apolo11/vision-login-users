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

        // Class removed as part of the patch
}
