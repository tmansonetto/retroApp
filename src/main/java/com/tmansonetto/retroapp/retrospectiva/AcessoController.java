package com.tmansonetto.retroapp.retrospectiva;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/acesso")
public class AcessoController {

    private final RetrospectivaService retrospectivaService;

    public AcessoController(RetrospectivaService retrospectivaService) {
        this.retrospectivaService = retrospectivaService;
    }

    @GetMapping("/{codigoAcesso}")
    public RetrospectivaAcessoResponse buscarPorCodigoAcesso(@PathVariable UUID codigoAcesso) {
        return retrospectivaService.buscarPorCodigoAcesso(codigoAcesso);
    }

}
