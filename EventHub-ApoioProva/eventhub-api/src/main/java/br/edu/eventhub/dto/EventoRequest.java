package br.edu.eventhub.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record EventoRequest(
        @NotBlank @Size(min = 3) String nome,
        @NotBlank String descricao,
        @NotNull @FutureOrPresent LocalDate data,
        @NotNull @Positive Integer capacidade,
        @NotBlank String local
) {}