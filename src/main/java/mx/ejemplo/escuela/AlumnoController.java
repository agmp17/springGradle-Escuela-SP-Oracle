package mx.ejemplo.escuela;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alumnos")
public class AlumnoController {
    public record Alta(@NotBlank @Pattern(regexp = "[a-zA-Z0-9-]{1,20}") String matricula,
                       @NotBlank @Size(max = 100) String nombre) {}

    public record Cambio(@NotBlank @Size(max = 100) String nombre) {}

    public record Creado(long id) {}

    private final AlumnoService servicio;

    public AlumnoController(AlumnoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public PaginaAlumnos listar(@RequestParam(defaultValue = "0") @Min(0) int pagina,
                               @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamano) {
        return servicio.listar(pagina, tamano);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Creado insertar(@Valid @RequestBody Alta alta) {
        return new Creado(servicio.insertar(alta.matricula(), alta.nombre()));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void actualizar(@PathVariable @Positive long id, @Valid @RequestBody Cambio cambio) {
        servicio.actualizar(id, cambio.nombre());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable @Positive long id) { servicio.desactivar(id); }
}
