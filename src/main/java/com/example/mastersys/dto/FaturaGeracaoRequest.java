package com.example.mastersys.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record FaturaGeracaoRequest(
        @NotNull(message = "O ID da matrícula é obrigatório.")
        @Positive(message = "O ID da matrícula deve ser maior que zero.")
        Long matriculaId,
        @NotNull(message = "A data de vencimento é obrigatória.")
        LocalDate dataVencimento
) {
}
