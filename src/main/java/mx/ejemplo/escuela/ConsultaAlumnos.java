package mx.ejemplo.escuela;

import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ConsultaAlumnos {
    private final JdbcTemplate jdbc;

    public ConsultaAlumnos(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public PaginaAlumnos listar(int pagina, int tamano) {
        return jdbc.execute((ConnectionCallback<PaginaAlumnos>) conexion -> {
            try (var llamada = conexion.prepareCall("{call PKG_ALUMNOS.LISTAR(?, ?, ?)}")) {
                llamada.setInt(1, pagina);
                llamada.setInt(2, tamano);
                llamada.registerOutParameter(3, Types.REF_CURSOR);
                llamada.execute();
                var alumnos = new ArrayList<PaginaAlumnos.Fila>();
                long total = 0;
                try (var filas = (ResultSet) llamada.getObject(3)) {
                    while (filas.next()) {
                        total = filas.getLong("total");
                        long id = filas.getLong("id");
                        if (!filas.wasNull()) {
                            alumnos.add(new PaginaAlumnos.Fila(id, filas.getString("matricula"),
                                    filas.getString("nombre")));
                        }
                    }
                }
                return new PaginaAlumnos(alumnos, pagina, tamano, total, (total + tamano - 1) / tamano);
            }
        });
    }
}
