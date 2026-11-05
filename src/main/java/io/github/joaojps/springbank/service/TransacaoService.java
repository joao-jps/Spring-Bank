package io.github.joaojps.springbank.service;

import io.github.joaojps.springbank.dto.TransacaoResponseDTO;
import io.github.joaojps.springbank.model.TipoTransacao;
import io.github.joaojps.springbank.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransacaoService {

    private final ContaService contaService;
    private final TransacaoRepository transacaoRepository;

    public TransacaoService(ContaService contaService, TransacaoRepository transacaoRepository) {
        this.contaService = contaService;
        this.transacaoRepository = transacaoRepository;
    }

    @Transactional(readOnly = true)
    public List<TransacaoResponseDTO> listarTransferenciasDaConta(String numeroConta) {
        // Confirma que a conta existe antes de consultar o extrato.
        contaService.buscarPorNumeroConta(numeroConta);

        // Retorna as transferências enviadas e recebidas em um formato próprio da API.
        return transacaoRepository.findTransferenciasDaConta(TipoTransacao.TRANSFERENCIA, numeroConta)
                //.stream() Processa e passa por cada transacao encontrada da conta
                .stream()
                //.map() Transforma cada transacao encontrada em TransacaoResponseDTO
                .map(TransacaoResponseDTO::new)
                .toList(); // Monta a lista final com as transações da conta
    }
}
