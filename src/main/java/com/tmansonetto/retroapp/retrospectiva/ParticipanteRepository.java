package com.tmansonetto.retroapp.retrospectiva;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ParticipanteRepository extends JpaRepository<Participante, Integer> {

    Optional<Participante> findByRetrospectivaIdAndIdentificadorSecreto(Integer retrospectivaId, UUID identificadorSecreto);
    long countByRetrospectivaId(Integer retrospectivaId);
}
