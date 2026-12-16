package com.tmansonetto.retroapp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Teste de "fumaça" (smoke test) gerado pelo Spring Initializr.
 *
 * <p>Para que serve: verifica que o contexto do Spring sobe sem erros. Parece vazio, mas
 * {@link SpringBootTest} inicia a aplicação inteira antes do teste. Se qualquer coisa falhar na
 * inicialização, o teste quebra. Exemplos: um bean que não pode ser injetado, uma migration do Flyway
 * com erro, ou uma entidade ({@code Retrospectiva}, {@code Coluna}) divergindo da sua tabela (por causa do
 * {@code ddl-auto=validate}).</p>
 */
@SpringBootTest
class RetroappApplicationTests {

	@Test
	void contextLoads() {
		// Intencionalmente vazio: o sucesso é o contexto ter carregado.
	}

}
