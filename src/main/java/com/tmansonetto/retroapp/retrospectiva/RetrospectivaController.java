package com.tmansonetto.retroapp.retrospectiva;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de <b>gestão</b> das retrospectivas (rotas em {@code /retrospectivas}).
 *
 * <p>Para que serve: é a "porta de entrada" HTTP. Recebe as requisições, converte JSON em objetos,
 * aciona a validação e devolve as respostas com o status HTTP adequado. Ele <b>não</b> contém regra de
 * negócio nem acesso ao banco: isso fica no {@link RetrospectivaService}.</p>
 *
 * <p>Fluxo típico de uma requisição (arquitetura em camadas):
 * <pre>
 *   Cliente HTTP → RetrospectivaController → RetrospectivaService → RetrospectivaRepository → PostgreSQL
 *                ←   DTO de resposta (JSON) ←  converte entidade em DTO  ←   entidade Retrospectiva
 * </pre></p>
 *
 * <p>Rotas:
 * <ul>
 *   <li>{@code POST   /retrospectivas}: cria (201 Created + cabeçalho Location);</li>
 *   <li>{@code GET    /retrospectivas}: lista em formato resumido, mais recentes primeiro;</li>
 *   <li>{@code GET    /retrospectivas/{id}}: detalha uma retrospectiva (404 se não existir);</li>
 *   <li>{@code PATCH  /retrospectivas/{id}/encerrar}: encerra (409 se já encerrada).</li>
 * </ul>
 * Os erros (400, 404, 409) são montados pelo {@code GlobalExceptionHandler}, não aqui.</p>
 */
@RestController
@RequestMapping("/retrospectivas")
public class RetrospectivaController {

    private final RetrospectivaService retrospectivaService;

    // Injeção de dependência pelo construtor (o Spring fornece o RetrospectivaService).
    public RetrospectivaController(RetrospectivaService retrospectivaService) {
        this.retrospectivaService = retrospectivaService;
    }

    /**
     * POST /retrospectivas: cria uma nova retrospectiva.
     *
     * <ul>
     *   <li>{@code @RequestBody}: o Jackson converte o JSON do corpo em {@link CriarRetrospectivaRequest};</li>
     *   <li>{@code @Valid}: dispara as validações do record ({@code @NotBlank}, {@code @Size}, {@code @Min}).
     *       Se falhar, o método nem chega a executar e o {@code GlobalExceptionHandler} responde 400.</li>
     * </ul>
     *
     * <p>Além da retrospectiva, o service cria as colunas do modelo escolhido (ou do modelo padrão).
     * As colunas ainda não fazem parte do JSON de resposta.</p>
     *
     * <p>Seguindo a convenção REST, a resposta é 201 Created com o cabeçalho {@code Location}
     * apontando para o novo recurso (ex.: {@code http://localhost:8080/retrospectivas/7}).</p>
     */
    @PostMapping
    public ResponseEntity<RetrospectivaResponse> criar(@Valid @RequestBody CriarRetrospectivaRequest request) {
        RetrospectivaResponse response = retrospectivaService.criar(request);

        // Monta a URL do novo recurso a partir da URL da requisição atual + "/{id}".
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        // ResponseEntity permite controlar status, cabeçalhos e corpo da resposta.
        return ResponseEntity.created(location).body(response);
    }

    /**
     * GET /retrospectivas: lista todas as retrospectivas (versão resumida, sem descrição e sem código de acesso).
     * Quando o método retorna o objeto direto (sem ResponseEntity), o status é 200 OK.
     */
    @GetMapping
    public List<RetrospectivaResumoResponse> listar() {
        return retrospectivaService.listar();
    }

    /** GET /retrospectivas/{id}: busca uma retrospectiva pelo id. {@code @PathVariable} lê o {id} da URL. */
    @GetMapping("/{id}")
    public RetrospectivaResponse buscarPorId(@PathVariable Integer id) {
        return retrospectivaService.buscarPorId(id);
    }

    /**
     * PATCH /retrospectivas/{id}/encerrar: encerra a retrospectiva.
     * Usa PATCH porque altera só parte do recurso (status e data de encerramento).
     */
    @PatchMapping("/{id}/encerrar")
    public RetrospectivaResponse encerrar(@PathVariable Integer id) {
        return retrospectivaService.encerrar(id);
    }


}
