package edu.eci.arsw.blueprints;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración para BlueprintsAPIController.
 * Usa MockMvc + perfil por defecto (persistencia en memoria).
 */
@SpringBootTest
@AutoConfigureMockMvc
class BlueprintsAPIControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String BASE = "/api/v1/blueprints";

    // ── GET /api/v1/blueprints ────────────────────────────────────────────────

    @Test
    void getAll_returns200WithApiResponse() throws Exception {
        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("execute ok"))
                .andExpect(jsonPath("$.data").isArray());
    }

    // ── GET /api/v1/blueprints/{author} ───────────────────────────────────────

    @Test
    void byAuthor_existingAuthor_returns200() throws Exception {
        mockMvc.perform(get(BASE + "/john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void byAuthor_unknownAuthor_returns404() throws Exception {
        mockMvc.perform(get(BASE + "/nobody"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    // ── GET /api/v1/blueprints/{author}/{name} ────────────────────────────────

    @Test
    void byAuthorAndName_existing_returns200() throws Exception {
        mockMvc.perform(get(BASE + "/john/house"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.author").value("john"))
                .andExpect(jsonPath("$.data.name").value("house"));
    }

    @Test
    void byAuthorAndName_notFound_returns404() throws Exception {
        mockMvc.perform(get(BASE + "/john/unknown"))
                .andExpect(status().isNotFound());
    }

    // ── POST /api/v1/blueprints ───────────────────────────────────────────────

    @Test
    void add_newBlueprint_returns201() throws Exception {
        String body = """
                {"author":"test","name":"myplan","points":[{"x":1,"y":2}]}
                """;
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(201));
    }

    @Test
    void add_missingAuthor_returns400() throws Exception {
        String body = """
                {"name":"myplan","points":[{"x":1,"y":2}]}
                """;
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void add_duplicate_returns409() throws Exception {
        String body = """
                {"author":"john","name":"house","points":[{"x":1,"y":1}]}
                """;
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409));
    }

    // ── PUT /api/v1/blueprints/{author}/{bpname}/points ───────────────────────

    @Test
    void addPoint_existing_returns202() throws Exception {
        mockMvc.perform(put(BASE + "/john/house/points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"x\":99,\"y\":99}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.code").value(202));
    }

    @Test
    void addPoint_notFound_returns404() throws Exception {
        mockMvc.perform(put(BASE + "/nobody/nothing/points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"x\":1,\"y\":1}"))
                .andExpect(status().isNotFound());
    }
}
