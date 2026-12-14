package cl.mesapyme.configuracion;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {
    @org.springframework.beans.factory.annotation.Autowired
    private jakarta.servlet.http.HttpServletRequest request;
    private String actor(){return java.util.Objects.requireNonNullElse(request.getHeader("X-Sub"),"demo-local");}
    private final JdbcTemplate jdbc;
    public CategoriaController(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public record Categoria(long id, String nombre, String descripcion, boolean activa, int version) {}
    public record Entrada(String nombre, String descripcion) {}
    private Categoria buscar(long id) {
        return jdbc.query("SELECT id,nombre,descripcion,activa,version FROM categoria WHERE id=?", (rs, n) -> new Categoria(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getInt(4) == 1, rs.getInt(5)), id)
            .stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
    }
    @GetMapping public List<Categoria> listar() {
        return jdbc.query("SELECT id,nombre,descripcion,activa,version FROM categoria ORDER BY nombre", (rs,n) -> new Categoria(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getInt(4)==1,rs.getInt(5)));
    }
    @GetMapping("/{id}") public Categoria obtener(@PathVariable long id) { return buscar(id); }
    private void validar(Entrada entrada) {
        if (entrada == null || entrada.nombre() == null || entrada.nombre().isBlank() || entrada.nombre().trim().length() > 100 || (entrada.descripcion() != null && entrada.descripcion().length() > 500))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre o descripción inválidos");
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Categoria crear(@RequestBody Entrada entrada) {
        validar(entrada);
        if (jdbc.queryForObject("SELECT COUNT(*) FROM categoria WHERE LOWER(nombre)=LOWER(?)", Integer.class, entrada.nombre().trim()) > 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoría ya existe");
        jdbc.update("INSERT INTO categoria(nombre,descripcion,activa,version,autor_sub) VALUES (?,?,1,1,?)", entrada.nombre().trim(), entrada.descripcion(),actor());
        Long id = jdbc.queryForObject("SELECT id FROM categoria WHERE nombre=?", Long.class, entrada.nombre().trim());
        return buscar(id);
    }
    @PutMapping("/{id}") public Categoria editar(@PathVariable long id, @RequestBody Entrada entrada) {
        validar(entrada); buscar(id);
        if (jdbc.queryForObject("SELECT COUNT(*) FROM categoria WHERE LOWER(nombre)=LOWER(?) AND id<>?", Integer.class, entrada.nombre().trim(), id) > 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoría ya existe");
        jdbc.update("UPDATE categoria SET nombre=?,descripcion=?,autor_sub=?,version=version+1,actualizada_en=CURRENT_TIMESTAMP WHERE id=?", entrada.nombre().trim(), entrada.descripcion(), actor(), id);
        return buscar(id);
    }
    @PatchMapping("/{id}/desactivar") public Categoria desactivar(@PathVariable long id) {
        Categoria actual = buscar(id);
        if (actual.activa()) jdbc.update("UPDATE categoria SET activa=0,autor_sub=?,version=version+1,actualizada_en=CURRENT_TIMESTAMP WHERE id=?", actor(), id);
        return buscar(id);
    }

    @PatchMapping("/{id}/activar") public Categoria activar(@PathVariable long id) {
        jdbc.update("UPDATE categoria SET activa=1,autor_sub=?,version=version+1,actualizada_en=CURRENT_TIMESTAMP WHERE activa=0 AND id=?",actor(),id);
        return buscar(id);
    }
}
