package com.tmansonetto.retroapp.retrospectiva;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RetrospectivaService {
    private final RetrospectivaRepository retrospectivaRepository;

    public RetrospectivaService(RetrospectivaRepository retrospectivaRepository) {
        this.retrospectivaRepository = retrospectivaRepository;
    }

    @Transactional
    public RetrospectivaResponse criar(CriarRetrospectivaRequest request) {
        Retrospectiva retrospectiva = new Retrospectiva(request.titulo(), request.descricao());
        Retrospectiva savedRetrospectiva = retrospectivaRepository.save(retrospectiva);
        return RetrospectivaResponse.de(savedRetrospectiva);
    }
}
