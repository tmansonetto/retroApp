package com.tmansonetto.retroapp.retrospectiva;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de <b>entrada</b> para criar uma retrospectiva (corpo do {@code POST /retrospectivas}).
 *
 * <p>Para que serve: representa exatamente o JSON que o cliente envia, por exemplo
 * {@code {"titulo": "Sprint 10", "descricao": "Fechamento da sprint", "modelo": "START_STOP_CONTINUE",
 * "maxVotosPorParticipante": 5, "votacaoHabilitada": true}}. Só o {@code titulo} é obrigatório; os demais
 * campos, se ausentes, chegam como {@code null} e o {@link RetrospectivaService#criar} aplica os valores padrão.
 * Usar um DTO separado da entidade {@link Retrospectiva} impede que o cliente defina campos que não deveria
 * (id, status, datas, código de acesso).</p>
 *
 * <p>Por que {@code record}? É uma classe imutável e enxuta: o Java gera sozinho o construtor, os
 * métodos de acesso ({@code titulo()}, {@code descricao()}...), {@code equals}, {@code hashCode} e {@code toString}.</p>
 *
 * <p>Por que {@code Integer} e {@code Boolean} (e não {@code int} e {@code boolean})? Porque os tipos
 * "wrapper" aceitam {@code null}, o que permite distinguir "o cliente não informou" de "o cliente informou
 * 0/false". Com tipos primitivos, um campo ausente viraria 0 ou false sem ninguém perceber.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>O {@link RetrospectivaController} o recebe com {@code @Valid @RequestBody}: o Jackson converte
 *       o JSON neste record e o Bean Validation verifica as anotações abaixo;</li>
 *   <li>Se alguma regra falhar, o Spring lança {@code MethodArgumentNotValidException}, tratada no
 *       {@code GlobalExceptionHandler} (resposta 400 com a lista de erros por campo);</li>
 *   <li>Se o JSON estiver malformado ou trouxer um valor que não pode ser convertido (ex.: um
 *       {@code modelo} inexistente), o erro acontece antes da validação: o Jackson lança
 *       {@code HttpMessageNotReadableException}, também respondida com 400 pelo {@code GlobalExceptionHandler};</li>
 *   <li>Se tudo estiver certo, o {@link RetrospectivaService#criar} usa os dados para montar a entidade.</li>
 * </ul></p>
 *
 * <p>Os limites (120 e 500 caracteres) são os mesmos das colunas no banco (migration V1) e dos
 * {@code @Column(length = ...)} da entidade, para o erro ser avisado ao cliente antes de chegar ao banco.</p>
 */
public record CriarRetrospectivaRequest(

        // @NotBlank: rejeita null, "" e textos só com espaços.
        @NotBlank(message = "O título da retrospectiva é obrigatório")
        @Size(max = 120, message = "O título deve ter no máximo 120 caracteres")
        String titulo,

        // Descrição é opcional (sem @NotBlank), mas se vier tem limite de tamanho.
        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String descricao,

        // @Min não valida null: se o campo não vier no JSON, o valor chega como null
        // e o service usa o padrão (3 votos). O mínimo de 1 espelha o CHECK da migration V3.
        @Min(value = 1, message = "O máximo de votos por participante deve ser no mínimo 1")
        Integer maxVotosPorParticipante,

        // Modelo de colunas (opcional). Ausente = ModeloColunas.BOM_MELHORAR_ACOES.
        // O JSON traz o nome da constante do enum, ex.: "modelo": "QUATRO_LS".
        ModeloColunas modelo,

        // Configurações opcionais. Padrões aplicados no service quando ausentes:
        // cartoesOcultos = true, votacaoHabilitada = false, contagemVotosVisivel = false.
        // Com votacaoHabilitada = true, cartoesOcultos é ignorado e fica sempre false.
        Boolean cartoesOcultos,
        Boolean votacaoHabilitada,
        Boolean contagemVotosVisivel

) {
}
