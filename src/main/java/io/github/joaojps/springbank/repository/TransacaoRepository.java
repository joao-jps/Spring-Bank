package io.github.joaojps.springbank.repository;

import io.github.joaojps.springbank.model.TipoTransacao;
import io.github.joaojps.springbank.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TransacaoRepository extends JpaRepository<Transacao, UUID> {

    // Busca transferências em que a conta aparece como origem ou destino, das mais recentes às antigas.
    @Query("""
            SELECT transacao FROM Transacao transacao
            LEFT JOIN transacao.contaOrigem origem
            LEFT JOIN transacao.contaDestino destino
            WHERE transacao.tipoTransacao = :tipo
              AND (origem.numeroConta = :numeroConta OR destino.numeroConta = :numeroConta)
            ORDER BY transacao.dataHora DESC
            """)
    List<Transacao> findTransferenciasDaConta(
            @Param("tipo") TipoTransacao tipo,
            @Param("numeroConta") String numeroConta
    );
}
