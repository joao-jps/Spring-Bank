package io.github.joaojps.springbank.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Traduz uma conta inexistente para HTTP 404 e um corpo JSON claro.
    @ExceptionHandler(ContaNaoEncontradaException.class)
    public ProblemDetail tratarContaNaoEncontrada() {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Conta não encontrada ou inexistente, verifique e tente novamente");
        problema.setTitle("Conta não encontrada");

        return problema;
    }

    // Saldo insuficiente significa que a operação solicitada não pode ser feita.
    @ExceptionHandler(SaldoInsuficienteException.class)
    public ProblemDetail tratarSaldoInsuficiente() {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "O saldo disponível não cobre o valor solicitado, verifique e tente novamente");
        problema.setTitle("Saldo insuficiente");

        return problema;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)  // Metodo geral utilizado pelo Spring em caso de falha de validação
    public ProblemDetail tratarDadosInvalidos(MethodArgumentNotValidException exception) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Revise os campos indicados.");
        problema.setTitle("Dados inválidos");

        var errosDeCampo = exception.getBindingResult() //Captura as informações do objeto
                .getFieldErrors() //Captura os campos onde houveram erros
                .stream() //Percorre todos os erros
                .map(erro -> Map.of(
                        "campo", erro.getField(),
                        "mensagem", erro.getDefaultMessage()
                ))  //Map agrupa os erros em um mapa com o nome do campo e a mensagem
                .toList();  // retorna a lista de erros completa

        problema.setProperty("errors", errosDeCampo); // Anexa a Lista ao objeto problema

        return problema;
    }

}
