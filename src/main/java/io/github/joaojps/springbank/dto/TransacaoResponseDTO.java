package io.github.joaojps.springbank.dto;

import io.github.joaojps.springbank.model.Transacao;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class TransacaoResponseDTO {

    private final UUID id;
    private final String tipoTransacao;
    private final String numeroContaOrigem;
    private final String numeroContaDestino;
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
