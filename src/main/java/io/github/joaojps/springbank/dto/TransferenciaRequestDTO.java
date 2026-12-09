package io.github.joaojps.springbank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransferenciaRequestDTO {

    @NotBlank(message = "Informe o número da conta de origem.")
    private String numeroContaOrigem;

    @NotNull(message = "O valor da transferência deve ser informado.")
    @Positive(message = "O valor da transferência deve ser maior que zero.")
    private BigDecimal valor;

    @NotBlank(message = "Informe o número da conta de destino.")
    private String numeroContaDestino;
}
