package com.tmansonetto.retroapp.retrospectiva;

import com.tmansonetto.retroapp.exception.ColunaNaoEncontradaException;
import com.tmansonetto.retroapp.exception.ParticipanteNaoEncontradoException;
import com.tmansonetto.retroapp.exception.RetrospectivaEncerradaException;
import com.tmansonetto.retroapp.exception.RetrospectivaNaoEncontradaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CartaoService {
    private final CartaoRepository cartaoRepository;
    private final RetrospectivaRepository retrospectivaRepository;
    private final ColunaRepository colunaRepository;
    private final ParticipanteRepository participanteRepository;

    public CartaoService(CartaoRepository cartaoRepository, RetrospectivaRepository retrospectivaRepository, ColunaRepository colunaRepository, ParticipanteRepository participanteRepository) {
        this.cartaoRepository = cartaoRepository;
        this.retrospectivaRepository = retrospectivaRepository;
        this.colunaRepository = colunaRepository;
        this.participanteRepository = participanteRepository;
    }

    @Transactional
    public CartaoCriadoResponse criar(UUID codigoAcesso, UUID tokenParticipante, CriarCartaoRequest criarCartaoRequest) {
        Retrospectiva retrospectiva = retrospectivaRepository.findByCodigoAcesso(codigoAcesso)
                .orElseThrow(() -> new RetrospectivaNaoEncontradaException(codigoAcesso));

        if (retrospectiva.getStatus() == RetrospectivaStatus.ENCERRADA) {
            throw new RetrospectivaEncerradaException();
        }

        Coluna coluna = colunaRepository.findById(criarCartaoRequest.colunaId())
                .orElseThrow(() -> new ColunaNaoEncontradaException(criarCartaoRequest.colunaId()));

        if (!coluna.getRetrospectiva().getId().equals(retrospectiva.getId())) {
            throw new ColunaNaoEncontradaException(criarCartaoRequest.colunaId());
        }

        Participante participante;
        if (tokenParticipante != null) {
            participante = participanteRepository.findByRetrospectivaIdAndIdentificadorSecreto(retrospectiva.getId(), tokenParticipante)
                    .orElseThrow(ParticipanteNaoEncontradoException::new);
        } else {
            participante = participanteRepository.save(new Participante(retrospectiva, criarCartaoRequest.apelido()));
        }

        if (tokenParticipante != null && criarCartaoRequest.apelido() != null) {
            participante.alterarApelido(criarCartaoRequest.apelido());
        }

        Cartao cartao = cartaoRepository.save(new Cartao(coluna, participante, criarCartaoRequest.texto()));

        return CartaoCriadoResponse.of(cartao);

    }
}
