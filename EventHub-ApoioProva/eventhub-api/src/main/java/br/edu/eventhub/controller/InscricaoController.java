package br.edu.eventhub.controller;

import br.edu.eventhub.dto.*;
import br.edu.eventhub.model.*;
import br.edu.eventhub.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController @RequiredArgsConstructor
public class InscricaoController {
    private final InscricaoService service;

    //Listar Inscricoes por evento com GET
    @GetMapping("/api/eventos/{id}/inscricoes")
    public List<InscricaoResponse> listarPorEvento(@PathVariable Long id) {
        return service.listarPorEvento(id).stream()
                .map(InscricaoResponse::from)
                .toList();
    }

    //Inscrever uma incricao com o POST
    @PostMapping("/api/eventos/{id}/inscricoes")
    public ResponseEntity<InscricaoResponse> inscrever(
            @PathVariable Long id,
            @Valid @RequestBody InscricaoRequest request) {
        InscricaoResponse resposta =
                InscricaoResponse.from(service.inscrever(id, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    //Cancelar uma incricao com DELETE
    @DeleteMapping("/api/inscricoes/{id}")
    public ResponseEntity<Void> cancelar (@PathVariable Long id) {
        service.cancelar(id);
        return ResponseEntity.noContent().build();
    }

}