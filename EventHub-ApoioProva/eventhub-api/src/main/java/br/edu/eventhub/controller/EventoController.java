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
@RequestMapping("/api/eventos")
public class EventoController {
    private final EventoService service;

    //Get para listar
    @GetMapping
    public List<EventoResponse> listar() {
        return service.listar().stream().map(EventoResponse::from).toList();
    }

    //Post para cadastrar
    @PostMapping
    public ResponseEntity<EventoResponse> cadastrar(
            @Valid @RequestBody EventoRequest request) {
        EventoResponse resposta = EventoResponse.from(service.cadastrar(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    //Get por id
    @GetMapping("/{id}")
    public EventoResponse buscarPorId(@PathVariable Long id) {
        return EventoResponse.from(service.buscarPorId(id));
    }

    //Put por id
    @PutMapping("/{id}")
    public EventoResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody EventoRequest request) {
        return EventoResponse.from(service.atualizar(id, request));
    }

    //Delete po id
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }


}
