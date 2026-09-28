package io.github.joaojps.springbank.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "idempotency_keys")
@Getter
@NoArgsConstructor
public class IdempotencyKey {

    @Id
    private UUID chave;

    @Column(nullable = false, updatable = false)
    private String respostaJson;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    public IdempotencyKey(UUID chave, String respostaJson) {
        this.chave = chave;
        this.respostaJson = respostaJson;
        this.dataCriacao = LocalDateTime.now();
    }
}