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

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração da API HTTP de retrospectivas.
 *
 * <p>Para que serve: verifica o comportamento das rotas de ponta a ponta, do jeito que um cliente as
 * enxergaria. Cobre status HTTP, cabeçalhos, campos do JSON e mensagens de erro. Uma requisição passa por
 * todas as camadas reais: {@link RetrospectivaController}/{@link AcessoController} →
 * {@link RetrospectivaService} → {@link RetrospectivaRepository}/{@link ColunaRepository} → PostgreSQL, além do
 * {@code GlobalExceptionHandler} nos casos de erro.</p>
 *
 * <ul>
 *   <li>{@link SpringBootTest}: sobe a aplicação completa, com o banco real configurado em application.properties;</li>
 *   <li>{@link AutoConfigureMockMvc}: fornece o {@link MockMvc} para simular requisições HTTP;</li>
 *   <li>{@link Transactional} na classe: cada teste roda em uma transação desfeita (rollback) no final,
 *       então os dados criados em um teste não "vazam" para os outros nem ficam no banco.</li>
 * </ul>
 *
 * <p>Padrão usado nos testes: <b>Arrange</b> (preparar dados, às vezes salvando direto pelo repositório),
 * <b>Act</b> ({@code mockMvc.perform(...)}) e <b>Assert</b> ({@code andExpect(...)}).</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RetrospectivaControllerTests {

    @Autowired
    private MockMvc mockMvc;

    // Usado para preparar o cenário (inserir/limpar dados) sem passar pela API.
    @Autowired
    private RetrospectivaRepository retrospectivaRepository;

    // Usado para conferir as colunas criadas, já que elas ainda não aparecem no JSON de resposta.
    @Autowired
    private ColunaRepository colunaRepository;

    // ---------- POST /retrospectivas: criação ----------

    @Test
    void criarRetrospectivaERetornar201() throws Exception {
        // Text block (""" ... """): string de várias linhas, prática para escrever JSON.
        String json = """
                {"titulo": "Retrospectiva01", "descricao": "Vamos encerrar a sprint!"}
                """;

        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                // O controller monta o cabeçalho Location com a URL do recurso criado.
                .andExpect(header().string("Location", containsString("/retrospectivas/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Retrospectiva01"))
                .andExpect(jsonPath("$.descricao").value("Vamos encerrar a sprint!"))
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andExpect(jsonPath("$.codigoAcesso").isNotEmpty());
    }

    // ---------- POST /retrospectivas: configurações (valores padrão e regras) ----------

    @Test
    void criarRetrospectivaAplicaConfiguracoesPadrao() throws Exception {
        // Só o título: todas as configurações devem receber os valores padrão do RetrospectivaService.
        String json = """
                {"titulo": "Sprint01"}
                """;
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maxVotosPorParticipante").value(3))
                .andExpect(jsonPath("$.cartoesOcultos").value(true))
                .andExpect(jsonPath("$.votacaoHabilitada").value(false))
                .andExpect(jsonPath("$.contagemVotosVisivel").value(false));

    }

    @Test
    void criarRetrospectivaComConfiguracoesInformadas() throws Exception {
        String json = """
                        {"titulo": "Sprint01",
                        "maxVotosPorParticipante":5,
                        "contagemVotosVisivel":true}
                """;
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maxVotosPorParticipante").value(5))
                .andExpect(jsonPath("$.cartoesOcultos").value(true))
                .andExpect(jsonPath("$.votacaoHabilitada").value(false))
                .andExpect(jsonPath("$.contagemVotosVisivel").value(true));
    }

    @Test
    void criarRetrospectivaComVotacaoHabilitadaDeixaCartoesVisiveis() throws Exception {
        String json = """
                                {"titulo": "Sprint01",
                                "votacaoHabilitada":true}
                """;
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.votacaoHabilitada").value(true))
                .andExpect(jsonPath("$.contagemVotosVisivel").value(false))
                .andExpect(jsonPath("$.cartoesOcultos").value(false))
                .andExpect(jsonPath("$.maxVotosPorParticipante").value(3));
    }

    @Test
    void criarRetrospectivaVotacaoHabilitadaIgnoraCartoesOcultos() throws Exception {
        // Pedido contraditório (votar com cartões ocultos): a votação prevalece e os cartões ficam visíveis.
        String json = """
                                    {"titulo": "Sprint01",
                                    "votacaoHabilitada":true,
                                    "cartoesOcultos":true}
                """;
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.votacaoHabilitada").value(true))
                .andExpect(jsonPath("$.cartoesOcultos").value(false))
                .andExpect(jsonPath("$.maxVotosPorParticipante").value(3))
                .andExpect(jsonPath("$.contagemVotosVisivel").value(false));
    }

    // ---------- POST /retrospectivas: modelo de colunas (ModeloColunas) ----------
    // Como as colunas não estão no JSON de resposta, os testes leem o id da resposta
    // e consultam as colunas direto pelo ColunaRepository.

    @Test
    void criarRetrospectivaSemModeloCriaColunasDoModeloPadrao() throws Exception {
        String json = """
                                        {"titulo": "Sprint01"}
                """;
        // andReturn() devolve o resultado da requisição, para ler o corpo da resposta depois.
        MvcResult resultado = mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        // JsonPath.read extrai um campo do JSON da resposta ("$.id" = campo id na raiz).
        Integer id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");

        List<Coluna> colunas = colunaRepository.findByRetrospectivaIdOrderByOrdem(id);

        assertThat(colunas).extracting(Coluna::getTitulo)
                .containsExactly("O que foi bem", "O que pode melhorar", "Ações");

    }

    @Test
    void criarRetrospectivaComModeloStartStopContinueCriaTresColunas() throws Exception {
        String json = """
                                        {"titulo": "Sprint01","modelo": "START_STOP_CONTINUE"}
                """;
        MvcResult resultado = mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        Integer id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");
        List<Coluna> colunas = colunaRepository.findByRetrospectivaIdOrderByOrdem(id);

        assertThat(colunas).extracting(Coluna::getTitulo)
                .containsExactly("Start", "Stop", "Continue");

    }

    @Test
    void criarRetrospectivaComModeloQuatroLsCriaQuatroColunas() throws Exception {
        String json = """
                                        {"titulo": "Sprint01","modelo":"QUATRO_LS"}
                """;
        MvcResult resultado = mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        Integer id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");
        List<Coluna> colunas = colunaRepository.findByRetrospectivaIdOrderByOrdem(id);

        assertThat(colunas).extracting(Coluna::getTitulo)
                .containsExactly("Liked", "Learned", "Lacked", "Longed for");

    }

    // ---------- POST /retrospectivas: corpo inválido (400) ----------

    @Test
    void retornar400QuandoModeloInexistente() throws Exception {
        // O Jackson não consegue converter "INEXISTENTE" no enum ModeloColunas:
        // HttpMessageNotReadableException, tratada pelo GlobalExceptionHandler.
        String json = """
                                            {"titulo": "Sprint01","modelo":"INEXISTENTE"}
                """;
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"));

    }

    @Test
    void retornar400QuandoMaxVotosMenorQueUm() throws Exception {
        // Aqui o JSON é válido, mas viola o @Min(1): erro de validação, com detalhe por campo em "erros".
        String json = """
                  {"titulo": "Sprint01",
                   "maxVotosPorParticipante":0}                                      
                """;
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.maxVotosPorParticipante").value("O máximo de votos por participante deve ser no mínimo 1"));
    }

    @Test
    void retornar400QuandoJsonMalformado() throws Exception {
        // Falta fechar a chave do objeto: o JSON nem chega a ser convertido no record.
        String json = """
        {"titulo": "Sprint01"
        """;
        mockMvc.perform(post("/retrospectivas")
        .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    // ---------- GET /retrospectivas/{id}: busca por id ----------

    @Test
    void buscarRetrospectivaPorIdRetornar200() throws Exception {
        Retrospectiva salva = retrospectivaRepository.save(novaRetrospectiva("Sprint2025", "Teste retornar 200"));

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

    // ---------- Validações do CriarRetrospectivaRequest (400 via GlobalExceptionHandler) ----------
    // Os testes abaixo exploram os limites: 120/121 caracteres no título e 500/501 na descrição.

    @Test
    void retornar400QuandoTituloEmBranco() throws Exception {
        String json = """
                {"titulo": "", "descricao": "Vamos encerrar a sprint!"}
                """;
        mockMvc.perform(post("/retrospectivas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                // "$.erros.titulo": campo extra que o GlobalExceptionHandler adiciona ao ProblemDetail.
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

        // Id alto o bastante para não existir; o service lança RetrospectivaNaoEncontradaException.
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

    // ---------- GET /retrospectivas: listagem resumida ----------

    @Test
    void listarRetrospectivasOrdenadasPorDataCriacaoDesc() throws Exception {
        // Limpa a tabela para o teste controlar exatamente o que existe.
        // Por causa do @Transactional, essa exclusão também é desfeita ao final do teste.
        retrospectivaRepository.deleteAll();
        Retrospectiva antiga = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Primeira"));
        Retrospectiva recente = retrospectivaRepository.save(novaRetrospectiva("Sprint02", "Segunda"));

        mockMvc.perform(get("/retrospectivas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(recente.getId()))
                .andExpect(jsonPath("$[0].titulo").value("Sprint02"))
                .andExpect(jsonPath("$[0].status").value("ABERTA"))
                .andExpect(jsonPath("$[0].dataCriacao").isNotEmpty())
                .andExpect(jsonPath("$[0].dataEncerramento").isEmpty())
                // descricao e codigoAcesso não fazem parte do RetrospectivaResumoResponse.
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

    // ---------- PATCH /retrospectivas/{id}/encerrar: encerramento ----------

    @Test
    void encerrarRetrospectivaRetornar200() throws Exception {
        Retrospectiva salva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Primeira"));

        mockMvc.perform(patch("/retrospectivas/{id}/encerrar", salva.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(salva.getId()))
                .andExpect(jsonPath("$.status").value("ENCERRADA"))
                .andExpect(jsonPath("$.dataEncerramento").isNotEmpty());

    }

    @Test
    void encerrarRetrospectivaJaEncerradaRetornar409() throws Exception {
        Retrospectiva salva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Primeira"));

        // Primeiro encerramento: funciona.
        mockMvc.perform(patch("/retrospectivas/{id}/encerrar", salva.getId()))
                .andExpect(status().isOk());

        // Segundo encerramento: Retrospectiva.encerrar() lança RetrospectivaEncerradaException -> 409.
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

    // ---------- GET /acesso/{codigoAcesso}: link dos participantes (AcessoController) ----------

    @Test
    void acessarRetrospectivaPorCodigoRetornar200() throws Exception {
        Retrospectiva salva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Primeira"));

        mockMvc.perform(get("/acesso/{codigoAcesso}", salva.getCodigoAcesso()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Sprint01"))
                .andExpect(jsonPath("$.descricao").value("Primeira"))
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andExpect(jsonPath("$.dataCriacao").isNotEmpty())
                .andExpect(jsonPath("$.dataEncerramento").isEmpty())
                // O RetrospectivaAcessoResponse não deve expor dados internos ao participante.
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

    // Monta uma retrospectiva com as configurações padrão (3 votos, cartões ocultos, sem votação).
    // Salvar direto pelo repositório não cria colunas; só o POST /retrospectivas faz isso.
    private Retrospectiva novaRetrospectiva(String titulo, String descricao) {
        return new Retrospectiva(titulo, descricao, 3, true, false, false);
    }
}
