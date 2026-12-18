# RetroApp

> Plataforma web para conduzir **retrospectivas Scrum** em equipe, com colunas, cartões, votação e plano de ação. Inspirada no EasyRetro e construída com **Java e Spring Boot**.

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-336791?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)

---

## Sobre o projeto

Trabalho com Scrum e gestão de projetos, e a retrospectiva é uma das cerimônias que mais acompanho de perto. O RetroApp nasceu da junção de duas coisas: conhecer bem o problema de negócio e querer consolidar, na prática, minha atuação como desenvolvedor Java.

O objetivo não é apenas "fazer funcionar", e sim construir um backend com práticas de projeto real: versionamento de banco, validação, testes, segurança, comunicação em tempo real, mensageria e deploy.

> **Status:** o projeto está em desenvolvimento ativo, organizado em sprints. A seção [Roadmap](#roadmap) mostra exatamente o que já foi entregue e o que está planejado. Este README é atualizado a cada sprint concluída.

---

## Funcionalidades

Legenda: ✅ entregue · 🚧 em andamento · ⬜ planejado

- 🚧 Criar, listar, editar e excluir retrospectivas (criar com configurações, listar, detalhar e encerrar entregues)
- 🚧 Colunas configuráveis por retrospectiva (modelos prontos na criação entregues)
- 🚧 Cartões por coluna, com participante anônimo por padrão e apelido opcional (criação de cartão entregue)
- ⬜ Votação nos cartões
- ⬜ Itens de ação com responsável e status
- 🚧 Login do administrador e acesso dos participantes por link exclusivo (link exclusivo entregue)
- ⬜ Atualização em tempo real entre os participantes
- ⬜ Integração com outro sistema por mensageria (Mini-Jira)
- ⬜ Documentação interativa da API (OpenAPI/Swagger)

---

## Stack

| Camada | Tecnologia | Situação |
|---|---|---|
| Linguagem | Java 25 | ✅ |
| Framework | Spring Boot 4 (Web MVC, Data JPA, Validation, Actuator) | ✅ |
| Banco de dados | PostgreSQL 17 em container Docker | ✅ |
| Migrations | Flyway | ✅ |
| Build | Maven | ✅ |
| Documentação da API | springdoc-openapi | ⬜ |
| Segurança | Spring Security + JWT | ⬜ |
| Tempo real | WebSocket (STOMP) | ⬜ |
| Mensageria | RabbitMQ ou Kafka | ⬜ |
| Testes | JUnit 5, Mockito, Testcontainers | 🚧 |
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
- **Migrations**: o schema é versionado com Flyway; o Hibernate não cria nem altera tabelas.

### Modelo de domínio (planejado)

```mermaid
erDiagram
    RETROSPECTIVA ||--|| CONFIGURACAO : "é configurada por"
    RETROSPECTIVA ||--o{ COLUNA : possui
    RETROSPECTIVA ||--o{ PARTICIPANTE : recebe
    COLUNA ||--o{ CARTAO : contem
    PARTICIPANTE ||--o{ CARTAO : escreve
    PARTICIPANTE ||--o{ VOTO : registra
    CARTAO ||--o{ VOTO : recebe
    CARTAO ||--o{ ITEM_ACAO : origina

    RETROSPECTIVA {
        int id PK
        string titulo
        string status
        string codigo_acesso UK "vai no link exclusivo"
    }
    CONFIGURACAO {
        int max_votos_por_participante
        boolean cartoes_ocultos
        boolean votacao_habilitada
        boolean contagem_votos_visivel
    }
    PARTICIPANTE {
        int id PK
        string identificador_secreto UK
        string apelido "opcional"
    }
    ITEM_ACAO {
        string descricao
        string responsavel
        date prazo
    }
```

- **Administrador**: não aparece no diagrama porque não é uma tabela. Existe um único administrador, com credenciais vindas de configuração externa.
- **Participante**: não tem cadastro. É criado na primeira ação pelo link da retrospectiva e reconhecido depois pelo `identificador_secreto`, que liga a ele os cartões e votos. Esse identificador nunca é exposto a outras pessoas.
- **Link de acesso**: usa o `codigo_acesso`, que não pode ser adivinhado. O participante nunca usa o `id` numérico da retrospectiva.
- **Configuração**: guarda as regras definidas pelo administrador ao criar a retro (limite de votos, cartões ocultos, votação habilitada e contagem de votos visível).

---

## Como executar

### Pré-requisitos

- JDK 25
- Docker e Docker Compose
- Maven (ou o wrapper `mvnw` incluído no projeto)

### Passo a passo

**1. Clonar o repositório**

```bash
git clone https://github.com/tmansonetto/retroApp.git
cd retroApp
```

**2. Criar o `.env` e definir a senha do banco**

Copie o arquivo de exemplo e troque o valor de `DB_PASSWORD` por uma senha sua:

```bash
cp .env.example .env          # Windows (PowerShell): Copy-Item .env.example .env
```

```properties
DB_PASSWORD=sua_senha_aqui
```

O `.env` está no `.gitignore` e não deve ser commitado.

**3. Subir o banco de dados**

```bash
docker compose up -d
```

O Docker Compose lê a `DB_PASSWORD` do `.env` e sobe um PostgreSQL na porta **5433**. Para conferir se o banco está pronto, rode `docker compose ps`: o container `retroapp-postgres` deve aparecer como `healthy`.

**4. Definir a `DB_PASSWORD` no terminal e executar a aplicação**

O Spring Boot não lê o `.env`, então a variável também precisa estar definida no terminal (ou na configuração de execução da IDE), com a mesma senha do `.env`:

```bash
# Linux/macOS/Git Bash
export DB_PASSWORD=sua_senha_aqui
./mvnw spring-boot:run
```

```powershell
# Windows (PowerShell)
$env:DB_PASSWORD = "sua_senha_aqui"
.\mvnw.cmd spring-boot:run
```

Verificar se está no ar:

```
GET http://localhost:8080/actuator/health
```

### Endpoints disponíveis

| Método | Caminho | Descrição | Retorno |
|---|---|---|---|
| `POST` | `/retrospectivas` | Cria uma retrospectiva (`titulo` obrigatório até 120; `descricao` opcional até 500; configurações opcionais: `maxVotosPorParticipante` (padrão 3, mínimo 1), `cartoesOcultos` (padrão `true`), `votacaoHabilitada` (padrão `false`; se `true`, os cartões nascem visíveis) e `contagemVotosVisivel` (padrão `false`); `modelo` opcional de colunas: `BOM_MELHORAR_ACOES` (padrão), `START_STOP_CONTINUE` ou `QUATRO_LS`). `GET /retrospectivas/{id}` devolve também essas configurações | `201` + `Location`; `400` com a lista de erros |
| `GET` | `/retrospectivas` | Lista as retrospectivas, da mais recente para a mais antiga | `200` (lista vazia: `[]`) |
| `GET` | `/retrospectivas/{id}` | Detalha uma retrospectiva | `200`; `404` se o id não existir |
| `GET` | `/acesso/{codigoAcesso}` | Acesso do participante pelo link exclusivo (sem `id` nem código na resposta) | `200`; `404` se o código não existir |
| `POST` | `/acesso/{codigoAcesso}/cartoes` | Participante adiciona um cartão pelo link (`colunaId` e `texto` obrigatórios, texto até 300; `apelido` opcional até 30). Cabeçalho opcional `X-Participante-Token`: sem ele, cria um participante anônimo; com ele, reconhece o mesmo. A resposta traz `tokenParticipante`, que deve ser guardado e reenviado | `201`; `400` com a lista de erros; `404` (link, coluna da retro ou token inexistente); `409` se a retro estiver encerrada |
| `PATCH` | `/retrospectivas/{id}/encerrar` | Encerra a retrospectiva e registra a data de encerramento | `200` com a retro atualizada; `404` se o id não existir; `409` se já estiver encerrada |

### Rodando os testes

Os testes atuais sobem o contexto completo do Spring (`@SpringBootTest`) e se conectam ao PostgreSQL de verdade. Antes de rodá-los:

1. o banco precisa estar no ar (`docker compose up -d`, com o container `healthy`);
2. a variável `DB_PASSWORD` precisa estar definida no terminal ou na IDE, com a mesma senha do `.env`.

```bash
./mvnw test                   # Windows (PowerShell): .\mvnw.cmd test
```

Sem o banco ou sem a variável, os testes falham ao carregar o contexto da aplicação.

---

## Decisões técnicas

| Decisão | Motivo |
|---|---|
| **Flyway** para o schema | O banco passa a ter histórico versionado no Git, reproduzível em qualquer ambiente. |
| **PostgreSQL** em vez de H2 | Comportamento idêntico ao de produção desde o desenvolvimento. |
| **DTOs separados das entidades** | Evita expor o modelo de persistência e permite evoluir a API sem quebrar o banco. |
| **Bean Validation** | Rejeita dados inválidos na borda, com respostas de erro padronizadas. |
| **Spring Security só na Sprint 4** | Segurança entra quando já existe um domínio estável para proteger. |
| **Testcontainers** nos testes de integração (planejado, Sprint 7) | Testes rodarão contra um PostgreSQL descartável e real, criado pelo próprio teste, não contra um substituto. |
| **Participante anônimo reconhecido por um identificador secreto** | Dispensa cadastro e login e ainda permite que cada participante edite ou apague só os próprios cartões. Limitação: o identificador fica no navegador, então quem troca de navegador ou de dispositivo deixa de ser reconhecido como autor dos cartões antigos (será detalhado na US7.5). |
| **Pacotes organizados por funcionalidade** | Tudo de um assunto (entidade, DTOs, serviço, repositório e controller) fica junto em `retrospectiva`, o que dá coesão e permite esconder o que só a funcionalidade usa. A organização por camada (`controller`, `service`, `repository`) também foi considerada: é válida e comum, mas espalha uma mesma funcionalidade por vários pacotes conforme o projeto cresce. |

---

## Qualidade

- ✅ Commits pequenos e descritivos
- ✅ Testes automatizados rodando com `./mvnw test`
- ✅ Definition of Done aplicada em cada história (veja o [backlog](ROADMAP.md))
- ⬜ Testes de integração com Testcontainers (Sprint 7)
- ⬜ Cobertura de testes medida com JaCoCo (Sprint 7)
- ⬜ Testes rodando automaticamente a cada push no GitHub (Sprint 7)

---

## Roadmap

| Sprint | Tema | Situação |
|---|---|---|
| 0 | Fundação: projeto, GitHub, Docker Compose, versionamento do banco, health check | ✅ |
| 1 | CRUD de retrospectivas, link exclusivo e configurações da retro | ✅ |
| 2 | Colunas e cartões | 🚧 |
| 3 | Votos, itens de ação e documentação da API | ⬜ |
| 4 | Segurança: login do administrador e proteção das operações | ⬜ |
| 5 | Tempo real | ⬜ |
| 6 | Mensageria e integração com o Mini-Jira | ⬜ |
| 7 | Qualidade e deploy | ⬜ |

---

## Capturas de tela

*Em breve.*

---

## Autor

**Thiago Mansonetto**
Scrum Master e gerente de projetos em transição para desenvolvimento Java.

- GitHub: [@tmansonetto](https://github.com/tmansonetto)
- LinkedIn: [thiago-m-59280b185](https://www.linkedin.com/in/thiago-m-59280b185/)

---

## Licença

Distribuído sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.
