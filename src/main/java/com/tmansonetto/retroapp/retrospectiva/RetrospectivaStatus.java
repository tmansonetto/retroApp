package com.tmansonetto.retroapp.retrospectiva;

/**
 * Estados possíveis de uma retrospectiva.
 *
 * <p>Para que serve: um {@code enum} limita os valores a uma lista fixa, o que evita erros como
 * gravar "aberta", "Aberta" ou "ABERTO" como textos soltos.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>{@link Retrospectiva} guarda o status atual. Graças a {@code @Enumerated(EnumType.STRING)}, ele é
 *       gravado no banco como texto ("ABERTA"/"ENCERRADA");</li>
 *   <li>O banco também se protege: a migration V1 tem um {@code CHECK (status IN ('ABERTA', 'ENCERRADA'))}.
 *       Se um valor novo for adicionado aqui, será preciso criar uma migration ajustando esse CHECK;</li>
 *   <li>Os DTOs de resposta expõem o status, e o Jackson o converte para o nome no JSON ({@code "status": "ABERTA"}).</li>
 * </ul></p>
 *
 * <p>Ciclo de vida: toda retrospectiva nasce {@code ABERTA} e passa a {@code ENCERRADA} por
 * {@code Retrospectiva.encerrar()}. Não há caminho de volta.</p>
 */
public enum RetrospectivaStatus {
    /** Em andamento: recém-criada e ainda não encerrada. */
    ABERTA,
    /** Finalizada: tem data de encerramento preenchida e não pode ser encerrada de novo. */
    ENCERRADA

}
