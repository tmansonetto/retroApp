# RetroApp — Backlog do produto

Plataforma de retrospectivas Scrum, no estilo EasyRetro.
Todo o código é escrito por você. O coach (Claude) explica conceitos, dá dicas quando você travar
e revisa o que você entregar.

## Como trabalhar cada história
1. Leia a história e os critérios de aceite.
2. Se algum conceito for novo, peça a explicação ao coach antes de codar.
3. Implemente.
4. Peça a revisão ("revise a US1.2") e faça os ajustes.
5. Marque o checkbox e faça o commit.

## Definition of Done (vale para toda história)
- [ ] Critérios de aceite atendidos
- [ ] Banco alterado somente por migration versionada
- [ ] A API nunca expõe as entidades diretamente
- [ ] Entradas inválidas retornam 400 com mensagens claras; recurso inexistente retorna 404;
      violação de regra de negócio retorna 422
- [ ] Testes automatizados cobrindo o caminho feliz e as regras de negócio
- [ ] Todos os testes passando
- [ ] Commit com mensagem clara; README atualizado quando necessário

---

## Sprint 0 — Fundação
- [ ] **US0.1** Criar o projeto (Java 25, Spring Boot 4, Maven) e publicar no GitHub
- [ ] **US0.2** Subir o PostgreSQL com Docker Compose, sem senha escrita no código
- [ ] **US0.3** Versionar o banco desde a primeira tabela
- [ ] **US0.4** Endpoint de health check da aplicação

## Sprint 1 — Retrospectivas
- [ ] **US1.1** Como facilitador, quero criar uma retrospectiva com título (obrigatório, até 120
      caracteres) e descrição opcional (até 500).
      *Aceite:* retorna 201 e o endereço do recurso criado; a retro nasce com status ABERTA e data de criação.
- [ ] **US1.2** Como facilitador, quero listar as retrospectivas, das mais recentes para as mais antigas.
- [ ] **US1.3** Como facilitador, quero ver os detalhes de uma retrospectiva.
- [ ] **US1.4** Como facilitador, quero encerrar uma retrospectiva.
      *Aceite:* registra a data de encerramento; encerrar uma retro já encerrada é erro de negócio.

## Sprint 2 — Colunas e cartões
- [ ] **US2.1** Como facilitador, quero que a retro já nasça com as colunas "O que foi bem",
      "O que pode melhorar" e "Ações", na ordem.
- [ ] **US2.2** Como participante, quero adicionar um cartão (texto obrigatório, até 300 caracteres)
      numa coluna. *Aceite:* não é possível em retro encerrada.
- [ ] **US2.3** Como participante, quero ver o quadro completo: colunas com seus cartões,
      em poucas consultas ao banco.
- [ ] **US2.4** Como participante, quero editar e apagar os meus cartões.

## Sprint 3 — Votos e ações
- [ ] **US3.1** Como participante, quero votar em cartões, com no máximo 3 votos por retro.
- [ ] **US3.2** Como participante, quero ver os cartões ordenados por número de votos.
- [ ] **US3.3** Como facilitador, quero registrar ações (descrição, responsável, prazo) a partir de um cartão.
- [ ] **US3.4** Como desenvolvedor do front, quero a API documentada e navegável no navegador.

## Sprint 4 — Segurança
- [ ] **US4.1** Como facilitador, quero me cadastrar e fazer login.
- [ ] **US4.2** Como facilitador, quero que só eu possa encerrar as minhas retros.
- [ ] **US4.3** Como participante, quero entrar numa retro por um código de convite, informando
      só um apelido, sem cadastro.
- [ ] **US4.4** Como desenvolvedor do front, quero chamar a API a partir de outra origem (localhost:4200).

## Sprint 5 — Tempo real
- [ ] **US5.1** Como participante, quero ver novos cartões e votos sem recarregar a página.
- [ ] **US5.2** Como facilitador, quero iniciar um timer visível para todos os participantes.

## Sprint 6 — Mensageria
- [ ] **US6.1** Ao encerrar uma retro, o sistema deve publicar um evento com as ações definidas.
- [ ] **US6.2** Mensagens que falharem no processamento não podem se perder nem travar a fila.
- [ ] **US6.3** O Mini-Jira deve criar um cartão para cada ação recebida.

## Sprint 7 — Qualidade e entrega
- [ ] **US7.1** Testes de banco rodando contra um PostgreSQL real.
- [ ] **US7.2** Aplicação e dependências sobem com um único comando.
- [ ] **US7.3** Os testes rodam automaticamente a cada push no GitHub.
- [ ] **US7.4** Aplicação publicada na internet.
