package br.com.vr.mini_autorizador.infrastructure.adapter.out.persistence;

import br.com.vr.mini_autorizador.domain.model.Cartao;
import br.com.vr.mini_autorizador.domain.port.out.CartaoRepositoryPort;
import br.com.vr.mini_autorizador.infrastructure.adapter.out.persistence.entity.CartaoEntity;
import br.com.vr.mini_autorizador.infrastructure.adapter.out.persistence.repository.CartaoJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CartaoJpaAdapter implements CartaoRepositoryPort {

    private final CartaoJpaRepository jpaRepository;

    public CartaoJpaAdapter(CartaoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Cartao> findByNumeroCartao(String numeroCartao) {
        return jpaRepository.findByNumeroCartao(numeroCartao).map(this::toDomain);
    }

    @Override
    public Cartao salvar(Cartao cartao) {
        return toDomain(jpaRepository.save(new CartaoEntity(cartao.numeroCartao(), cartao.senha(), cartao.saldo())));
    }

    @Override
    public void debitar(Cartao cartao) {
        jpaRepository.findByNumeroCartao(cartao.numeroCartao())
                .ifPresent(entity -> {
                    entity.setSaldo(cartao.saldo());
                    jpaRepository.save(entity);
                });
    }

    private Cartao toDomain(CartaoEntity entity) {
        return new Cartao(entity.getNumeroCartao(), entity.getSenha(), entity.getSaldo());
    }
}
