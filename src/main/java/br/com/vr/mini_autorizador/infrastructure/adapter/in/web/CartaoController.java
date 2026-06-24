package br.com.vr.mini_autorizador.infrastructure.adapter.in.web;

import br.com.vr.mini_autorizador.domain.exception.CartaoJaExisteException;
import br.com.vr.mini_autorizador.domain.exception.CartaoNaoEncontradoException;
import br.com.vr.mini_autorizador.domain.port.in.CriarCartaoUseCase;
import br.com.vr.mini_autorizador.domain.port.in.ObterSaldoUseCase;
import br.com.vr.mini_autorizador.infrastructure.adapter.in.web.dto.CartaoRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

@RestController
@RequestMapping("/cartoes")
public class CartaoController {

    private final CriarCartaoUseCase criarCartaoUseCase;
    private final ObterSaldoUseCase obterSaldoUseCase;

    public CartaoController(CriarCartaoUseCase criarCartaoUseCase, ObterSaldoUseCase obterSaldoUseCase) {
        this.criarCartaoUseCase = criarCartaoUseCase;
        this.obterSaldoUseCase = obterSaldoUseCase;
    }

    @PostMapping
    public ResponseEntity<CartaoRequest> criar(@Valid @RequestBody CartaoRequest request) {
        try {
            criarCartaoUseCase.criar(new CriarCartaoUseCase.Command(request.numeroCartao(), request.senha()));
            return ResponseEntity.status(CREATED).body(request);
        } catch (CartaoJaExisteException e) {
            return ResponseEntity.status(UNPROCESSABLE_ENTITY).body(request);
        }
    }

    @GetMapping("/{numeroCartao}")
    public ResponseEntity<BigDecimal> obterSaldo(@PathVariable String numeroCartao) {
        try {
            return ResponseEntity.ok(obterSaldoUseCase.obterSaldo(numeroCartao));
        } catch (CartaoNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
