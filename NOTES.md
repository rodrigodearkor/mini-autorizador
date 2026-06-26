# Notas de Arquitetura

O projeto adota **Arquitetura Hexagonal** (Ports & Adapters), conforme descrito neste [post da ThoughtWorks](https://www.thoughtworks.com/en-br/insights/blog/architecture/hexagonal-architecture-explained-practical-example).

A ideia central é isolar a lógica de negócio de qualquer detalhe de infraestrutura, organizando o código em três camadas:

- **Domain** — modelo (`Cartao`) e exceções de negócio. Não depende de nada externo.
- **Application** — `CartaoService` orquestra os casos de uso implementando as interfaces de entrada (`CriarCartaoUseCase`, `ObterSaldoUseCase`, `RealizarTransacaoUseCase`).
- **Infrastructure** — adapters que conectam o mundo externo ao núcleo:
  - *Driving* (entrada): controllers REST (`CartaoController`, `TransacaoController`).
  - *Driven* (saída): `CartaoJpaAdapter` implementa `CartaoRepositoryPort` usando Spring Data JPA.

As **ports** são interfaces puras definidas no domínio; os **adapters** vivem na infraestrutura e podem ser trocados sem tocar na lógica de negócio.
