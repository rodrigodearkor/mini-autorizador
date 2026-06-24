package br.com.vr.mini_autorizador.application.service;

import br.com.vr.mini_autorizador.domain.exception.AutorizacaoException;
import br.com.vr.mini_autorizador.domain.exception.AutorizacaoException.Motivo;
import br.com.vr.mini_autorizador.domain.exception.CartaoJaExisteException;
import br.com.vr.mini_autorizador.domain.exception.CartaoNaoEncontradoException;
import br.com.vr.mini_autorizador.domain.model.Cartao;
import br.com.vr.mini_autorizador.domain.port.in.CriarCartaoUseCase;
import br.com.vr.mini_autorizador.domain.port.in.ObterSaldoUseCase;
import br.com.vr.mini_autorizador.domain.port.in.RealizarTransacaoUseCase;
import br.com.vr.mini_autorizador.domain.port.out.CartaoRepositoryPort;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CartaoService implements CriarCartaoUseCase, ObterSaldoUseCase, RealizarTransacaoUseCase {

    private final CartaoRepositoryPort cartaoRepository;
    private final PasswordEncoder passwordEncoder;

    public CartaoService(CartaoRepositoryPort cartaoRepository, PasswordEncoder passwordEncoder) {
        this.cartaoRepository = cartaoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void criar(CriarCartaoUseCase.Command command) {
        cartaoRepository.findByNumeroCartao(command.numeroCartao())
                .ifPresent(c -> { throw new CartaoJaExisteException(); });

        var senhaHash = passwordEncoder.encode(command.senha());
        cartaoRepository.salvar(Cartao.novo(command.numeroCartao(), senhaHash));
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal obterSaldo(String numeroCartao) {
        return cartaoRepository.findByNumeroCartao(numeroCartao)
                .map(Cartao::saldo)
                .orElseThrow(CartaoNaoEncontradoException::new);
    }

    @Override
    @Retryable(includes = OptimisticLockingFailureException.class, maxRetries = 3)
    @Transactional
    public void realizar(RealizarTransacaoUseCase.Command command) {

        var cartao = cartaoRepository.findByNumeroCartao(command.numeroCartao())
                .orElseThrow(() -> new AutorizacaoException(Motivo.CARTAO_INEXISTENTE));

        Optional.of(cartao)
                .filter(c -> passwordEncoder.matches(command.senhaCartao(), c.senha()))
                .orElseThrow(() -> new AutorizacaoException(Motivo.SENHA_INVALIDA));

        cartaoRepository.debitar(
                Optional.of(cartao)
                        .filter(c -> c.temSaldoSuficiente(command.valor()))
                        .map(c -> c.debitar(command.valor()))
                        .orElseThrow(() -> new AutorizacaoException(Motivo.SALDO_INSUFICIENTE))
        );
    }
}
