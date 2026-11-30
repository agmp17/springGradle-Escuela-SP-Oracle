package mx.ejemplo.escuela;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AlumnoService {
    private final AlumnoRepository alumnos;
    private final ConsultaAlumnos consulta;

    public AlumnoService(AlumnoRepository alumnos, ConsultaAlumnos consulta) {
        this.alumnos = alumnos;
        this.consulta = consulta;
    }

    @Transactional(readOnly = true)
    public PaginaAlumnos listar(int pagina, int tamano) {
        return consulta.listar(pagina, tamano);
    }

    @Transactional(readOnly = true)
    public PaginaAlumnos listarConJpa(int pagina, int tamano) {
        var solicitud = PageRequest.of(pagina, tamano, Sort.by("id").ascending());

        Page<PaginaAlumnos.Fila> resultado = alumnos.findByActivo(1, solicitud);

        return new PaginaAlumnos(
                resultado.getContent(),
                resultado.getNumber(),
                resultado.getSize(),
                resultado.getTotalElements(),
                resultado.getTotalPages()
        );
    }

    public long insertar(String matricula, String nombre) {
        return alumnos.insertar(matricula, nombre);
    }

    public void actualizar(long id, String nombre) {
        comprobar(alumnos.actualizar(id, nombre));
    }

    public void desactivar(long id) {
        comprobar(alumnos.desactivar(id));
    }

    /***************************************************/
    private void comprobar(int filas) {
        if (filas == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Alumno activo no encontrado");
        }
    }
}
