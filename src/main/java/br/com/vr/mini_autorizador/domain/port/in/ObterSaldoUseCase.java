package br.com.vr.mini_autorizador.domain.port.in;

import java.math.BigDecimal;

public interface ObterSaldoUseCase {

    BigDecimal obterSaldo(String numeroCartao);
}
