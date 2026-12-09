# Springbank

Mini sistema bancário construído com Java e Spring Boot, como projeto de portfólio para aprendizado prático de backend, arquitetura em camadas e boas práticas de mercado.

## Objetivo

Simular as operações essenciais de um banco — criação de contas, depósito, saque, transferência e histórico de transações — usando um código simples, porém alinhado a práticas reais de desenvolvimento (arquitetura em camadas, segurança de credenciais, versionamento semântico, testes).

## Stack

- **Linguagem:** Java 17
- **Framework:** Spring Boot 4
- **Persistência:** Spring Data JPA / Hibernate
- **Banco de dados:** MySQL 8.0 (containerizado via Docker)
- **Build:** Maven
- **Boilerplate:** Lombok
- **IDE:** IntelliJ IDEA
- **Cliente SQL:** PopSQL

## Arquitetura

O projeto segue uma separação em camadas, cada uma com uma responsabilidade única:

```
model       → entidades JPA (representação das tabelas)
repository  → interfaces Spring Data JPA (acesso ao banco)
service     → regras de negócio
controller  → endpoints REST (porta de entrada HTTP)
dto         → objetos de transporte de dados (entrada/saída da API)
```

Uma requisição percorre sempre o mesmo caminho: `Controller → Service → Repository → Model`. Nenhuma camada "pula" a camada abaixo dela.

## Estado atual do projeto

### Concluído

- **Infraestrutura**
  - MySQL 8.0 rodando via Docker (porta local `3307`)
  - `application.yaml` importa as variáveis locais de `.env` (`DB_USERNAME` e `DB_PASSWORD`)
  - `.env` contém credenciais locais e é ignorado pelo Git; `.env.example` documenta os nomes das variáveis sem expor segredos
  - `.gitignore` configurado para proteger arquivos sensíveis

- **Domínio (`model`)**
  - `StatusConta` (enum): `ATIVA`, `BLOQUEADA`, `ENCERRADA`
  - `Conta` (entidade JPA): `id`, `numeroConta` (único), `nomeTitular`, `saldo` (`BigDecimal`, para evitar erros de arredondamento), `dataCriacao` (imutável), `dataEncerramento`, `status`
  - Setters aplicados seletivamente, protegendo campos que não deveriam ser alterados livremente (`id`, `saldo`, `dataCriacao`)

- **Persistência (`repository`)**
  - `ContaRepository`, estendendo `JpaRepository<Conta, Long>`

- **Regras de negócio (`service`)**
  - Criação e consulta de contas, depósitos, saques e transferências
  - Registro de depósitos, saques e transferências na entidade `Transacao`
  - Consulta do histórico de transferências enviadas e recebidas por conta
  - Transferências atômicas com `@Transactional` e proteção contra repetição com `Idempotency-Key`

- **API REST (`controller` + `dto`)**
  - Endpoints versionados sob `/api/v1`
  - `GET /api/v1/contas/{numeroConta}/transferencias`: lista transferências da conta, da mais recente para a mais antiga
  - A resposta do histórico usa `TransacaoResponseDTO`, sem expor diretamente a entidade JPA

### Próximos passos

- Tratamento global e específico de exceções
- Bean Validation nos DTOs de entrada
- Testes automatizados e verificação manual dos fluxos no Postman e no banco

## Intenções futuras

- **Operações bancárias centrais**
  - Depósito - concluído
  - Saque (com validação de saldo) - concluído
  - Transferência entre contas - concluído
  - Histórico de transações (nova entidade `Transacao`)

- **Qualidade e robustez**
  - Validação de entrada com Bean Validation (`@NotNull`, etc.)
  - Tratamento de exceções (respostas de erro padronizadas)
  - Testes automatizados (JUnit)

- **Infraestrutura e entrega**
  - Deploy na AWS
  - Documentação da API (ex: Swagger/OpenAPI)

- **Possível expansão**
  - Front-end simples consumindo a API (se houver tempo/interesse após o core estar sólido)


## Como configurar e iniciar localmente

1. Inicie um MySQL 8.0 local ou container Docker, acessível em `localhost:3307`, com o banco `banco_db` disponível.
2. Na raiz do projeto, copie `.env.example` para `.env` e preencha `DB_USERNAME` e `DB_PASSWORD` com as credenciais locais do MySQL. O arquivo `.env` é ignorado pelo Git e não deve ser commitado.
3. Inicie a aplicação pelo terminal:

   ```bash
   bash ./mvnw spring-boot:run
   ```

   No IntelliJ IDEA, também é possível iniciar a classe `SpringbankApplication`. Mantenha o diretório de trabalho da configuração de execução na raiz do projeto para que o Spring encontre o `.env`.

A aplicação inicia na porta `8080`. O Spring importa `.env` como configuração externa por meio de `spring.config.import` em `application.yaml`.

## Convenções do projeto

- Commits seguem [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `chore:`, etc.)
- Regras de negócio ficam isoladas na camada `service` — o `controller` nunca acessa o `repository` diretamente
- DTOs são usados para toda entrada/saída da API, evitando expor a estrutura interna das entidades
