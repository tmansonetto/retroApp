package com.tmansonetto.retroapp.retrospectiva;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Controller REST da área dos <b>participantes</b> (link de acesso exclusivo, US1.5).
 *
 * <p>Para que serve: expõe a rota {@code GET /acesso/{codigoAcesso}}, usada por quem recebeu o link
 * da retrospectiva. O participante não conhece o {@code id} interno; ele só tem o código de acesso (um UUID
 * difícil de adivinhar).</p>
 *
 * <p>Por que um controller separado do {@link RetrospectivaController}? Porque são públicos diferentes:
 * as rotas de {@code /retrospectivas} são de gestão (criar, listar, encerrar), e as de {@code /acesso}
 * são de participação. Separar facilita, no futuro, aplicar regras de segurança diferentes para cada uma.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>Recebe a requisição HTTP e delega o trabalho ao {@link RetrospectivaService};</li>
 *   <li>Devolve um {@link RetrospectivaAcessoResponse}, que <b>não</b> expõe o {@code id} nem o
 *       {@code codigoAcesso};</li>
 *   <li>Se o código não existir, o service lança {@code RetrospectivaNaoEncontradaException} e o
 *       {@code GlobalExceptionHandler} responde 404.</li>
 * </ul></p>
 */
@RestController // = @Controller + @ResponseBody: o retorno dos métodos é convertido em JSON.
@RequestMapping("/acesso") // prefixo comum a todas as rotas desta classe.
public class AcessoController {

    private final RetrospectivaService retrospectivaService;

    // Injeção de dependência pelo construtor: o Spring encontra o bean RetrospectivaService
    // e o passa aqui automaticamente. O campo "final" garante que ele nunca será trocado.
    public AcessoController(RetrospectivaService retrospectivaService) {
        this.retrospectivaService = retrospectivaService;
    }

    /**
     * GET /acesso/{codigoAcesso}: devolve os dados públicos da retrospectiva.
     *
     * <p>{@link PathVariable} pega o trecho {@code {codigoAcesso}} da URL e o converte para {@link UUID}.
     * Se o texto não for um UUID válido, o próprio Spring rejeita a requisição com 400.</p>
     */
    @GetMapping("/{codigoAcesso}")
    public RetrospectivaAcessoResponse buscarPorCodigoAcesso(@PathVariable UUID codigoAcesso) {
        return retrospectivaService.buscarPorCodigoAcesso(codigoAcesso);
    }

}
