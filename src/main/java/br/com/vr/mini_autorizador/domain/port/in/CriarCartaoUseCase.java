package br.com.vr.mini_autorizador.domain.port.in;

public interface CriarCartaoUseCase {

    void criar(Command command);

    record Command(String numeroCartao, String senha) {}
}
