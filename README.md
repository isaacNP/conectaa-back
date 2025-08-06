# Spring Boot 3 Project

Projeto Spring Boot 3 com Java 17, incluindo Spring Data JPA (PostgreSQL), Spring Security com JWT, Flyway e Docker.

## Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Security**
- **JWT (JSON Web Token)**
- **PostgreSQL**
- **Flyway**
- **Docker & Docker Compose**
- **Maven**
- **Swagger/OpenAPI 3** (Documentação da API)
- **Lombok** (Redução de código boilerplate)
- **Padrão DTO** (Data Transfer Objects)
- **JUnit 5 + Mockito** (Testes unitários)

## Roles e Permissões

O sistema implementa controle de acesso baseado em roles com as seguintes permissões:

### Role READ
- **Acesso permitido**:
  - Login no sistema
  - Listar e visualizar produtos
  - Visualizar dados administrativos
  - Acessar endpoints de leitura

- **Acesso negado**:
  - Todos os métodos POST, PUT, PATCH, DELETE (exceto login)
  - Criação, atualização e exclusão de produtos
  - Operações administrativas de modificação

### Role ADMIN
- **Acesso total** a todos os endpoints e operações
- Pode realizar todas as operações de READ
- Pode criar, atualizar e excluir produtos
- Pode executar operações administrativas
- Acesso completo ao sistema

## Configuração e Execução

### Pré-requisitos

- Docker e Docker Compose instalados
- Java 17 (opcional, se não usar Docker)

### Executar com Docker

1. Clone o repositório
2. Execute o comando:

docker-compose up --build

### Executar Localmente (sem Docker)

1. Certifique-se de ter PostgreSQL rodando localmente
2. Configure o banco de dados no `application.yml`
3. Execute:

./mvnw spring-boot:run

## Documentação da API (Swagger)

A API possui documentação com Swagger/OpenAPI 3.

### Acessar a Documentação

Após executar a aplicação, acesse:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

## Configuração CORS

O CORS está configurado para aceitar requisições de qualquer origem (`*`) com todos os métodos HTTP e headers.

## Banco de Dados

### PostgreSQL via Docker
- Host: `localhost`
- Port: `5432`
- Database: `conectaa`
- Username: `postgres`
- Password: `dataeasy`

### Migrações Flyway

As migrações são executadas automaticamente na inicialização da aplicação. Os scripts estão em `src/main/resources/db/migration/`.

- **V1**: Criação da tabela `users` com dados iniciais
- **V2**: Criação da tabela `products` com relacionamento para `users`

## Desenvolvimento

### Compilar o projeto
./mvnw clean compile

### Executar testes
./mvnw test

### Gerar JAR

./mvnw clean package

### Executar aplicação
./mvnw spring-boot:run