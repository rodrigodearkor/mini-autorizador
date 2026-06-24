package br.com.vr.mini_autorizador.domain.model;

import java.math.BigDecimal;

public record Cartao(String numeroCartao, String senha, BigDecimal saldo) {

    public static final BigDecimal SALDO_INICIAL = new BigDecimal("500.00");

    public static Cartao novo(String numeroCartao, String senhaHash) {
        return new Cartao(numeroCartao, senhaHash, SALDO_INICIAL);
    }

    public Cartao debitar(BigDecimal valor) {
        return new Cartao(numeroCartao, senha, saldo.subtract(valor));
    }

    public boolean temSaldoSuficiente(BigDecimal valor) {
        return saldo.compareTo(valor) >= 0;
    }
}
