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

@SpringBootTest
@AutoConfigureMockMvc
@Transactional

public class CartaoControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RetrospectivaRepository retrospectivaRepository;

    @Autowired
    private ColunaRepository colunaRepository;

    @Autowired
    private ParticipanteRepository participanteRepository;


    @Test
    void criarCartaoSemTokenCriaParticipanteERetornar201() throws Exception {
        Retrospectiva retrospectiva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste 01"));
        Coluna coluna = colunaRepository.save(new Coluna(retrospectiva, "Ações", 3));

        String json = """
                {"colunaId": %d, "texto": "Entregamos no prazo", "apelido": "Zezinho"}
                """.formatted(coluna.getId());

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

        mockMvc.perform(post("/acesso/{codigoAcesso}/cartoes", retrospectiva.getCodigoAcesso())
                        .header("X-Participante-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(segundoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.texto").value("Segundo cartão"))
                .andExpect(jsonPath("$.tokenParticipante").value(token));

    }

    @Test
    void criarCartaoComCodigoInexistenteRetornar404() throws Exception {
        String json = """
                {"colunaId": 1, "texto": "Cartão qualquer"}
                """;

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
        Coluna coluna = colunaRepository.save(new Coluna(retrospectiva2, "Ações", 3));

        String json = """
                {"colunaId": %d, "texto": "Cartão qualquer"}
                """.formatted(coluna.getId());

        mockMvc.perform(post("/acesso/{codigoAcesso}/cartoes", retrospectiva1.getCodigoAcesso())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Coluna não encontrada"));

        assertThat(participanteRepository.countByRetrospectivaId(retrospectiva1.getId())).isZero();

    }

    @Test
    void criarCartaoEmRetrospectivaEncerradaRetornar409() throws Exception {
        Retrospectiva retrospectiva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste 01"));
        Coluna coluna = colunaRepository.save(new Coluna(retrospectiva, "Ações", 3));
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

    private Retrospectiva novaRetrospectiva(String titulo, String descricao) {
        return new Retrospectiva(titulo, descricao, 3, true, false, false);
    }
}
