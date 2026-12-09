package io.github.joaojps.springbank.service;

import io.github.joaojps.springbank.exceptions.ContaNaoEncontradaException;
import io.github.joaojps.springbank.model.Conta;
import io.github.joaojps.springbank.model.TipoTransacao;
import io.github.joaojps.springbank.model.Transacao;
import io.github.joaojps.springbank.repository.ContaRepository;
import io.github.joaojps.springbank.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service // Essa classe faz as funcionalidades da aplicação
public class ContaService {

    // Conecta a depêndencia ContaRepository para poder conversar com banco de dados
    private final ContaRepository contaRepository;
    private final TransacaoRepository transacaoRepository;

    public ContaService(ContaRepository contaRepository, TransacaoRepository transacaoRepository) {
        this.contaRepository = contaRepository;
        this.transacaoRepository = transacaoRepository;
    }

    public Conta criarConta(String nomeTitular, BigDecimal saldo) {

        Conta conta = new Conta(nomeTitular, saldo);
        conta.setNumeroConta(gerarNumeroConta());

        contaRepository.save(conta); //Salva a conta criada no banco de dados por meio da conversa JPA presente no ContaRepository
        return conta;
    }

    private String gerarNumeroConta() {
        Random random = new Random();
        int numeroConta = random.nextInt(100000, 1000000); // Gera numero identificador de conta de 6 dígitos
        return String.valueOf(numeroConta);
    }

    public Conta buscarPorId(Long id) {
        Optional<Conta> conta = contaRepository.findById(id);
        return conta.orElseThrow( () -> new ContaNaoEncontradaException("Conta não existente ou não encontrada." ));
    }

    public Conta buscarPorNumeroConta(String numeroConta) {
        Optional<Conta> conta = contaRepository.findByNumeroConta(numeroConta);
        return conta.orElseThrow( () -> new ContaNaoEncontradaException("Conta não existente ou não encontrada." ));
    }

    public List<Conta> listarContas() {
        return contaRepository.findAll();
    }

    @Transactional
    public Conta depositar(String numeroConta, BigDecimal valor) {
        Conta conta = buscarPorNumeroConta(numeroConta); // procura pelo numero da conta específica
        conta.creditar(valor); // credita o valor a essa conta
        contaRepository.save(conta);   // Salva a conta após os depósitos no banco de dados

        Transacao transacao = new Transacao(TipoTransacao.DEPOSITO, null, conta, valor);
        transacaoRepository.save(transacao);

        return conta;
    }

    @Transactional
    public Conta saque(String numeroConta, BigDecimal valor) {
        Conta conta = buscarPorNumeroConta(numeroConta);
        conta.debitar(valor);
        contaRepository.save(conta);

        Transacao transacao = new Transacao(TipoTransacao.SAQUE, conta, null, valor);
        transacaoRepository.save(transacao);

        return conta;
    }

    public Conta salvar(Conta conta) {
        return contaRepository.save(conta);
    }

}
