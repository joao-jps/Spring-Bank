package io.github.joaojps.springbank.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transacoes")
@NoArgsConstructor
@Getter
public class Transacao {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false) // Nullable para impedir q este campo aceite valores null
    private TipoTransacao tipoTransacao;

    @Id
    @GeneratedValue
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7) // Gera um UUID para a transacao na versao UUIDv7
    private UUID id;

    @ManyToOne // Relacionamento entre Transacao e Conta, onde muitas transacao apontam para uma conta
    // Age como uma chave estrangeira (foreign key) no banco de dados, ou seja, uma coluna na tabela transacoes
    // que guarda o id da Conta, criando uma relaçao entre as tabelas
    @JoinColumn(name = "conta_origem_id", nullable = true)
    private Conta contaOrigem;

    @ManyToOne
    @JoinColumn(name = "conta_destino_id", nullable = true) // Define o nome da coluna que guarda a chave estrangeira no banco
    private Conta contaDestino;

    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal valor;

    @Column(updatable = false, nullable = false)
    private LocalDateTime dataHora;

    public Transacao(TipoTransacao tipoTransacao, Conta contaOrigem, Conta contaDestino, BigDecimal valor) {
        this.tipoTransacao = tipoTransacao;
        this.contaOrigem = contaOrigem;
        this.contaDestino = contaDestino;
        this.valor = valor;
        this.dataHora = LocalDateTime.now();
    }

}
