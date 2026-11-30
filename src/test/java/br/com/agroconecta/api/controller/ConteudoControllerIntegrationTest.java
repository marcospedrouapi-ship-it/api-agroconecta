package br.com.agroconecta.api.controller;

import br.com.agroconecta.api.repository.CategoriaRepository;
import br.com.agroconecta.api.repository.ConteudoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConteudoControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ConteudoRepository conteudoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @BeforeEach
    void limparDados() {
        conteudoRepository.deleteAll();
        categoriaRepository.deleteAll();
    }

    @Test
    void deveExecutarCicloCrudDeConteudoComPersistencia() throws Exception {
        MvcResult categoriaResult = mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Cultivo\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String categoriaId = com.jayway.jsonpath.JsonPath.read(
                categoriaResult.getResponse().getContentAsString(), "$.id").toString();

        MvcResult conteudoResult = mockMvc.perform(post("/api/conteudos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Plantio\",\"descricao\":\"Guia inicial\","
                                + "\"categoria\":{\"id\":" + categoriaId + "}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Plantio"))
                .andReturn();
        String conteudoId = com.jayway.jsonpath.JsonPath.read(
                conteudoResult.getResponse().getContentAsString(), "$.id").toString();

        mockMvc.perform(get("/api/conteudos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/conteudos/{id}", conteudoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Guia inicial"))
                .andExpect(jsonPath("$.categoria.nome").value("Cultivo"));

        mockMvc.perform(put("/api/conteudos/{id}", conteudoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Plantio atualizado\","
                                + "\"descricao\":\"Guia revisado\","
                                + "\"categoria\":{\"id\":" + categoriaId + "}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Plantio atualizado"));
        mockMvc.perform(get("/api/conteudos/{id}", conteudoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Guia revisado"));

        mockMvc.perform(delete("/api/conteudos/{id}", conteudoId))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/conteudos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
