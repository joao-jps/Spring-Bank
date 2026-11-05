package io.github.joaojps.springbank.service;

import io.github.joaojps.springbank.dto.TransferenciaResponseDTO;
import io.github.joaojps.springbank.model.Conta;
import io.github.joaojps.springbank.model.IdempotencyKey;
import io.github.joaojps.springbank.model.TipoTransacao;
import io.github.joaojps.springbank.model.Transacao;
import io.github.joaojps.springbank.repository.IdempotencyKeyRepository;
import io.github.joaojps.springbank.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransferenciaService {

    private final ContaService contaService;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final TransacaoRepository transacaoRepository;
    private final ObjectMapper objectMapper;

    public TransferenciaService(ContaService contaService, IdempotencyKeyRepository idempotencyKeyRepository, TransacaoRepository transacaoRepository, ObjectMapper objectMapper) {
        this.contaService = contaService;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.transacaoRepository = transacaoRepository;
        this.objectMapper = objectMapper;
    }

    // Mantém saldo, histórico e idempotência no mesmo commit ou rollback.
    @Transactional
    public TransferenciaResponseDTO transferir(String numeroContaOrigem, BigDecimal valor, String numeroContaDestino, UUID chave) {

        // Consulta a chave antes da operação para evitar repetir uma transferência já processada.
        Optional<IdempotencyKey> registroExistente = idempotencyKeyRepository.findById(chave);

        if (registroExistente.isPresent()) {  // is present confirma se existe um registro ou não
            String json = registroExistente.get().getRespostaJson();   // extrai o JSON
            return objectMapper.readValue(json, TransferenciaResponseDTO.class);  // le o json e volta pra um objeto .class
        }

        // Carrega as duas contas que participarão da movimentação.
        Conta contaOrigem = contaService.buscarPorNumeroConta(numeroContaOrigem);
        Conta contaDestino = contaService.buscarPorNumeroConta(numeroContaDestino);

        //operação de débito primeiro para evitar problemas de saldo insuficiente
        // Debita primeiro; se não houver saldo, a exceção impede o crédito e o restante da operação.
        contaOrigem.debitar(valor);
        contaDestino.creditar(valor);

        contaService.salvar(contaOrigem);  // Persiste o débito da conta de origem.
        contaService.salvar(contaDestino);  // Persiste o crédito da conta de destino.

        // Registra origem, destino e valor no histórico, dentro da mesma transação do saldo.
        Transacao transacao = new Transacao(TipoTransacao.TRANSFERENCIA, contaOrigem, contaDestino, valor);
        transacaoRepository.save(transacao);

        // Monta a resposta devolvida ao cliente após a transferência.
        TransferenciaResponseDTO resposta = new TransferenciaResponseDTO();
        resposta.setMensagem("Transfêrencia realizada com sucesso!");
        resposta.setNumeroConta(contaOrigem.getNumeroConta());
        resposta.setSaldoAtual(contaOrigem.getSaldo());

        // Guarda a resposta para devolver o mesmo resultado em uma repetição da chave.
        String respostaJson = objectMapper.writeValueAsString(resposta);
        IdempotencyKey registro = new IdempotencyKey(chave, respostaJson);
        idempotencyKeyRepository.save(registro);

        return resposta;
    }
}
