package cl.mesapyme.configuracion;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;
@RestController @RequestMapping("/api/politicas")
class Politicas {
 private final JdbcTemplate db;
 Politicas(JdbcTemplate db){this.db=db;}
 @GetMapping List<Map<String,Object>> listar(){
  return Filas.leer(db,"select id,prioridad,horas,version,creada_en from politica_plazo order by version");
 }
 record Cambio(String prioridad,int horas){}
 @PostMapping void cambiar(@RequestBody Cambio c,@RequestHeader("X-Sub") String sub){
  if(c.horas()<1||c.horas()>720||!List.of("BAJA","MEDIA","ALTA","CRITICA").contains(c.prioridad())) throw new ResponseStatusException(BAD_REQUEST);
  db.update("insert into politica_plazo(prioridad,horas,version,autor_sub) select ?,?,coalesce(max(version),0)+1,? from politica_plazo where prioridad=?",c.prioridad(),c.horas(),sub,c.prioridad());
 }
}
