package br.com.vr.mini_autorizador.domain.port.in;

import java.math.BigDecimal;

public interface RealizarTransacaoUseCase {

    void realizar(Command command);

    record Command(String numeroCartao, String senhaCartao, BigDecimal valor) {}
}
