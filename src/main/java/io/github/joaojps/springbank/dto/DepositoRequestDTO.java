package io.github.joaojps.springbank.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DepositoRequestDTO {


    @NotNull(message = "Informe o valor do depósito.")
    @Positive(message = "O valor do depósito deve ser maior que zero.")
    private BigDecimal valor;

}
