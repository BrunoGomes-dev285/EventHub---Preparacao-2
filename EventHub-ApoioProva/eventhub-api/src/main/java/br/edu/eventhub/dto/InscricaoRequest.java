package br.edu.eventhub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record InscricaoRequest(
        @NotBlank String nomeParticipante,
        @NotBlank @Email String email
) {}