package com.tmansonetto.retroapp.retrospectiva;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class RetrospectivaRepositoryTests {

    @Autowired
    private RetrospectivaRepository retrospectivaRepository;

    @Autowired
    private EntityManager entityManager;


    @Test
    void salvarRetrospectiva() {
        Retrospectiva retrospectiva = new Retrospectiva("Sprint01","Descrição Teste");
        Retrospectiva savedRetrospectiva = retrospectivaRepository.save(retrospectiva);

        assertThat(savedRetrospectiva.getId()).isNotNull();

        entityManager.flush();//envia para o banco o que está pendente
        entityManager.clear();//esvazia a memória do hibernate

        Retrospectiva cadastrada = retrospectivaRepository.findById(savedRetrospectiva.getId()).orElseThrow();

        assertThat(cadastrada.getTitulo()).isEqualTo("Sprint01");
        assertThat(cadastrada.getDescricao()).isEqualTo("Descrição Teste");
        assertThat(cadastrada.getDataCriacao()).isNotNull();
        assertThat(cadastrada.getDataEncerramento()).isNull();
        assertThat(cadastrada.getStatus()).isEqualTo(RetrospectivaStatus.ABERTA);


    }
}
