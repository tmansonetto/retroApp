# RetroApp

> Plataforma web para conduzir **retrospectivas Scrum** em equipe, com colunas, cartões, votação e plano de ação. Inspirada no EasyRetro e construída com **Java e Spring Boot**.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)

<!-- Ajuste as versões dos badges para as que você realmente usa. -->

---

## Sobre o projeto

Trabalho com Scrum e gestão de projetos, e a retrospectiva é uma das cerimônias que mais acompanho de perto. O RetroApp nasceu da junção de duas coisas: conhecer bem o problema de negócio e querer consolidar, na prática, minha atuação como desenvolvedor Java.

O objetivo não é apenas "fazer funcionar", e sim construir um backend com práticas de projeto real: versionamento de banco, validação, testes, segurança, comunicação em tempo real, mensageria e deploy.

> **Status:** o projeto está em desenvolvimento ativo, organizado em sprints. A seção [Roadmap](#roadmap) mostra exatamente o que já foi entregue e o que está planejado. Este README é atualizado a cada sprint concluída.

---

## Funcionalidades

Legenda: ✅ entregue · 🚧 em andamento · ⬜ planejado

- ⬜ Criar, listar, editar e excluir retrospectivas
- ⬜ Colunas configuráveis por retrospectiva
- ⬜ Cartões por coluna, com opção de anonimato
- ⬜ Votação nos cartões
- ⬜ Itens de ação com responsável e status
- ⬜ Login e acesso à retrospectiva por código de convite
- ⬜ Atualização em tempo real entre os participantes
- ⬜ Integração com outro sistema por mensageria (Mini-Jira)
- ⬜ Documentação interativa da API (OpenAPI/Swagger)

---

## Stack

| Camada | Tecnologia | Situação |
|---|---|---|
| Linguagem | Java 21 | 🚧 |
| Framework | Spring Boot (Web, Data JPA, Validation, Actuator) | 🚧 |
| Banco de dados | PostgreSQL 16 em container Docker | 🚧 |
| Migrations | Flyway | 🚧 |
| Build | Maven | 🚧 |
| Documentação da API | springdoc-openapi | ⬜ |
| Segurança | Spring Security + JWT | ⬜ |
| Tempo real | WebSocket (STOMP) | ⬜ |
| Mensageria | RabbitMQ ou Kafka | ⬜ |
| Testes | JUnit 5, Mockito, Testcontainers | ⬜ |
| Observabilidade | Actuator + Micrometer/Prometheus | ⬜ |

---

## Arquitetura

API REST organizada em camadas, com responsabilidades separadas:

```
Controller  →  Service  →  Repository  →  PostgreSQL
(HTTP/DTO)     (regras)     (JPA)
```

- **Controller**: recebe e valida a requisição, devolve DTOs (as entidades não vazam para a API).
- **Service**: concentra as regras de negócio e as transações.
- **Repository**: acesso a dados com Spring Data JPA.
- **Migrations**: o schema é versionado com Flyway; o Hibernate apenas valida, nunca cria tabelas.

### Modelo de domínio (planejado)

```mermaid
erDiagram
    RETROSPECTIVA ||--o{ COLUNA : possui
    COLUNA ||--o{ CARTAO : contem
    CARTAO ||--o{ VOTO : recebe
    RETROSPECTIVA ||--o{ ITEM_ACAO : gera
    USUARIO ||--o{ CARTAO : escreve
    USUARIO ||--o{ VOTO : registra
```

<!-- Atualize o diagrama se o modelo final mudar. -->

---

## Como executar

### Pré-requisitos

- JDK 21
- Docker e Docker Compose
- Maven (ou o wrapper `mvnw` incluído no projeto)

### Passo a passo

```bash
# 1. Clonar o repositório
git clone https://github.com/tmansonetto/retroApp.git
cd retroApp

# 2. Subir o banco de dados
docker compose up -d

# 3. Executar a aplicação
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Verificar se está no ar:

```
GET http://localhost:8080/actuator/health
```

<!-- Quando a Sprint 3 for concluída, acrescente o link do Swagger UI aqui. -->

---

## Decisões técnicas

| Decisão | Motivo |
|---|---|
| **Flyway** para o schema | O banco passa a ter histórico versionado no Git, reproduzível em qualquer ambiente. |
| **PostgreSQL** em vez de H2 | Comportamento idêntico ao de produção desde o desenvolvimento. |
| **DTOs separados das entidades** | Evita expor o modelo de persistência e permite evoluir a API sem quebrar o banco. |
| **Bean Validation** | Rejeita dados inválidos na borda, com respostas de erro padronizadas. |
| **Spring Security só na Sprint 4** | Segurança entra quando já existe um domínio estável para proteger. |
| **Testcontainers** nos testes de integração | Testes rodam contra um PostgreSQL real, não contra um substituto. |

<!-- Registre aqui novas decisões importantes conforme o projeto evolui. -->

---

## Qualidade

- Commits pequenos e descritivos
- Testes unitários e de integração
- Cobertura de testes medida com JaCoCo
- Definition of Done aplicada em cada história (veja o backlog do projeto)

---

## Roadmap

| Sprint | Tema | Situação |
|---|---|---|
| 0 | Fundação: projeto, GitHub, Docker Compose, versionamento do banco, health check | 🚧 |
| 1 | CRUD de retrospectivas | ⬜ |
| 2 | Colunas e cartões | ⬜ |
| 3 | Votos, itens de ação e documentação da API | ⬜ |
| 4 | Segurança: login e código de convite | ⬜ |
| 5 | Tempo real | ⬜ |
| 6 | Mensageria e integração com o Mini-Jira | ⬜ |
| 7 | Qualidade e deploy | ⬜ |

---

## Capturas de tela

<!-- Quando houver front-end ou Swagger, adicione imagens aqui:
![Swagger UI](docs/swagger.png)
-->

*Em breve.*

---

## Autor

**Thiago Mansonetto**
Scrum Master e gerente de projetos em transição para desenvolvimento Java.

- GitHub: [@tmansonetto](https://github.com/tmansonetto)
<!-- - LinkedIn: adicione o link do seu perfil -->

---

## Licença

Distribuído sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.

<!-- Crie o arquivo LICENSE pelo GitHub (Add file → Create new file → LICENSE) para o link funcionar. -->
