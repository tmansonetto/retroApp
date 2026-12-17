package com.tmansonetto.retroapp.retrospectiva;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de <b>entrada</b> para criar um cartão (corpo do {@code POST /acesso/{codigoAcesso}/cartoes}).
 *
 * <p>Para que serve: representa o JSON enviado pelo participante, por exemplo
 * {@code {"colunaId": 12, "texto": "Entregamos no prazo", "apelido": "Zezinho"}}. O token do participante
 * <b>não</b> vem aqui, e sim no cabeçalho {@code X-Participante-Token}.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>O {@link CartaoController} o recebe com {@code @Valid @RequestBody}; se alguma regra abaixo falhar,
 *       o {@code GlobalExceptionHandler} responde 400 com os erros por campo;</li>
 *   <li>O {@link CartaoService#criar} usa {@code colunaId} para achar a {@link Coluna}, {@code texto} para
 *       montar o {@link Cartao} e {@code apelido} para o {@link Participante}.</li>
 * </ul></p>
 *
 * <p>Os limites (300 e 30 caracteres) são os mesmos das colunas {@code cartao.texto} e
 * {@code participante.apelido} na migration V5.</p>
 */
public record CriarCartaoRequest(
        // Integer (e não int) para que um campo ausente chegue como null e seja barrado pelo @NotNull.
        @NotNull(message = "A coluna é obrigatória")
        Integer colunaId,

        // @NotBlank: rejeita null, "" e textos só com espaços.
        @NotBlank(message = "O texto do cartão é obrigatório")
        @Size(max = 300, message = "O texto deve ter no máximo 300 caracteres")
        String texto,

        // Opcional. Na primeira ação, vira o apelido do participante criado; com token, substitui o atual.
        @Size(max = 30, message = "O apelido deve ter no máximo 30 caracteres")
        String apelido

) {

}
