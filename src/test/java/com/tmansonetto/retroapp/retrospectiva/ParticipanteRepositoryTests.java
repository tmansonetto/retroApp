package com.tmansonetto.retroapp.retrospectiva;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ParticipanteRepositoryTests {

    @Autowired
    private RetrospectivaRepository retrospectivaRepository;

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
        Participante participanteSalvo = participanteRepository.save(new Participante(retrospectiva1, "Zezinho"));

        testEntityManager.flush();//envia para o banco o que está pendente
        testEntityManager.clear();//esvazia a memória do hibernate

        Optional<Participante> participante = participanteRepository.findByRetrospectivaIdAndIdentificadorSecreto(retrospectiva2.getId(), participanteSalvo.getIdentificadorSecreto());
       
        assertThat(participante).isEmpty();

    }

    private Retrospectiva novaRetrospectiva(String titulo, String descricao) {
        return new Retrospectiva(titulo, descricao, 3, true, false, false);
    }
}

