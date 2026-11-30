package mx.ejemplo.escuela;

import java.util.List;

public record PaginaAlumnos(List<Fila> contenido, int pagina, int tamano, long total, long totalPaginas) {
    public record Fila(long id, String matricula, String nombre) {}
}
