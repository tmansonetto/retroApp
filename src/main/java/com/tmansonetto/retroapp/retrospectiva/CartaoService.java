package com.tmansonetto.retroapp.retrospectiva;

import com.tmansonetto.retroapp.exception.ColunaNaoEncontradaException;
import com.tmansonetto.retroapp.exception.ParticipanteNaoEncontradoException;
import com.tmansonetto.retroapp.exception.RetrospectivaEncerradaException;
import com.tmansonetto.retroapp.exception.RetrospectivaNaoEncontradaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Camada de <b>serviço</b> (casos de uso) dos cartões.
 *
 * <p>Para que serve: coordena a criação de um cartão pelo link de acesso. Fica entre o
 * {@link CartaoController} (HTTP) e os repositórios (banco):
 * <ul>
 *   <li>usa o {@link RetrospectivaRepository} para achar a retrospectiva pelo código de acesso;</li>
 *   <li>usa o {@link ColunaRepository} para achar a coluna escolhida;</li>
 *   <li>usa o {@link ParticipanteRepository} para reconhecer o participante pelo token ou criar um novo;</li>
 *   <li>usa o {@link CartaoRepository} para gravar o {@link Cartao};</li>
 *   <li>lança as exceções de negócio, que o {@code GlobalExceptionHandler} transforma em 404 ou 409.</li>
 * </ul></p>
 */
@Service
public class CartaoService {
    private final CartaoRepository cartaoRepository;
    private final RetrospectivaRepository retrospectivaRepository;
    private final ColunaRepository colunaRepository;
    private final ParticipanteRepository participanteRepository;

    // Injeção de dependência pelo construtor: o Spring entrega as implementações geradas dos repositórios.
    public CartaoService(CartaoRepository cartaoRepository, RetrospectivaRepository retrospectivaRepository, ColunaRepository colunaRepository, ParticipanteRepository participanteRepository) {
        this.cartaoRepository = cartaoRepository;
        this.retrospectivaRepository = retrospectivaRepository;
        this.colunaRepository = colunaRepository;
        this.participanteRepository = participanteRepository;
    }

    /**
     * Cria um cartão na retrospectiva do link de acesso.
     *
     * <p>Passo a passo:
     * <ol>
     *   <li>Busca a retrospectiva pelo código de acesso (404 se não existir);</li>
     *   <li>Recusa a operação se a retrospectiva estiver encerrada (409);</li>
     *   <li>Busca a coluna e confere se ela é desta retrospectiva (404 se não existir ou for de outra);</li>
     *   <li>Identifica o participante: com token, busca o existente (404 se o token não for desta
     *       retrospectiva); sem token, cria um participante novo;</li>
     *   <li>Grava o cartão e devolve o DTO, que inclui o token do participante.</li>
     * </ol></p>
     *
     * <p>As validações vêm antes de criar o participante de propósito: assim, uma requisição recusada
     * não deixa um participante "órfão" no banco. E, como tudo roda na mesma transação, se a gravação do
     * cartão falhar, o participante criado também é desfeito (rollback).</p>
     *
     * @param codigoAcesso      código do link da retrospectiva
     * @param tokenParticipante valor do cabeçalho {@code X-Participante-Token}, ou {@code null} na primeira ação
     * @param criarCartaoRequest dados do cartão, já validados no controller
     */
    @Transactional
    public CartaoCriadoResponse criar(UUID codigoAcesso, UUID tokenParticipante, CriarCartaoRequest criarCartaoRequest) {
        Retrospectiva retrospectiva = retrospectivaRepository.findByCodigoAcesso(codigoAcesso)
                .orElseThrow(() -> new RetrospectivaNaoEncontradaException(codigoAcesso));

        // Retrospectiva encerrada não aceita mais cartões (o GlobalExceptionHandler responde 409).
        if (retrospectiva.getStatus() == RetrospectivaStatus.ENCERRADA) {
            throw new RetrospectivaEncerradaException();
        }

        Coluna coluna = colunaRepository.findById(criarCartaoRequest.colunaId())
                .orElseThrow(() -> new ColunaNaoEncontradaException(criarCartaoRequest.colunaId()));

        // A coluna existe, mas pode ser de outra retrospectiva. Responder 404 (e não 403) evita revelar
        // a quem tem o link de uma retrospectiva que aquele id de coluna existe em outra.
        // Comparar os ids não dispara consulta: o id de uma relação LAZY já é conhecido pelo Hibernate.
        if (!coluna.getRetrospectiva().getId().equals(retrospectiva.getId())) {
            throw new ColunaNaoEncontradaException(criarCartaoRequest.colunaId());
        }

        Participante participante;
        if (tokenParticipante != null) {
            // Participante que volta: o token precisa pertencer a esta retrospectiva.
            participante = participanteRepository.findByRetrospectivaIdAndIdentificadorSecreto(retrospectiva.getId(), tokenParticipante)
                    .orElseThrow(ParticipanteNaoEncontradoException::new);
        } else {
            // Primeira ação pelo link: cria o participante anônimo (já com o apelido, se informado).
            participante = participanteRepository.save(new Participante(retrospectiva, criarCartaoRequest.apelido()));
        }

        // Participante já conhecido que enviou um apelido: atualiza. Sem save(), o UPDATE sai no commit
        // (dirty checking). Apelido ausente (null) mantém o atual.
        if (tokenParticipante != null && criarCartaoRequest.apelido() != null) {
            participante.alterarApelido(criarCartaoRequest.apelido());
        }

        Cartao cartao = cartaoRepository.save(new Cartao(coluna, participante, criarCartaoRequest.texto()));

        return CartaoCriadoResponse.of(cartao);

    }
}
