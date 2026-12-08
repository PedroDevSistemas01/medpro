# MedPro

Sistema de gerenciamento de consultas médicas desenvolvido com Java e Spring Boot.

## Responsável pelo projeto

**Pedro Emílio Scarltato Basso**

## Tecnologias utilizadas

- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- MySQL / PostgreSQL
- Flyway
- Maven
- Docker

## Organização do projeto

- `controller`: recebe as requisições da API.
- `model`: contém as entidades e os objetos usados para transportar dados.
- `repository`: faz o acesso ao banco de dados.
- `service`: concentra as regras de negócio.
- `infra`: configurações de segurança e tratamento de erros.

## Executar o projeto

1. Configure os dados do banco no arquivo `src/main/resources/application.properties`.
2. Abra um terminal na pasta do projeto.
3. Execute:

```bash
./mvnw spring-boot:run
```

No Windows, use:

```bat
mvnw.cmd spring-boot:run
```

Confira as configurações do banco antes de iniciar a aplicação.
