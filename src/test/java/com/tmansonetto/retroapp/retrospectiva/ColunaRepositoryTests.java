package com.tmansonetto.retroapp.retrospectiva;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da camada de persistência das colunas ({@link ColunaRepository} + entidade {@link Coluna}).
 *
 * <p>Para que serve: confirma que as colunas são gravadas ligadas à retrospectiva certa e que o
 * <i>query method</i> {@code findByRetrospectivaIdOrderByOrdem} devolve as colunas na ordem do quadro.</p>
 *
 * <p>Usa a mesma configuração do {@code RetrospectivaRepositoryTests}: {@link DataJpaTest} (só a parte de
 * JPA, com rollback ao fim de cada teste) e {@link AutoConfigureTestDatabase} com {@code Replace.NONE}
 * (PostgreSQL real, com as migrations do Flyway aplicadas).</p>
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ColunaRepositoryTests {

    // Necessário para criar a retrospectiva "dona" das colunas (chave estrangeira).
    @Autowired
    private RetrospectivaRepository retrospectivaRepository;

    @Autowired
    private ColunaRepository colunaRepository;

    // TestEntityManager: versão para testes do EntityManager, oferecida pelo @DataJpaTest.
    // Aqui serve para forçar a ida ao banco (flush) e limpar o cache do Hibernate (clear).
    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void buscarColunasDaRetrospectivaEmOrdem() {
        Retrospectiva retrospectiva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste"));
        // As colunas são salvas fora de ordem de propósito: o teste prova que quem ordena é a consulta
        // (ORDER BY ordem), e não a ordem de inserção.
        colunaRepository.save(new Coluna(retrospectiva, "Ações", 3));
        colunaRepository.save(new Coluna(retrospectiva, "O que foi bem", 1));
        colunaRepository.save(new Coluna(retrospectiva, "O que pode melhorar", 2));

        testEntityManager.flush();//envia para o banco o que está pendente
        testEntityManager.clear();//esvazia a memória do hibernate

        List<Coluna> colunas = colunaRepository.findByRetrospectivaIdOrderByOrdem(retrospectiva.getId());

        assertThat(colunas).hasSize(3);
        assertThat(colunas).extracting(Coluna::getTitulo).containsExactly("O que foi bem", "O que pode melhorar", "Ações");

    }

    @Test
    void buscarColunasDeRetrospectivaSemColunasRetornaListaVazia() {
        Retrospectiva retrospectiva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste"));
        // Salvar pelo repositório não cria colunas: isso é papel do RetrospectivaService.
        // Por isso a consulta deve devolver uma lista vazia (e não null).
        List<Coluna> colunas = colunaRepository.findByRetrospectivaIdOrderByOrdem(retrospectiva.getId());
        assertThat(colunas).isEmpty();
    }

    // Monta uma retrospectiva com as configurações padrão (3 votos, cartões ocultos, sem votação).
    private Retrospectiva novaRetrospectiva(String titulo, String descricao) {
        return new Retrospectiva(titulo, descricao, 3, true, false, false);
    }
}
