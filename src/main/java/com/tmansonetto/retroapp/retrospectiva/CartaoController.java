package com.tmansonetto.retroapp.retrospectiva;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/acesso/{codigoAcesso}/cartoes")
public class CartaoController {

    private final CartaoService cartaoService;

    public CartaoController(CartaoService cartaoService) {
        this.cartaoService = cartaoService;
    }

    @PostMapping
    public ResponseEntity<CartaoCriadoResponse> criar(
            @PathVariable UUID codigoAcesso,
            @RequestHeader(value = "X-Participante-Token", required = false) UUID tokenParticipante,
            @Valid @RequestBody CriarCartaoRequest request) {
        CartaoCriadoResponse response = cartaoService.criar(codigoAcesso, tokenParticipante, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
