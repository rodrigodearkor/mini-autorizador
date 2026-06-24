package br.com.vr.mini_autorizador.domain.exception;

public class CartaoJaExisteException extends RuntimeException {

    public CartaoJaExisteException() {
        super("Cartão já existe");
    }
}
