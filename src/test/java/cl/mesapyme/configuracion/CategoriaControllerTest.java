package cl.mesapyme.configuracion;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc(addFilters=false)
class CategoriaControllerTest {
    @Autowired MockMvc mvc;
    @Test void crearEditarDesactivarYValidar() throws Exception {
        String result = mvc.perform(post("/api/categorias").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Redes\",\"descripcion\":\"Conectividad\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.activa").value(true)).andReturn().getResponse().getContentAsString();
        long id = new com.fasterxml.jackson.databind.ObjectMapper().readTree(result).get("id").asLong();
        mvc.perform(put("/api/categorias/" + id).contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Redes internas\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.version").value(2));
        mvc.perform(patch("/api/categorias/" + id + "/desactivar")).andExpect(status().isOk()).andExpect(jsonPath("$.activa").value(false));
        mvc.perform(get("/api/categorias/" + id)).andExpect(jsonPath("$.nombre").value("Redes internas"));
        mvc.perform(post("/api/categorias").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"  \"}")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/categorias").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"accesos\"}")).andExpect(status().isConflict());
    }
}
