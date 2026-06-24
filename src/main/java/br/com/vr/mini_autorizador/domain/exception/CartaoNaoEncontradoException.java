package br.com.vr.mini_autorizador.domain.exception;

public class CartaoNaoEncontradoException extends RuntimeException {

    public CartaoNaoEncontradoException() {
        super("Cartão não encontrado");
    }
}
