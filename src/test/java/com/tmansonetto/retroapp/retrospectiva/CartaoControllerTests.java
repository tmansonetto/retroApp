package com.tmansonetto.retroapp.retrospectiva;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração da rota {@code POST /acesso/{codigoAcesso}/cartoes} (US2.2).
 *
 * <p>Para que serve: verifica a criação de cartões de ponta a ponta, como um participante faria:
 * {@link CartaoController} → {@link CartaoService} → repositórios → PostgreSQL, além do
 * {@code GlobalExceptionHandler} nos casos de erro. Cobre o participante novo (sem token), o participante
 * que volta (com token) e as recusas 404 e 409.</p>
 *
 * <p>Usa a mesma configuração do {@code RetrospectivaControllerTests}: {@link SpringBootTest} sobe a
 * aplicação inteira, {@link AutoConfigureMockMvc} simula as requisições HTTP sem abrir uma porta de rede e
 * {@link Transactional} desfaz (rollback) tudo o que cada teste gravou.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional

public class CartaoControllerTests {

    @Autowired
    private MockMvc mockMvc;

    // Usados para preparar o cenário (retrospectiva e coluna) sem passar pela API.
    @Autowired
    private RetrospectivaRepository retrospectivaRepository;

    @Autowired
    private ColunaRepository colunaRepository;

    // Usado para conferir o participante criado, já que só o token aparece no JSON de resposta.
    @Autowired
    private ParticipanteRepository participanteRepository;

    // ---------- Participante novo e participante que volta ----------

    @Test
    void criarCartaoSemTokenCriaParticipanteERetornar201() throws Exception {
        Retrospectiva retrospectiva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste 01"));
        Coluna coluna = colunaRepository.save(new Coluna(retrospectiva, "Ações", 3));

        String json = """
                {"colunaId": %d, "texto": "Entregamos no prazo", "apelido": "Zezinho"}
                """.formatted(coluna.getId());

        // Sem o cabeçalho X-Participante-Token: é a primeira ação, então o participante deve ser criado.
        MvcResult resultado = mockMvc.perform(post("/acesso/{codigoAcesso}/cartoes", retrospectiva.getCodigoAcesso())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.colunaId").value(coluna.getId()))
                .andExpect(jsonPath("$.texto").value("Entregamos no prazo"))
                .andExpect(jsonPath("$.tokenParticipante").isNotEmpty())
                .andReturn();

        String corpo = resultado.getResponse().getContentAsString();
        String token = JsonPath.read(corpo, "$.tokenParticipante");
        UUID tokenParticipante = UUID.fromString(token);

        // O token devolvido precisa levar a um participante desta retrospectiva, com o apelido enviado.
        Participante participante = participanteRepository.findByRetrospectivaIdAndIdentificadorSecreto(retrospectiva.getId(), tokenParticipante)
                .orElseThrow();

        assertThat(participante.getApelido()).isEqualTo("Zezinho");


    }

    @Test
    void criarCartaoComTokenReutilizaParticipante() throws Exception {
        Retrospectiva retrospectiva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste 01"));
        Coluna coluna = colunaRepository.save(new Coluna(retrospectiva, "Ações", 3));

        String primeiroJson = """
                {"colunaId": %d, "texto": "Primeiro cartão", "apelido": "Zezinho"}
                """.formatted(coluna.getId());

        String segundoJson = """
                {"colunaId": %d, "texto": "Segundo cartão"}
                """.formatted(coluna.getId());

        MvcResult primeira = mockMvc.perform(post("/acesso/{codigoAcesso}/cartoes", retrospectiva.getCodigoAcesso())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(primeiroJson))
                .andExpect(status().isCreated())
                .andReturn();
        String token = JsonPath.read(primeira.getResponse().getContentAsString(), "$.tokenParticipante");

        // Segunda requisição reenviando o token recebido: a resposta deve trazer o mesmo token,
        // prova de que o participante foi reaproveitado (e não criado de novo).
        mockMvc.perform(post("/acesso/{codigoAcesso}/cartoes", retrospectiva.getCodigoAcesso())
                        .header("X-Participante-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(segundoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.texto").value("Segundo cartão"))
                .andExpect(jsonPath("$.tokenParticipante").value(token));

    }

    // ---------- Recusas: 404 e 409 ----------

    @Test
    void criarCartaoComCodigoInexistenteRetornar404() throws Exception {
        // O colunaId não importa aqui: a retrospectiva é procurada antes da coluna.
        String json = """
                {"colunaId": 1, "texto": "Cartão qualquer"}
                """;

        // UUID.randomUUID(): um código que, na prática, nunca pertence a uma retrospectiva.
        mockMvc.perform(post("/acesso/{codigoAcesso}/cartoes", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Retrospectiva não encontrada"));

    }

    @Test
    void criarCartaoEmColunaDeOutraRetrospectivaRetornar404() throws Exception {
        Retrospectiva retrospectiva1 = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste 01"));
        Retrospectiva retrospectiva2 = retrospectivaRepository.save(novaRetrospectiva("Sprint02", "Descrição Teste 02"));
        // A coluna existe, mas é da retrospectiva2; a requisição usa o link da retrospectiva1.
        Coluna coluna = colunaRepository.save(new Coluna(retrospectiva2, "Ações", 3));

        String json = """
                {"colunaId": %d, "texto": "Cartão qualquer"}
                """.formatted(coluna.getId());

        mockMvc.perform(post("/acesso/{codigoAcesso}/cartoes", retrospectiva1.getCodigoAcesso())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Coluna não encontrada"));

        // A requisição recusada não pode ter deixado um participante criado no banco.
        assertThat(participanteRepository.countByRetrospectivaId(retrospectiva1.getId())).isZero();

    }

    @Test
    void criarCartaoComTokenInexistenteRetornar404() throws Exception {
        Retrospectiva retrospectiva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste 01"));
        Coluna coluna = colunaRepository.save(new Coluna(retrospectiva, "Ações", 3));


        String json = """
                {"colunaId": %d, "texto": "Cartão qualquer"}
                """.formatted(coluna.getId());

        mockMvc.perform(post("/acesso/{codigoAcesso}/cartoes", retrospectiva.getCodigoAcesso())
                        .header("X-Participante-Token", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Participante não encontrado"));

        // A requisição recusada não pode ter deixado um participante criado no banco.
        assertThat(participanteRepository.countByRetrospectivaId(retrospectiva.getId())).isZero();
    }

    @Test
    void criarCartaoEmRetrospectivaEncerradaRetornar409() throws Exception {
        Retrospectiva retrospectiva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste 01"));
        Coluna coluna = colunaRepository.save(new Coluna(retrospectiva, "Ações", 3));
        // Não precisa de save(): como o teste é @Transactional, o Hibernate grava a mudança (dirty checking)
        // antes da consulta feita pela requisição, que roda na mesma transação.
        retrospectiva.encerrar();

        String json = """
                {"colunaId": %d, "texto": "Cartão qualquer"}
                """.formatted(coluna.getId());

        mockMvc.perform(post("/acesso/{codigoAcesso}/cartoes", retrospectiva.getCodigoAcesso())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Retrospectiva já encerrada"));
    }

    @Test
    void retornar400QuandoTextoDoCartaoEmBranco() throws Exception {

        String json = """
                {"colunaId": 3, "texto": ""}
                """;

        mockMvc.perform(post("/acesso/{codigoAcesso}/cartoes", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.erros.texto").value("O texto do cartão é obrigatório"));

    }

    // Monta uma retrospectiva com as configurações padrão (3 votos, cartões ocultos, sem votação).
    private Retrospectiva novaRetrospectiva(String titulo, String descricao) {
        return new Retrospectiva(titulo, descricao, 3, true, false, false);
    }
}
