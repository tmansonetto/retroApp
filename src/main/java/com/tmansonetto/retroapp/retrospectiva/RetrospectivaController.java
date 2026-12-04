package com.tmansonetto.retroapp.retrospectiva;


import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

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
}
