package io.github.joaojps.springbank.dto;

import io.github.joaojps.springbank.model.Transacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class TransacaoResponseDTO {

    private final UUID id;
    private final String tipoTransacao;

    @NotBlank(message = "O número da conta deve ser informado corretamente.")
    @NotNull(message = "Formato incorreto, o número da conta deve ser informado")
    private final String numeroContaOrigem;

    @NotBlank(message = "O número da conta deve ser informado corretamente.")
    @NotNull(message = "Formato incorreto, o número da conta deve ser informado")
    private final String numeroContaDestino;


    @NotNull(message = "O valor é obrigatório e deve ser maior que 0.")
    @Positive
    private final BigDecimal valor;

    private final LocalDateTime dataHora;

    public TransacaoResponseDTO(Transacao transacao) {
        this.id = transacao.getId();
        this.tipoTransacao = transacao.getTipoTransacao().name();
        this.numeroContaOrigem = transacao.getContaOrigem().getNumeroConta();
        this.numeroContaDestino = transacao.getContaDestino().getNumeroConta();
        this.valor = transacao.getValor();
        this.dataHora = transacao.getDataHora();
    }
}
