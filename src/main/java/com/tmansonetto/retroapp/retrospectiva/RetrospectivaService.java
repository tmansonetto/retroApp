package com.tmansonetto.retroapp.retrospectiva;

import com.tmansonetto.retroapp.exception.RetrospectivaNaoEncontradaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Camada de <b>serviço</b> (casos de uso) das retrospectivas.
 *
 * <p>Para que serve: coordena cada operação da aplicação ("criar", "listar", "buscar", "encerrar").
 * Fica no meio do caminho entre o controller (HTTP) e o repositório (banco):
 * <ul>
 *   <li>recebe dados já validados dos controllers ({@link RetrospectivaController} e {@link AcessoController});</li>
 *   <li>usa o {@link RetrospectivaRepository} para ler e gravar no banco;</li>
 *   <li>aciona as regras da entidade {@link Retrospectiva} (ex.: {@code encerrar()});</li>
 *   <li>converte a entidade no DTO de resposta certo para cada caso;</li>
 *   <li>lança {@link RetrospectivaNaoEncontradaException} quando algo não existe; o
 *       {@code GlobalExceptionHandler} transforma isso em 404.</li>
 * </ul></p>
 *
 * <p>Sobre {@link Transactional}: cada método roda dentro de uma transação de banco. Se tudo der certo,
 * é feito o commit; se uma {@code RuntimeException} escapar do método, é feito o rollback.
 * {@code readOnly = true} avisa que o método só lê dados, o que permite otimizações (o Hibernate
 * deixa de verificar alterações nos objetos carregados).</p>
 */
@Service // registra a classe como bean do Spring, para poder ser injetada nos controllers.
public class RetrospectivaService {
    /**
     * Cria uma retrospectiva a partir dos dados do request.
     * O construtor da entidade define status ABERTA, data de criação e código de acesso;
     * o {@code save} grava no banco e devolve o objeto já com o {@code id} gerado.
     */
    private static final int MAX_VOTOS_POR_PARTICIPANTE_PADRAO = 3;
    private final RetrospectivaRepository retrospectivaRepository;

    // Injeção de dependência pelo construtor: o Spring entrega a implementação gerada do repositório.
    public RetrospectivaService(RetrospectivaRepository retrospectivaRepository) {
        this.retrospectivaRepository = retrospectivaRepository;
    }

    @Transactional
    public RetrospectivaResponse criar(CriarRetrospectivaRequest request) {
        int maxVotosPorParticipante = request.maxVotosPorParticipante() != null ? request.maxVotosPorParticipante() : MAX_VOTOS_POR_PARTICIPANTE_PADRAO;

        boolean votacaoHabilitada = Boolean.TRUE.equals(request.votacaoHabilitada());

        boolean cartoesOcultos;
        if (votacaoHabilitada) {
            cartoesOcultos = false;
        } else if (request.cartoesOcultos() != null) {
            cartoesOcultos = request.cartoesOcultos();
        } else {
            cartoesOcultos = true;
        }

        boolean contagemVotosVisivel = Boolean.TRUE.equals(request.contagemVotosVisivel());

        Retrospectiva retrospectiva = new Retrospectiva(request.titulo(), request.descricao(), maxVotosPorParticipante, cartoesOcultos, votacaoHabilitada, contagemVotosVisivel);
        Retrospectiva savedRetrospectiva = retrospectivaRepository.save(retrospectiva);
        return RetrospectivaResponse.of(savedRetrospectiva);
    }

    /**
     * Lista todas as retrospectivas, da mais recente para a mais antiga, no formato resumido.
     * Usa Stream: para cada entidade, aplica {@code RetrospectivaResumoResponse::of} e junta tudo em uma lista.
     */
    @Transactional(readOnly = true)
    public List<RetrospectivaResumoResponse> listar() {
        return retrospectivaRepository.findAllByOrderByDataCriacaoDesc()
                .stream()
                .map(RetrospectivaResumoResponse::of)
                .toList();
    }

    /**
     * Busca pelo id. {@code findById} devolve um {@code Optional}; o {@code orElseThrow} retorna o valor
     * se ele existir ou lança a exceção (que vira 404) se estiver vazio.
     */
    @Transactional(readOnly = true)
    public RetrospectivaResponse buscarPorId(Integer id) {
        Retrospectiva retrospectiva = retrospectivaRepository.findById(id)
                .orElseThrow(() -> new RetrospectivaNaoEncontradaException(id));
        return RetrospectivaResponse.of(retrospectiva);
    }

    /**
     * Encerra a retrospectiva.
     *
     * <p>A regra ("não encerrar duas vezes") está na entidade, em {@code retrospectiva.encerrar()}.
     * Não há chamada a {@code save()}: como a entidade foi carregada dentro desta transação, o Hibernate
     * detecta a mudança (<i>dirty checking</i>) e executa o UPDATE no commit, ao final do método.</p>
     */
    @Transactional
    public RetrospectivaResponse encerrar(Integer id) {
        Retrospectiva retrospectiva = retrospectivaRepository.findById(id)
                .orElseThrow(() -> new RetrospectivaNaoEncontradaException(id));
        retrospectiva.encerrar();
        return RetrospectivaResponse.of(retrospectiva);
    }

    /**
     * Busca pelo código de acesso (link dos participantes, usado pelo {@link AcessoController}).
     * Devolve o {@link RetrospectivaAcessoResponse}, que esconde o id e o próprio código.
     */
    @Transactional(readOnly = true)
    public RetrospectivaAcessoResponse buscarPorCodigoAcesso(UUID codigoAcesso) {
        Retrospectiva retrospectiva = retrospectivaRepository.findByCodigoAcesso(codigoAcesso)
                .orElseThrow(() -> new RetrospectivaNaoEncontradaException(codigoAcesso));
        return RetrospectivaAcessoResponse.of(retrospectiva);
    }
}
