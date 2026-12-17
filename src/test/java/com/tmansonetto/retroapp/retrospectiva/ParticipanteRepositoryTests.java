package com.tmansonetto.retroapp.retrospectiva;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da camada de persistência dos participantes ({@link ParticipanteRepository} + entidade {@link Participante}).
 *
 * <p>Para que serve: confirma que o <i>query method</i> {@code findByRetrospectivaIdAndIdentificadorSecreto}
 * encontra o participante pelo token dentro da retrospectiva certa e, principalmente, que o token de uma
 * retrospectiva não é aceito em outra.</p>
 *
 * <p>Usa a mesma configuração do {@code ColunaRepositoryTests}: {@link DataJpaTest} (só a parte de
 * JPA, com rollback ao fim de cada teste) e {@link AutoConfigureTestDatabase} com {@code Replace.NONE}
 * (PostgreSQL real, com as migrations do Flyway aplicadas).</p>
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ParticipanteRepositoryTests {

    // Necessário para criar a retrospectiva da qual o participante faz parte (chave estrangeira).
    @Autowired
    private RetrospectivaRepository retrospectivaRepository;

    // TestEntityManager: usado para forçar a ida ao banco (flush) e limpar o cache do Hibernate (clear).
    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private ParticipanteRepository participanteRepository;

    @Test
    void procurarParticipantePorRetrospectivaESegredoRetornarParticipante() {
        Retrospectiva retrospectiva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste"));
        Participante participanteSalvo = participanteRepository.save(new Participante(retrospectiva, "Zezinho"));

        testEntityManager.flush();//envia para o banco o que está pendente
        testEntityManager.clear();//esvazia a memória do hibernate

        Participante participante = participanteRepository.findByRetrospectivaIdAndIdentificadorSecreto(retrospectiva.getId(), participanteSalvo.getIdentificadorSecreto())
                .orElseThrow();

        assertThat(participante.getId()).isEqualTo(participanteSalvo.getId());
        assertThat(participante.getApelido()).isEqualTo("Zezinho");

    }

    @Test
    void procurarParticipanteComSegredoDeOutraRetrospectivaRetornarVazio() {
        Retrospectiva retrospectiva1 = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste1"));
        Retrospectiva retrospectiva2 = retrospectivaRepository.save(novaRetrospectiva("Sprint02", "Descrição Teste2"));
        // O participante é da retrospectiva1, mas a busca abaixo usa o id da retrospectiva2 com o mesmo token.
        Participante participanteSalvo = participanteRepository.save(new Participante(retrospectiva1, "Zezinho"));

        testEntityManager.flush();//envia para o banco o que está pendente
        testEntityManager.clear();//esvazia a memória do hibernate

        Optional<Participante> participante = participanteRepository.findByRetrospectivaIdAndIdentificadorSecreto(retrospectiva2.getId(), participanteSalvo.getIdentificadorSecreto());

        // Optional vazio = o token não vale fora da retrospectiva em que foi criado.
        assertThat(participante).isEmpty();

    }

    // Monta uma retrospectiva com as configurações padrão (3 votos, cartões ocultos, sem votação).
    private Retrospectiva novaRetrospectiva(String titulo, String descricao) {
        return new Retrospectiva(titulo, descricao, 3, true, false, false);
    }
}

