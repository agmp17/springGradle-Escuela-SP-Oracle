package mx.ejemplo.escuela;

import jakarta.persistence.*;

@Entity
@Table(name = "ALUMNOS")
public class Alumno {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String matricula;
    private String nombre;
    private Integer activo;
}
