package com.tmansonetto.retroapp.retrospectiva;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/retrospectivas")
public class RetrospectivaController {

    private final RetrospectivaService retrospectivaService;

    public RetrospectivaController(RetrospectivaService retrospectivaService) {
        this.retrospectivaService = retrospectivaService;
    }

    @PostMapping
    public ResponseEntity<RetrospectivaResponse> criar(@Valid @RequestBody CriarRetrospectivaRequest request) {
        RetrospectivaResponse response = retrospectivaService.criar(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<RetrospectivaResumoResponse> listar() {
        return retrospectivaService.listar();
    }

    @GetMapping("/{id}")
    public RetrospectivaResponse buscarPorId(@PathVariable Integer id) {
        return retrospectivaService.buscarPorId(id);
    }

    @PatchMapping("/{id}/encerrar")
    public RetrospectivaResponse encerrar(@PathVariable Integer id) {
        return retrospectivaService.encerrar(id);
    }


}
