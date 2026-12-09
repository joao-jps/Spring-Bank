package io.github.joaojps.springbank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ContaRequestDTO { // Data Transfer Object, existe para o controller receber o JSON e convertelo em objeto java

    @NotBlank(message = "Nome do titular é obrigatório")  // Rejeito valor nulo, vazio ou formado apenas por espaços
    private String nomeTitular;

    @NotNull(message = "Saldo deve ser informado.")
    @PositiveOrZero(message = "O saldo inicial não pode ser negativo.")
    private BigDecimal saldo;

}
