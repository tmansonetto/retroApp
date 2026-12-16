package com.tmansonetto.retroapp.retrospectiva;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class CartaoRepositoryTests {

    @Autowired
    private RetrospectivaRepository retrospectivaRepository;

    @Autowired
    private ColunaRepository colunaRepository;

    @Autowired
    private CartaoRepository cartaoRepository;

    @Autowired
    private ParticipanteRepository participanteRepository;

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

        Cartao cartao = cartaoRepository.findById(salvo.getId()).orElseThrow();

        assertThat(cartao.getTexto()).isEqualTo(salvo.getTexto());
        assertThat(cartao.getDataCriacao()).isNotNull();
        assertThat(cartao.getColuna().getTitulo()).isEqualTo(coluna.getTitulo());
        assertThat(cartao.getParticipante().getApelido()).isEqualTo(participante.getApelido());
        assertThat(cartao.getParticipante().getIdentificadorSecreto()).isEqualTo(participante.getIdentificadorSecreto());

    }

    private Retrospectiva novaRetrospectiva(String titulo, String descricao) {
        return new Retrospectiva(titulo, descricao, 3, true, false, false);
    }
}
