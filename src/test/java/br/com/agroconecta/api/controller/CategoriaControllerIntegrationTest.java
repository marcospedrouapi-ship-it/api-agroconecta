package br.com.agroconecta.api.controller;

import br.com.agroconecta.api.repository.CategoriaRepository;
import br.com.agroconecta.api.repository.ConteudoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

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
class CategoriaControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ConteudoRepository conteudoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private CommandLineRunner inicializadorCategorias;

    @BeforeEach
    void limparDados() {
        conteudoRepository.deleteAll();
        categoriaRepository.deleteAll();
    }

    @Test
    void deveCriarCategoriaERecuperaLaNaListagem() throws Exception {
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Solo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Solo"));

        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("Solo"));
    }

    @Test
    void deveAtualizarEExcluirCategoria() throws Exception {
        String categoriaId = criarCategoria("Cultivo");

        mockMvc.perform(put("/api/categorias/{id}", categoriaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Plantio\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Plantio"));

        mockMvc.perform(delete("/api/categorias/{id}", categoriaId))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void naoDeveExcluirCategoriaVinculadaAUmaPublicacao() throws Exception {
        String categoriaId = criarCategoria("Pecuária");
        mockMvc.perform(post("/api/conteudos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Manejo\",\"descricao\":\"Boas práticas\","
                                + "\"categoria\":{\"id\":" + categoriaId + "}}"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/categorias/{id}", categoriaId))
                .andExpect(status().isConflict());
    }

    @Test
    void deveInicializarCategoriasPadraoQuandoBancoEstaVazio() throws Exception {
        inicializadorCategorias.run();
        inicializadorCategorias.run();

        org.junit.jupiter.api.Assertions.assertEquals(5, categoriaRepository.count());
    }

    private String criarCategoria(String nome) throws Exception {
        var resultado = mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"" + nome + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return com.jayway.jsonpath.JsonPath.read(
                resultado.getResponse().getContentAsString(), "$.id").toString();
    }
}
