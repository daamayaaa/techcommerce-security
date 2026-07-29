package co.edu.uniminuto.techcommerce.functional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Casos de prueba funcionales (CP-F01 a CP-F05).
 * Documentados tambien en el informe del proyecto integrador.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProductoFunctionalTests {

    @Autowired
    private MockMvc mockMvc;

    // CP-F01: creacion de producto con datos validos -> 201 Created
    @Test
    @WithMockUser(roles = "ADMIN")
    void cp_f01_crearProductoValido() throws Exception {
        String json = "{\"nombre\":\"Teclado mecanico\",\"precio\":150000,\"stock\":10,\"categoria\":\"Perifericos\"}";
        mockMvc.perform(post("/api/productos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Teclado mecanico"));
    }

    // CP-F02: creacion con precio negativo -> 400 Bad Request (regla de negocio/seguridad)
    @Test
    @WithMockUser(roles = "ADMIN")
    void cp_f02_crearProductoPrecioNegativo() throws Exception {
        String json = "{\"nombre\":\"Mouse\",\"precio\":-10,\"stock\":5,\"categoria\":\"Perifericos\"}";
        mockMvc.perform(post("/api/productos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    // CP-F03: consulta de producto inexistente -> 404 Not Found
    @Test
    void cp_f03_consultarProductoInexistente() throws Exception {
        mockMvc.perform(get("/api/productos/999999"))
                .andExpect(status().isNotFound());
    }

    // CP-F04: actualizacion de producto existente -> 200 OK
    @Test
    @WithMockUser(roles = "ADMIN")
    void cp_f04_actualizarProductoExistente() throws Exception {
        String crear = "{\"nombre\":\"Monitor\",\"precio\":800000,\"stock\":3,\"categoria\":\"Pantallas\"}";
        String respuesta = mockMvc.perform(post("/api/productos")
                        .contentType("application/json")
                        .content(crear))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = extraerId(respuesta);

        String actualizar = "{\"nombre\":\"Monitor 27 pulgadas\",\"precio\":900000,\"stock\":2,\"categoria\":\"Pantallas\"}";
        mockMvc.perform(put("/api/productos/" + id)
                        .contentType("application/json")
                        .content(actualizar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Monitor 27 pulgadas"));
    }

    // CP-F05: eliminacion de producto y verificacion de que ya no existe -> 204 y luego 404
    @Test
    @WithMockUser(roles = "ADMIN")
    void cp_f05_eliminarProducto() throws Exception {
        String crear = "{\"nombre\":\"Mousepad\",\"precio\":30000,\"stock\":20,\"categoria\":\"Accesorios\"}";
        String respuesta = mockMvc.perform(post("/api/productos")
                        .contentType("application/json")
                        .content(crear))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = extraerId(respuesta);

        mockMvc.perform(delete("/api/productos/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/productos/" + id))
                .andExpect(status().isNotFound());
    }

    private Long extraerId(String json) {
        String marcador = "\"id\":";
        int inicio = json.indexOf(marcador) + marcador.length();
        int fin = json.indexOf(",", inicio);
        return Long.parseLong(json.substring(inicio, fin).trim());
    }
}
