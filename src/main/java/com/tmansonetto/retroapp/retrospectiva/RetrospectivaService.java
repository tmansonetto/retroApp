package com.tmansonetto.retroapp.retrospectiva;

import com.tmansonetto.retroapp.exception.RetrospectivaNaoEncontradaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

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
        return RetrospectivaResponse.of(savedRetrospectiva);
    }

    @Transactional(readOnly = true)
    public List<RetrospectivaResumoResponse> listar() {
        return retrospectivaRepository.findAllByOrderByDataCriacaoDesc()
                .stream()
                .map(RetrospectivaResumoResponse::of)
                .toList();
    }

    @Transactional(readOnly = true)
    public RetrospectivaResponse buscarPorId(Integer id) {
        Retrospectiva retrospectiva = retrospectivaRepository.findById(id)
                .orElseThrow(() -> new RetrospectivaNaoEncontradaException(id));
        return RetrospectivaResponse.of(retrospectiva);
    }

    @Transactional
    public RetrospectivaResponse encerrar(Integer id) {
        Retrospectiva retrospectiva = retrospectivaRepository.findById(id)
                .orElseThrow(() -> new RetrospectivaNaoEncontradaException(id));
        retrospectiva.encerrar();
        return RetrospectivaResponse.of(retrospectiva);
    }

    @Transactional(readOnly = true)
    public RetrospectivaAcessoResponse buscarPorCodigoAcesso(UUID codigoAcesso) {
        Retrospectiva retrospectiva = retrospectivaRepository.findByCodigoAcesso(codigoAcesso)
                .orElseThrow(() -> new RetrospectivaNaoEncontradaException(codigoAcesso));
        return RetrospectivaAcessoResponse.of(retrospectiva);
    }
}
