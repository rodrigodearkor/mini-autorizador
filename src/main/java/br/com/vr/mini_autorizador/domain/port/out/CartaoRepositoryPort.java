package br.com.vr.mini_autorizador.domain.port.out;

import br.com.vr.mini_autorizador.domain.model.Cartao;

import java.util.Optional;

public interface CartaoRepositoryPort {

    Optional<Cartao> findByNumeroCartao(String numeroCartao);

    Cartao salvar(Cartao cartao);

    void debitar(Cartao cartao);
}
