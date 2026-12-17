package com.tmansonetto.retroapp.retrospectiva;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarCartaoRequest(
        @NotNull(message = "A coluna é obrigatória")
        Integer colunaId,

        @NotBlank(message = "O texto do cartão é obrigatório")
        @Size(max = 300, message = "O texto deve ter no máximo 300 caracteres")
        String texto,

        @Size(max = 30, message = "O apelido deve ter no máximo 30 caracteres")
        String apelido

) {

}
