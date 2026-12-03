package br.edu.eventhub.dto;

import br.edu.eventhub.model.Evento;
import java.time.LocalDate;

public record EventoResponse(
        Long id,
        String nome,
        String descricao,
        LocalDate data,
        Integer capacidade,
        String local
) {
    public static EventoResponse from(Evento evento) {
        return new EventoResponse(
                evento.getId(),
                evento.getNome(),
                evento.getDescricao(),
                evento.getData(),
                evento.getCapacidade(),
                evento.getLocal()
        );
    }
}