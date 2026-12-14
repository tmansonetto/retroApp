package com.tmansonetto.retroapp.retrospectiva;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RetrospectivaControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RetrospectivaRepository retrospectivaRepository;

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
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andExpect(jsonPath("$.codigoAcesso").isNotEmpty());
    }

    @Test
    void buscarRetrospectivaPorIdRetornar200() throws Exception {
        Retrospectiva salva = retrospectivaRepository.save(new Retrospectiva("Sprint2025", "Teste retornar 200"));

        mockMvc.perform(get("/retrospectivas/{id}", salva.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(salva.getId()))
                .andExpect(jsonPath("$.titulo").value("Sprint2025"))
                .andExpect(jsonPath("$.descricao").value("Teste retornar 200"))
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andExpect(jsonPath("$.dataCriacao").isNotEmpty())
                .andExpect(jsonPath("$.dataEncerramento").isEmpty())
                .andExpect(jsonPath("$.codigoAcesso").value(salva.getCodigoAcesso().toString()));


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
    void buscarRetrospectivaPorIdRetornar404() throws Exception {

        int idInexistente = 199999;

        mockMvc.perform(get("/retrospectivas/{id}", idInexistente))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Retrospectiva não encontrada"))
                .andExpect(jsonPath("$.detail").value("Retrospectiva não encontrada com o id " + idInexistente));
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

    @Test
    void listarRetrospectivasOrdenadasPorDataCriacaoDesc() throws Exception {
        retrospectivaRepository.deleteAll();
        Retrospectiva antiga = retrospectivaRepository.save(new Retrospectiva("Sprint01", "Primeira"));
        Retrospectiva recente = retrospectivaRepository.save(new Retrospectiva("Sprint02", "Segunda"));

        mockMvc.perform(get("/retrospectivas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(recente.getId()))
                .andExpect(jsonPath("$[0].titulo").value("Sprint02"))
                .andExpect(jsonPath("$[0].status").value("ABERTA"))
                .andExpect(jsonPath("$[0].dataCriacao").isNotEmpty())
                .andExpect(jsonPath("$[0].dataEncerramento").isEmpty())
                .andExpect(jsonPath("$[0].descricao").doesNotExist())
                .andExpect(jsonPath("$[1].id").value(antiga.getId()))
                .andExpect(jsonPath("$[1].titulo").value("Sprint01"))
                .andExpect(jsonPath("$[0].codigoAcesso").doesNotExist());
    }

    @Test
    void listarRetornaListaVaziaQuandoNaoHaRetrospectivas() throws Exception {
        retrospectivaRepository.deleteAll();

        mockMvc.perform(get("/retrospectivas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void encerrarRetrospectivaRetornar200() throws Exception {
        Retrospectiva salva = retrospectivaRepository.save(new Retrospectiva("Sprint01", "Primeira"));

        mockMvc.perform(patch("/retrospectivas/{id}/encerrar", salva.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(salva.getId()))
                .andExpect(jsonPath("$.status").value("ENCERRADA"))
                .andExpect(jsonPath("$.dataEncerramento").isNotEmpty());

    }

    @Test
    void encerrarRetrospectivaJaEncerradaRetornar409() throws Exception {
        Retrospectiva salva = retrospectivaRepository.save(new Retrospectiva("Sprint01", "Primeira"));

        mockMvc.perform(patch("/retrospectivas/{id}/encerrar", salva.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/retrospectivas/{id}/encerrar", salva.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Retrospectiva já encerrada"))
                .andExpect(jsonPath("$.detail").value("Retrospectiva já encerrada com o id " + salva.getId()));
    }

    @Test
    void encerrarRetrospectivaInexistenteRetornar404() throws Exception {
        Integer idInexistente = 9999999;
        mockMvc.perform(patch("/retrospectivas/{id}/encerrar", idInexistente))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Retrospectiva não encontrada"))
                .andExpect(jsonPath("$.detail").value("Retrospectiva não encontrada com o id " + idInexistente));
    }

    @Test
    void acessarRetrospectivaPorCodigoRetornar200() throws Exception {
        Retrospectiva salva = retrospectivaRepository.save(new Retrospectiva("Sprint01", "Primeira"));

        mockMvc.perform(get("/acesso/{codigoAcesso}", salva.getCodigoAcesso()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Sprint01"))
                .andExpect(jsonPath("$.descricao").value("Primeira"))
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andExpect(jsonPath("$.dataCriacao").isNotEmpty())
                .andExpect(jsonPath("$.dataEncerramento").isEmpty())
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.codigoAcesso").doesNotExist());

    }

    @Test
    void acessarRetrospectivaPorCodigoInexistenteRetornar404() throws Exception {
        UUID codigoInexistente = UUID.randomUUID();

        mockMvc.perform(get("/acesso/{codigoAcesso}", codigoInexistente))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Retrospectiva não encontrada"))
                .andExpect(jsonPath("$.detail").value("Retrospectiva não encontrada com o código " + codigoInexistente));
    }
}
