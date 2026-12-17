package com.tmansonetto.retroapp.retrospectiva;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da camada de persistência dos cartões ({@link CartaoRepository} + entidade {@link Cartao}).
 *
 * <p>Para que serve: confirma que um cartão é gravado ligado à coluna e ao participante certos, e que
 * as duas relações {@code LAZY} são carregadas corretamente ao ler o cartão de volta do banco.</p>
 *
 * <p>Usa a mesma configuração do {@code ColunaRepositoryTests}: {@link DataJpaTest} (só a parte de
 * JPA, com rollback ao fim de cada teste) e {@link AutoConfigureTestDatabase} com {@code Replace.NONE}
 * (PostgreSQL real, com as migrations do Flyway aplicadas).</p>
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class CartaoRepositoryTests {

    // Necessários para montar a cadeia de chaves estrangeiras do cartão:
    // retrospectiva → coluna e retrospectiva → participante.
    @Autowired
    private RetrospectivaRepository retrospectivaRepository;

    @Autowired
    private ColunaRepository colunaRepository;

    @Autowired
    private CartaoRepository cartaoRepository;

    @Autowired
    private ParticipanteRepository participanteRepository;

    // TestEntityManager: usado para forçar a ida ao banco (flush) e limpar o cache do Hibernate (clear).
    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void salvarCartaoComParticipanteEColuna() {
        Retrospectiva retrospectiva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste"));
        Coluna coluna = colunaRepository.save(new Coluna(retrospectiva, "Ações", 3));
        Participante participante = participanteRepository.save(new Participante(retrospectiva, "Zezinho"));

        Cartao salvo = cartaoRepository.save(new Cartao(coluna, participante, "teste cartão"));

        testEntityManager.flush();//envia para o banco o que está pendente
        testEntityManager.clear();//esvazia a memória do hibernate

        // Depois do clear(), o cartão vem do banco (e não da memória). Ler getColuna() e getParticipante()
        // dispara as consultas LAZY, o que prova que as chaves estrangeiras foram gravadas corretamente.
        Cartao cartao = cartaoRepository.findById(salvo.getId()).orElseThrow();

        assertThat(cartao.getTexto()).isEqualTo(salvo.getTexto());
        assertThat(cartao.getDataCriacao()).isNotNull();
        assertThat(cartao.getColuna().getTitulo()).isEqualTo(coluna.getTitulo());
        assertThat(cartao.getParticipante().getApelido()).isEqualTo(participante.getApelido());
        assertThat(cartao.getParticipante().getIdentificadorSecreto()).isEqualTo(participante.getIdentificadorSecreto());

    }

    // Monta uma retrospectiva com as configurações padrão (3 votos, cartões ocultos, sem votação).
    private Retrospectiva novaRetrospectiva(String titulo, String descricao) {
        return new Retrospectiva(titulo, descricao, 3, true, false, false);
    }
}
