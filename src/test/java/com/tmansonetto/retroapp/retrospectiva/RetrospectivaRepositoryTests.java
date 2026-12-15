package com.tmansonetto.retroapp.retrospectiva;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da camada de persistência ({@link RetrospectivaRepository} + entidade {@link Retrospectiva}).
 *
 * <p>Para que serve: confirma que a entidade é gravada e lida corretamente no banco e que os
 * <i>query methods</i> personalizados (como {@code findByCodigoAcesso}) funcionam.</p>
 *
 * <ul>
 *   <li>{@link DataJpaTest}: sobe só a parte de JPA do Spring (entidades, repositórios, Flyway), sem
 *       controllers e services. É mais leve que o {@code @SpringBootTest}. Cada teste já roda em uma
 *       transação com rollback no final;</li>
 *   <li>{@link AutoConfigureTestDatabase} com {@code Replace.NONE}: por padrão o {@code @DataJpaTest} troca
 *       o banco por um banco em memória. Com NONE, usa o PostgreSQL real configurado, o que garante que as
 *       migrations e os tipos (UUID, TIMESTAMPTZ) se comportam como em produção.</li>
 * </ul>
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class RetrospectivaRepositoryTests {

    @Autowired
    private RetrospectivaRepository retrospectivaRepository;

    // EntityManager: a API "crua" do JPA. Aqui serve para forçar a ida ao banco (flush)
    // e limpar o cache do Hibernate (clear), para ler os dados de verdade do banco.
    @Autowired
    private EntityManager entityManager;


    @Test
    void salvarRetrospectiva() {
        Retrospectiva retrospectiva = novaRetrospectiva("Sprint01", "Descrição Teste");
        Retrospectiva savedRetrospectiva = retrospectivaRepository.save(retrospectiva);

        assertThat(savedRetrospectiva.getId()).isNotNull();

        entityManager.flush();//envia para o banco o que está pendente
        entityManager.clear();//esvazia a memória do hibernate

        // Sem o clear(), o findById devolveria o mesmo objeto da memória (cache de 1º nível)
        // e o teste não provaria que os dados foram realmente gravados no banco.
        Retrospectiva cadastrada = retrospectivaRepository.findById(savedRetrospectiva.getId()).orElseThrow();

        assertThat(cadastrada.getTitulo()).isEqualTo("Sprint01");
        assertThat(cadastrada.getDescricao()).isEqualTo("Descrição Teste");
        assertThat(cadastrada.getDataCriacao()).isNotNull();
        assertThat(cadastrada.getDataEncerramento()).isNull();
        assertThat(cadastrada.getStatus()).isEqualTo(RetrospectivaStatus.ABERTA);
    }

    @Test
    void procurarPorCodigoAcessoRetornarRetrospectiva() {
        Retrospectiva retrospectivaSalva = retrospectivaRepository.save(novaRetrospectiva("Sprint01", "Descrição Teste"));
        entityManager.flush();
        entityManager.clear();

        Optional<Retrospectiva> localizada = retrospectivaRepository.findByCodigoAcesso(retrospectivaSalva.getCodigoAcesso());

        assertThat(localizada).isPresent();
        assertThat(localizada.get().getTitulo()).isEqualTo("Sprint01");
        assertThat(localizada.get().getCodigoAcesso()).isEqualTo(retrospectivaSalva.getCodigoAcesso());
    }

    @Test
    void procurarPorCodigoAcessoInexistenteRetornarVazio() {
        // Um UUID novo e aleatório certamente não está no banco: o repositório deve devolver Optional vazio.
        Optional<Retrospectiva> localizada = retrospectivaRepository.findByCodigoAcesso(UUID.randomUUID());

        assertThat(localizada).isEmpty();
    }

    private Retrospectiva novaRetrospectiva(String titulo, String descricao) {
        return new Retrospectiva(titulo, descricao, 3, true, false, false);
    }
}
