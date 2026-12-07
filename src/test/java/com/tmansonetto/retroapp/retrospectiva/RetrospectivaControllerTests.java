package com.tmansonetto.retroapp.retrospectiva;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RetrospectivaControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void criarRetrospectivaERetornar201() throws Exception {
        String json = """
                {"titulo": "Retrospectiva01", "descricao": "Vamos encerrar a sprint!"}
                """;

        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/retrospectivas/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Retrospectiva01"))
                .andExpect(jsonPath("$.descricao").value("Vamos encerrar a sprint!"))
                .andExpect(jsonPath("$.status").value("ABERTA"));
    }

    @Test
    void retornar400QuandoTituloEmBranco() throws Exception {
        String json = """
                {"titulo": "", "descricao": "Vamos encerrar a sprint!"}
                """;
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.titulo").value("O título da retrospectiva é obrigatório"));
    }

    @Test
    void retornar400QuandoTituloAusente() throws Exception {
        String json = """
                {"descricao": "Vamos encerrar a sprint!"}
                """;
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.titulo").value("O título da retrospectiva é obrigatório"));
    }

    @Test
    void retornar400TamanhoTituloExcedeLimite() throws Exception {
        String tituloLongo = "a".repeat(121);
        String json = """
                {"titulo": "%s", "descricao": "Vamos encerrar a sprint!"}
                """.formatted(tituloLongo);
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.titulo").value("O título deve ter no máximo 120 caracteres"));
    }

    @Test
    void retornar201TamanhoTituloNaoExcedeLimite() throws Exception {
        String tituloAceito = "a".repeat(120);
        String json = """
                {"titulo": "%s", "descricao": "Vamos encerrar a sprint!"}
                """.formatted(tituloAceito);
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value(tituloAceito));
    }

    @Test
    void retornar400TamanhoDescricaoExcedeLimite() throws Exception {
        String descricaoLonga = "a".repeat(501);
        String json = """
                {"titulo": "Sprint01", "descricao": "%s"}
                """.formatted(descricaoLonga);
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.descricao").value("A descrição deve ter no máximo 500 caracteres"));
    }

    @Test
    void retornar201TamanhoDescricaoNaoExcedeLimite() throws Exception {
        String descricaoAceito = "a".repeat(500);
        String json = """
                {"titulo": "Sprint01", "descricao": "%s"}
                """.formatted(descricaoAceito);
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Sprint01"))
                .andExpect(jsonPath("$.descricao").value(descricaoAceito));
    }

    @Test
    void retornar201DescricaoVazia() throws Exception {

        String json = """
                {"titulo": "Sprint01", "descricao": ""}
                """;
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.descricao").isEmpty());
    }

    @Test
    void retornar201DescricaoAusente() throws Exception {
        String json = """
                {"titulo": "Sprint01"}
                """;
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.descricao").isEmpty());
    }


}
