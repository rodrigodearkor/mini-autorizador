package br.com.vr.mini_autorizador.service;

import br.com.vr.mini_autorizador.application.service.CartaoService;
import br.com.vr.mini_autorizador.domain.exception.AutorizacaoException;
import br.com.vr.mini_autorizador.domain.exception.CartaoJaExisteException;
import br.com.vr.mini_autorizador.domain.exception.CartaoNaoEncontradoException;
import br.com.vr.mini_autorizador.domain.model.Cartao;
import br.com.vr.mini_autorizador.domain.port.in.CriarCartaoUseCase;
import br.com.vr.mini_autorizador.domain.port.in.RealizarTransacaoUseCase;
import br.com.vr.mini_autorizador.domain.port.out.CartaoRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static br.com.vr.mini_autorizador.domain.exception.AutorizacaoException.Motivo.CARTAO_INEXISTENTE;
import static br.com.vr.mini_autorizador.domain.exception.AutorizacaoException.Motivo.SALDO_INSUFICIENTE;
import static br.com.vr.mini_autorizador.domain.exception.AutorizacaoException.Motivo.SENHA_INVALIDA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartaoServiceTest {

    private static final String NUMERO_CARTAO = "6549873025634501";
    private static final String SENHA = "1234";
    private static final String SENHA_HASH = "$2a$10$hash";

    @Mock
    private CartaoRepositoryPort cartaoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CartaoService service;

    @Test
    void criar_deveSalvarCartaoComSaldoInicialESenhaHasheada() {
        when(cartaoRepository.findByNumeroCartao(NUMERO_CARTAO)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(SENHA)).thenReturn(SENHA_HASH);
        when(cartaoRepository.salvar(any())).thenAnswer(inv -> inv.getArgument(0));

        service.criar(new CriarCartaoUseCase.Command(NUMERO_CARTAO, SENHA));

        verify(cartaoRepository).salvar(new Cartao(NUMERO_CARTAO, SENHA_HASH, Cartao.SALDO_INICIAL));
    }

    @Test
    void criar_deveLancarExcecao_quandoCartaoJaExiste() {
        var cartaoExistente = new Cartao(NUMERO_CARTAO, SENHA_HASH, Cartao.SALDO_INICIAL);
        when(cartaoRepository.findByNumeroCartao(NUMERO_CARTAO)).thenReturn(Optional.of(cartaoExistente));

        assertThatThrownBy(() -> service.criar(new CriarCartaoUseCase.Command(NUMERO_CARTAO, SENHA)))
                .isInstanceOf(CartaoJaExisteException.class);

        verify(cartaoRepository, never()).salvar(any());
    }

    @Test
    void obterSaldo_deveRetornarSaldo_quandoCartaoExiste() {
        var saldo = new BigDecimal("350.00");
        var cartao = new Cartao(NUMERO_CARTAO, SENHA_HASH, saldo);
        when(cartaoRepository.findByNumeroCartao(NUMERO_CARTAO)).thenReturn(Optional.of(cartao));

        var resultado = service.obterSaldo(NUMERO_CARTAO);

        assertThat(resultado).isEqualByComparingTo(saldo);
    }

    @Test
    void obterSaldo_deveLancarExcecao_quandoCartaoNaoExiste() {
        when(cartaoRepository.findByNumeroCartao(NUMERO_CARTAO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obterSaldo(NUMERO_CARTAO))
                .isInstanceOf(CartaoNaoEncontradoException.class);
    }

    @Test
    void realizar_deveDebitarSaldo_quandoTransacaoValida() {
        var valor = new BigDecimal("100.00");
        var cartao = new Cartao(NUMERO_CARTAO, SENHA_HASH, Cartao.SALDO_INICIAL);
        when(cartaoRepository.findByNumeroCartao(NUMERO_CARTAO)).thenReturn(Optional.of(cartao));
        when(passwordEncoder.matches(SENHA, SENHA_HASH)).thenReturn(true);
        doNothing().when(cartaoRepository).debitar(any());

        service.realizar(new RealizarTransacaoUseCase.Command(NUMERO_CARTAO, SENHA, valor));

        verify(cartaoRepository).debitar(new Cartao(NUMERO_CARTAO, SENHA_HASH, new BigDecimal("400.00")));
    }

    @Test
    void realizar_deveLancarCartaoInexistente_quandoCartaoNaoExiste() {
        when(cartaoRepository.findByNumeroCartao(NUMERO_CARTAO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.realizar(new RealizarTransacaoUseCase.Command(NUMERO_CARTAO, SENHA, BigDecimal.TEN)))
                .isInstanceOf(AutorizacaoException.class)
                .extracting(e -> ((AutorizacaoException) e).getMotivo())
                .isEqualTo(CARTAO_INEXISTENTE);
    }

    @Test
    void realizar_deveLancarSenhaInvalida_quandoSenhaErrada() {
        var cartao = new Cartao(NUMERO_CARTAO, SENHA_HASH, Cartao.SALDO_INICIAL);
        when(cartaoRepository.findByNumeroCartao(NUMERO_CARTAO)).thenReturn(Optional.of(cartao));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThatThrownBy(() -> service.realizar(new RealizarTransacaoUseCase.Command(NUMERO_CARTAO, "errada", BigDecimal.TEN)))
                .isInstanceOf(AutorizacaoException.class)
                .extracting(e -> ((AutorizacaoException) e).getMotivo())
                .isEqualTo(SENHA_INVALIDA);
    }

    @Test
    void realizar_deveLancarSaldoInsuficiente_quandoSaldoInsuficiente() {
        var cartao = new Cartao(NUMERO_CARTAO, SENHA_HASH, new BigDecimal("5.00"));
        when(cartaoRepository.findByNumeroCartao(NUMERO_CARTAO)).thenReturn(Optional.of(cartao));
        when(passwordEncoder.matches(SENHA, SENHA_HASH)).thenReturn(true);

        assertThatThrownBy(() -> service.realizar(new RealizarTransacaoUseCase.Command(NUMERO_CARTAO, SENHA, BigDecimal.TEN)))
                .isInstanceOf(AutorizacaoException.class)
                .extracting(e -> ((AutorizacaoException) e).getMotivo())
                .isEqualTo(SALDO_INSUFICIENTE);
    }

    @Test
    void realizar_devePropagrarExcecao_quandoDebitar_lancaOptimisticLockingFailure() {
        var cartao = new Cartao(NUMERO_CARTAO, SENHA_HASH, Cartao.SALDO_INICIAL);
        when(cartaoRepository.findByNumeroCartao(NUMERO_CARTAO)).thenReturn(Optional.of(cartao));
        when(passwordEncoder.matches(SENHA, SENHA_HASH)).thenReturn(true);
        doThrow(OptimisticLockingFailureException.class).when(cartaoRepository).debitar(any());

        assertThatThrownBy(() -> service.realizar(new RealizarTransacaoUseCase.Command(NUMERO_CARTAO, SENHA, BigDecimal.TEN)))
                .isInstanceOf(OptimisticLockingFailureException.class);
    }
}
