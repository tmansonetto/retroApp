package com.tmansonetto.retroapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicação RetroApp.
 *
 * <p>Para que serve: é a classe com o método {@code main} que o Java executa ao iniciar o programa.
 * Ela entrega o controle ao Spring Boot, que monta toda a aplicação.</p>
 *
 * <p>Como interage com as outras classes: a anotação {@link SpringBootApplication} junta três coisas:
 * <ul>
 *   <li>{@code @Configuration}: esta classe pode declarar configurações (beans);</li>
 *   <li>{@code @EnableAutoConfiguration}: o Spring Boot configura sozinho o que encontra no classpath
 *       (servidor web, JPA/Hibernate, Flyway, conexão com o PostgreSQL, Actuator...);</li>
 *   <li>{@code @ComponentScan}: o Spring procura classes anotadas ({@code @RestController}, {@code @Service},
 *       {@code @RestControllerAdvice}...) neste pacote ({@code com.tmansonetto.retroapp}) e nos subpacotes.</li>
 * </ul>
 * Por isso {@code RetrospectivaController}, {@code RetrospectivaService}, {@code GlobalExceptionHandler} etc.
 * são criados e ligados entre si automaticamente, sem que ninguém precise dar {@code new} neles.</p>
 */
@SpringBootApplication
public class RetroappApplication {

	public static void main(String[] args) {
		// Sobe o contexto do Spring (cria os beans, roda as migrations do Flyway,
		// valida as entidades contra o banco e inicia o servidor HTTP embutido).
		SpringApplication.run(RetroappApplication.class, args);
	}

}
