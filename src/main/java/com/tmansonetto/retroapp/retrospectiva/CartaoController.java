package com.tmansonetto.retroapp.retrospectiva;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller REST dos <b>cartões</b>, na área dos participantes (US2.2).
 *
 * <p>Para que serve: expõe a rota {@code POST /acesso/{codigoAcesso}/cartoes}, usada por quem recebeu o
 * link da retrospectiva para adicionar um cartão. Assim como o {@link AcessoController}, fica sob
 * {@code /acesso} e identifica a retrospectiva pelo código de acesso, nunca pelo {@code id} interno.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>Recebe o {@link CriarCartaoRequest} (corpo) e o token do participante (cabeçalho) e delega o
 *       trabalho ao {@link CartaoService};</li>
 *   <li>Devolve um {@link CartaoCriadoResponse} com status 201 Created;</li>
 *   <li>Os erros (400, 404, 409) são montados pelo {@code GlobalExceptionHandler}, não aqui.</li>
 * </ul></p>
 */
@RestController
@RequestMapping("/acesso/{codigoAcesso}/cartoes") // o {codigoAcesso} do prefixo é lido com @PathVariable.
public class CartaoController {

    private final CartaoService cartaoService;

    // Injeção de dependência pelo construtor (o Spring fornece o CartaoService).
    public CartaoController(CartaoService cartaoService) {
        this.cartaoService = cartaoService;
    }

    /**
     * POST /acesso/{codigoAcesso}/cartoes: adiciona um cartão a uma coluna da retrospectiva.
     *
     * <ul>
     *   <li>{@code @PathVariable}: converte o código de acesso da URL em {@link UUID} (texto inválido = 400);</li>
     *   <li>{@code @RequestHeader}: lê o cabeçalho {@code X-Participante-Token}. É opcional
     *       ({@code required = false}): na primeira ação o participante ainda não tem token, e o valor
     *       chega como {@code null};</li>
     *   <li>{@code @Valid @RequestBody}: converte e valida o JSON do corpo.</li>
     * </ul>
     *
     * <p>Responde 201 Created, mas sem cabeçalho {@code Location}: ainda não existe uma rota para consultar
     * um cartão sozinho.</p>
     */
    @PostMapping
    public ResponseEntity<CartaoCriadoResponse> criar(
            @PathVariable UUID codigoAcesso,
            @RequestHeader(value = "X-Participante-Token", required = false) UUID tokenParticipante,
            @Valid @RequestBody CriarCartaoRequest request) {
        CartaoCriadoResponse response = cartaoService.criar(codigoAcesso, tokenParticipante, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
