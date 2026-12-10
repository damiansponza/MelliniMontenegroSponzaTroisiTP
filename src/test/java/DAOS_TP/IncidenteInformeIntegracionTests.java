package DAOS_TP;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class IncidenteInformeIntegracionTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void recorridoCompletoIncidenteYResolucion_transicionaAResueltoYRechazaDuplicado() throws Exception {
        // 1. Crear incidente (POST /incidentes -> 201 Created, estado ABIERTO)
        String nuevoIncidenteJson = """
                {
                  "numeroContrato": 1001,
                  "titulo": "Pérdida en cañería del baño",
                  "descripcion": "Filtración bajo el lavatorio principal",
                  "categoria": "PLOMERIA",
                  "prioridad": "ALTA"
                }
                """;

        MvcResult creacionResult = mockMvc.perform(post("/incidentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(nuevoIncidenteJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ABIERTO"))
                .andReturn();

        JsonNode incidenteCreado = objectMapper.readTree(creacionResult.getResponse().getContentAsString());
        long incidenteId = incidenteCreado.get("id").asLong();

        // 2. Pasar incidente a EN_PROCESO (PATCH /incidentes/{id}/estado -> 200 OK)
        String cambioEstadoJson = """
                {
                  "estado": "EN_PROCESO",
                  "observacion": "Técnico asignado"
                }
                """;

        mockMvc.perform(patch("/incidentes/{id}/estado", incidenteId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(cambioEstadoJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_PROCESO"));

        // 3. Registrar informe de resolución (POST /informes-resolucion -> 201 Created)
        String informeJson = """
                {
                  "incidenteId": %d,
                  "trabajoRealizado": "Reemplazo de codo PVC y sellado",
                  "costo": 35000,
                  "observaciones": "Sin pérdidas en prueba de presión",
                  "responsable": "Carlos Gómez - Plomería Integral"
                }
                """.formatted(incidenteId);

        mockMvc.perform(post("/informes-resolucion")
                .contentType(MediaType.APPLICATION_JSON)
                .content(informeJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.incidenteId").value(incidenteId));

        // 4. Confirmar transición automática a RESUELTO (GET /incidentes/{id} -> 200 OK)
        mockMvc.perform(get("/incidentes/{id}", incidenteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RESUELTO"));

        // 5. Prueba negativa: intentar resolver de nuevo debe devolver 409 Conflict
        mockMvc.perform(post("/informes-resolucion")
                .contentType(MediaType.APPLICATION_JSON)
                .content(informeJson))
                .andExpect(status().isConflict());
    }
}

