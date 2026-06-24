package br.com.vr.mini_autorizador.infrastructure.adapter.in.web;

import br.com.vr.mini_autorizador.domain.exception.AutorizacaoException;
import br.com.vr.mini_autorizador.domain.port.in.RealizarTransacaoUseCase;
import br.com.vr.mini_autorizador.infrastructure.adapter.in.web.dto.TransacaoRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/transacoes")
public class TransacaoController {

    private final RealizarTransacaoUseCase realizarTransacaoUseCase;

    public TransacaoController(RealizarTransacaoUseCase realizarTransacaoUseCase) {
        this.realizarTransacaoUseCase = realizarTransacaoUseCase;
    }

    @PostMapping
    public ResponseEntity<String> realizar(@Valid @RequestBody TransacaoRequest request) {
        try {
            realizarTransacaoUseCase.realizar(new RealizarTransacaoUseCase.Command(
                    request.numeroCartao(), request.senhaCartao(), request.valor()));
            return ResponseEntity.status(HttpStatus.CREATED).body("OK");
        } catch (AutorizacaoException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMotivo().name());
        }
    }
}
