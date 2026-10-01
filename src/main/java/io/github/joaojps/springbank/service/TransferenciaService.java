package io.github.joaojps.springbank.service;

import io.github.joaojps.springbank.dto.TransferenciaResponseDTO;
import io.github.joaojps.springbank.model.Conta;
import io.github.joaojps.springbank.model.IdempotencyKey;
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

    @Transactional
    public TransferenciaResponseDTO transferir(String numeroContaOrigem, BigDecimal valor, String numeroContaDestino, UUID chave) {

        Optional<IdempotencyKey> registroExistente = idempotencyKeyRepository.findById(chave);

        if (registroExistente.isPresent()) {  // is presente confirma se existe um registro ou não
            String json = registroExistente.get().getRespostaJson();   // extrai o JSON
            return objectMapper.readValue(json, TransferenciaResponseDTO.class);  // le o json e volta pra um objeto .class
        }

        Conta contaOrigem = contaService.buscarPorNumeroConta(numeroContaOrigem);
        Conta contaDestino = contaService.buscarPorNumeroConta(numeroContaDestino);

        //operação de débito primeiro para evitar problemas de saldo insuficiente
        contaOrigem.debitar(valor);
        contaDestino.creditar(valor);

        contaService.salvar(contaOrigem);  // Debita o dinheiro da conta de quem transfere
        contaService.salvar(contaDestino);  // Credita o dinheiro na conta de quem recebe a transferência

        //Retorno para quem faz a transferência
        TransferenciaResponseDTO resposta = new TransferenciaResponseDTO();
        resposta.setMensagem("Transfêrencia realizada com sucesso!");
        resposta.setNumeroConta(contaOrigem.getNumeroConta());
        resposta.setSaldoAtual(contaOrigem.getSaldo());

        String respostaJson = objectMapper.writeValueAsString(resposta);
        IdempotencyKey registro = new IdempotencyKey(chave, respostaJson);
        idempotencyKeyRepository.save(registro);

        return resposta;
    }
}
