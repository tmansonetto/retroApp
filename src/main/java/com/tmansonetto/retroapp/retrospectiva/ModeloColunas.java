package com.tmansonetto.retroapp.retrospectiva;

import java.util.List;

/**
 * Modelos (formatos) de retrospectiva disponíveis, cada um com o seu conjunto fixo de colunas.
 *
 * <p>Para que serve: ao criar uma retrospectiva, o cliente pode escolher um modelo no campo
 * {@code "modelo"} do JSON (ex.: {@code "modelo": "START_STOP_CONTINUE"}). Cada constante do enum
 * guarda os títulos das colunas que serão criadas, já na ordem em que aparecem no quadro.</p>
 *
 * <p>Como interage com as outras classes:
 * <ul>
 *   <li>{@link CriarRetrospectivaRequest} recebe o modelo; o Jackson converte o texto do JSON no
 *       enum pelo nome da constante. Um nome que não existe gera {@code HttpMessageNotReadableException},
 *       que o {@code GlobalExceptionHandler} transforma em 400;</li>
 *   <li>{@link RetrospectivaService#criar} usa {@link #getTitulos()} para criar uma {@link Coluna} por título,
 *       com ordem 1, 2, 3...; se nenhum modelo for informado, usa {@link #BOM_MELHORAR_ACOES};</li>
 *   <li>O modelo em si <b>não</b> é gravado no banco: só as colunas geradas a partir dele.</li>
 * </ul></p>
 *
 * <p>Os títulos de {@link #BOM_MELHORAR_ACOES} são os mesmos que a migration V4 usou para criar as
 * colunas das retrospectivas que já existiam antes da tabela {@code coluna}.</p>
 */
public enum ModeloColunas {

    /** Modelo padrão: "O que foi bem", "O que pode melhorar" e "Ações". */
    BOM_MELHORAR_ACOES("O que foi bem", "O que pode melhorar", "Ações"),
    /** O que começar a fazer, o que parar de fazer e o que continuar fazendo. */
    START_STOP_CONTINUE("Start", "Stop", "Continue"),
    /** "4 Ls": o que o time gostou, aprendeu, sentiu falta e desejou. */
    QUATRO_LS("Liked", "Learned", "Lacked", "Longed for");

    // List.of cria uma lista imutável: ninguém consegue alterar os títulos de um modelo em tempo de execução.
    private final List<String> titulos;

    // Construtor de enum é sempre privado; "String..." (varargs) permite modelos com quantidades
    // diferentes de colunas (3 no Start/Stop/Continue, 4 no 4 Ls).
    ModeloColunas(String... titulos) {
        this.titulos = List.of(titulos);
    }

    /** Títulos das colunas do modelo, na ordem em que devem aparecer no quadro. */
    public List<String> getTitulos() {
        return titulos;
    }
}
