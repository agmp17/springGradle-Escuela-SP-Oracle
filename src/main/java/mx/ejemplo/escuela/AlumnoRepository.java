package mx.ejemplo.escuela;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {

    @Procedure(procedureName = "PKG_ALUMNOS.INSERTAR", outputParameterName = "P_ID")
    Long insertar(@Param("P_MATRICULA") String matricula, @Param("P_NOMBRE") String nombre);

    @Procedure(procedureName = "PKG_ALUMNOS.ACTUALIZAR", outputParameterName = "P_FILAS")
    Integer actualizar(@Param("P_ID") Long id, @Param("P_NOMBRE") String nombre);

    @Procedure(procedureName = "PKG_ALUMNOS.DESACTIVAR", outputParameterName = "P_FILAS")
    Integer desactivar(@Param("P_ID") Long id);

    Page<PaginaAlumnos.Fila> findByActivo(Integer activo, Pageable pageable);
}
