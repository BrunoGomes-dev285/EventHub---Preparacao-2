package br.edu.eventhub.dto;

import br.edu.eventhub.model.Inscricao;
import java.time.LocalDate;

public record InscricaoResponse(
        Long id,
        String nomeParticipante,
        String email,
        LocalDate dataInscricao,
        Long eventoId
) {
    public static InscricaoResponse from(Inscricao inscricao) {
        return new InscricaoResponse(
                inscricao.getId(),
                inscricao.getNomeParticipante(),
                inscricao.getEmail(),
                inscricao.getDataInscricao(),
                inscricao.getEvento().getId()
        );
    }
}