package com.tmansonetto.retroapp.retrospectiva;

import com.tmansonetto.retroapp.exception.RetrospectivaNaoEncontradaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Camada de <b>serviço</b> (casos de uso) das retrospectivas.
 *
 * <p>Para que serve: coordena cada operação da aplicação ("criar", "listar", "buscar", "encerrar").
 * Fica no meio do caminho entre o controller (HTTP) e o repositório (banco):
 * <ul>
 *   <li>recebe dados já validados dos controllers ({@link RetrospectivaController} e {@link AcessoController});</li>
 *   <li>usa o {@link RetrospectivaRepository} e o {@link ColunaRepository} para ler e gravar no banco;</li>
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

    // Valores usados quando o cliente não informa o campo no JSON de criação.
    // O padrão de votos (3) é o mesmo DEFAULT da coluna max_votos_por_participante (migration V3).
    private static final int MAX_VOTOS_POR_PARTICIPANTE_PADRAO = 3;
    private static final ModeloColunas MODELO_COLUNAS_PADRAO = ModeloColunas.BOM_MELHORAR_ACOES;

    private final RetrospectivaRepository retrospectivaRepository;
    private final ColunaRepository colunaRepository;

    // Injeção de dependência pelo construtor: o Spring entrega as implementações geradas dos repositórios.
    public RetrospectivaService(RetrospectivaRepository retrospectivaRepository,ColunaRepository colunaRepository ) {
        this.retrospectivaRepository = retrospectivaRepository;
        this.colunaRepository = colunaRepository;
    }

    /**
     * Cria uma retrospectiva, com as suas colunas, a partir dos dados do request.
     *
     * <p>Passo a passo:
     * <ol>
     *   <li>Resolve as configurações, aplicando os valores padrão para o que não veio no JSON
     *       (campos ausentes chegam como {@code null});</li>
     *   <li>Cria a entidade: o construtor define status ABERTA, data de criação e código de acesso;
     *       o {@code save} grava no banco e devolve o objeto já com o {@code id} gerado;</li>
     *   <li>Cria uma {@link Coluna} para cada título do {@link ModeloColunas} escolhido e grava todas
     *       com {@code saveAll}.</li>
     * </ol></p>
     *
     * <p>Tudo acontece na mesma transação: se a gravação das colunas falhar, a retrospectiva
     * também é desfeita (rollback), e nunca fica uma retrospectiva sem colunas no banco.</p>
     */
    @Transactional
    public RetrospectivaResponse criar(CriarRetrospectivaRequest request) {
        int maxVotosPorParticipante = request.maxVotosPorParticipante() != null ? request.maxVotosPorParticipante() : MAX_VOTOS_POR_PARTICIPANTE_PADRAO;

        // Boolean.TRUE.equals(...) trata null como false, sem risco de NullPointerException.
        boolean votacaoHabilitada = Boolean.TRUE.equals(request.votacaoHabilitada());

        // Regra: não dá para votar em cartões que ninguém consegue ver. Por isso, com a votação
        // habilitada os cartões ficam sempre visíveis, mesmo que o cliente tenha pedido cartoesOcultos=true.
        // Sem votação, vale o que o cliente informou; se não informou, o padrão é ocultar.
        // A mesma regra existe no banco (ck_retrospectiva_votacao_exige_cartoes_revelados, migration V3).
        boolean cartoesOcultos;
        if (votacaoHabilitada) {
            cartoesOcultos = false;
        } else if (request.cartoesOcultos() != null) {
            cartoesOcultos = request.cartoesOcultos();
        } else {
            cartoesOcultos = true;
        }

        boolean contagemVotosVisivel = Boolean.TRUE.equals(request.contagemVotosVisivel());

        ModeloColunas modelo = request.modelo() != null ? request.modelo() : MODELO_COLUNAS_PADRAO;

        Retrospectiva retrospectiva = new Retrospectiva(request.titulo(), request.descricao(), maxVotosPorParticipante, cartoesOcultos, votacaoHabilitada, contagemVotosVisivel);
        // A retrospectiva é salva antes das colunas porque cada coluna precisa do id dela (chave estrangeira).
        Retrospectiva savedRetrospectiva = retrospectivaRepository.save(retrospectiva);

        // A ordem das colunas segue a posição do título no modelo: índice 0 -> ordem 1, e assim por diante.
        List<String> titulos = modelo.getTitulos();
        List<Coluna> colunas = new ArrayList<>();
        for (int j = 0; j < titulos.size(); j++) {
            colunas.add(new Coluna(savedRetrospectiva, titulos.get(j),j+1 ));
        }
        colunaRepository.saveAll(colunas);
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
