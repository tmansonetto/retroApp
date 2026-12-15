package com.tmansonetto.retroapp;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de "saúde" da aplicação.
 *
 * <p>Para que serve: garante que o endpoint {@code /actuator/health}, fornecido pelo Spring Boot Actuator,
 * responde 200 com {@code {"status": "UP"}}. Esse endpoint é o que ferramentas de monitoramento e
 * orquestradores (Docker, Kubernetes...) consultam para saber se a aplicação está no ar. O Actuator também
 * verifica a conexão com o banco, então o teste falha se o PostgreSQL estiver inacessível.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>{@link SpringBootTest} sobe o contexto completo da aplicação ({@link RetroappApplication});</li>
 *   <li>{@link AutoConfigureMockMvc} disponibiliza o {@link MockMvc}, que simula requisições HTTP
 *       sem abrir uma porta de rede de verdade.</li>
 * </ul></p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class HealthCheckTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void checkHttp200() throws Exception {
        // perform() executa a requisição; andExpect() verifica status e conteúdo do JSON.
        // jsonPath("$.status"): "$" é a raiz do JSON e ".status" o campo dentro dela.
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}