package io.github.joaojps.springbank.exceptions;

public class ContaNaoEncontradaException extends RuntimeException {
    public ContaNaoEncontradaException(String mensagem){
        super(mensagem);
    }
}
