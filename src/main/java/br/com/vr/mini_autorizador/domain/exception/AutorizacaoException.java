package br.com.vr.mini_autorizador.domain.exception;

public class AutorizacaoException extends RuntimeException {

    public enum Motivo {
        CARTAO_INEXISTENTE, SENHA_INVALIDA, SALDO_INSUFICIENTE
    }

    private final Motivo motivo;

    public AutorizacaoException(Motivo motivo) {
        super(motivo.name());
        this.motivo = motivo;
    }

    public Motivo getMotivo() {
        return motivo;
    }
}
