# RetroApp — Backlog do produto

Plataforma de retrospectivas Scrum, no estilo EasyRetro.
Todo o código é escrito por você. O coach (Claude) explica conceitos, dá dicas quando você travar
e revisa o que você entregar.

## Papéis e regras do produto
- **Administrador:** um único usuário, o dono do sistema. É o único que faz login, cria e configura
  retrospectivas, conduz a cerimônia e pode editar ou apagar qualquer cartão.
- **Participante:** anônimo, sem cadastro e sem login. Entra apenas pelo **link** da retrospectiva,
  adiciona cartões, vota e edita ou apaga somente os cartões que ele mesmo criou.
- O link de cada retrospectiva não pode ser adivinhado, e o participante nunca precisa conhecer o
  identificador numérico da retrospectiva.
- As credenciais do administrador vêm de configuração externa, nunca escritas no código nem no repositório.
- Até a Sprint 4, as operações do administrador ficam abertas (ambiente local de desenvolvimento);
  a Sprint 4 as protege.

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
      violação de regra de negócio retorna 422; falta de login retorna 401; ação não permitida
      ao usuário retorna 403
- [ ] Testes automatizados cobrindo o caminho feliz e as regras de negócio
- [ ] Todos os testes passando
- [ ] Commit com mensagem clara; README atualizado quando necessário

---

## Sprint 0 — Fundação
- [x] **US0.1** Criar o projeto (Java 25, Spring Boot 4, Maven) e publicar no GitHub
- [x] **US0.2** Subir o PostgreSQL com Docker Compose, sem senha escrita no código
- [x] **US0.3** Versionar o banco desde a primeira tabela
- [x] **US0.4** Endpoint de health check da aplicação
      *Aceite:* responde 200 com status UP quando o banco está disponível e indica indisponibilidade
      (status DOWN, código 503) quando o banco está parado; coberto por teste automatizado.

## Sprint 1 — Retrospectivas (administrador)
- [x] **US1.1** Como administrador, quero criar uma retrospectiva com título (obrigatório, até 120
      caracteres) e descrição opcional (até 500).
      *Aceite:* retorna 201 e o endereço do recurso criado; a retro nasce com status ABERTA e data de criação.
- [x] **US1.2** Como administrador, quero listar as retrospectivas, das mais recentes para as mais antigas.
      *Aceite:* retorna 200 com o resumo (id, título, status, datas de criação e encerramento), da mais recente
      para a mais antiga; sem retrospectivas, retorna 200 com lista vazia.
- [x] **US1.3** Como administrador, quero ver os detalhes de uma retrospectiva.
      *Aceite:* retorna 200 com todos os dados da retro; id inexistente retorna 404 com mensagem de
      registro não localizado.
- [x] **US1.4** Como administrador, quero encerrar uma retrospectiva.
      *Aceite:* registra a data de encerramento; encerrar uma retro já encerrada é erro de negócio
      (409); id inexistente retorna 404.
- [x] **US1.5** Como administrador, quero que cada retrospectiva tenha um link de acesso exclusivo,
      impossível de adivinhar, para compartilhar com a equipe.
      *Aceite:* o link é gerado na criação; dois links nunca se repetem; conhecer o link de uma retro
      não permite chegar a outra; o participante nunca usa o identificador numérico.
      *Entregue:* código de acesso UUID (migration V2); o administrador vê o código no detalhe e na criação;
      o participante acessa por `GET /acesso/{codigoAcesso}`, sem receber o id; código inexistente retorna 404.
- [x] **US1.6** Como administrador, quero definir, ao criar a retro: o máximo de votos por participante
      (padrão 3, mínimo 1), se os cartões começam ocultos (padrão: sim), se a votação começa
      desabilitada (padrão: sim) e se a contagem de votos é visível (padrão: não).
      *Aceite:* valores padrão aplicados quando não informados; valores inválidos retornam 400; se a
      votação for criada habilitada, os cartões nascem visíveis automaticamente.
      *Entregue:* quatro colunas novas em `retrospectiva` (migration V3), definidas só na criação; campos
      opcionais no `POST /retrospectivas` (`maxVotosPorParticipante`, `cartoesOcultos`, `votacaoHabilitada`,
      `contagemVotosVisivel`); com `votacaoHabilitada = true` os cartões nascem visíveis, mesmo que o
      cliente envie `cartoesOcultos = true`; máximo de votos menor que 1 retorna 400.

## Sprint 2 — Colunas e cartões
- [x] **US2.1** Como administrador, quero escolher, ao criar a retro, entre modelos prontos de colunas
      (ao menos 3, incluindo "O que foi bem / O que pode melhorar / Ações").
      *Aceite:* a retro nasce com as colunas do modelo escolhido, na ordem; sem escolha, usa um modelo padrão.
      *Entregue:* tabela `coluna` (migration V4, com `ON DELETE CASCADE`, ordem única por retro e backfill das
      retros existentes); enum `ModeloColunas` com `BOM_MELHORAR_ACOES` (padrão), `START_STOP_CONTINUE` e
      `QUATRO_LS`; campo opcional `modelo` no `POST /retrospectivas`; modelo inexistente ou JSON malformado
      retorna 400 (`Requisição inválida`). As colunas aparecem na resposta a partir da US2.3.
- [x] **US2.2** Como participante, quero adicionar um cartão (texto obrigatório, até 300 caracteres)
      numa coluna, apenas com o link, podendo informar um apelido opcional.
      *Aceite:* link inexistente retorna 404; coluna que não pertence à retro do link retorna 404; retro
      encerrada retorna 409; o sistema reconhece o mesmo participante nas ações seguintes, sem login e sem
      expor essa identificação a outras pessoas (token devolvido na primeira ação e enviado em cabeçalho);
      o apelido é opcional e fica no participante (um novo apelido informado substitui o anterior).
      *Entregue:* tabelas `participante` e `cartao` (migration V5, com `ON DELETE CASCADE`);
      `POST /acesso/{codigoAcesso}/cartoes` com o cabeçalho opcional `X-Participante-Token`; a resposta
      sempre devolve `tokenParticipante`; token desconhecido ou de outra retro retorna 404; texto vazio ou
      acima de 300 caracteres retorna 400 (`Dados inválidos`). Cobertos por testes de repositório e de
      ponta a ponta (7 cenários).
- [ ] **US2.3** Como participante, quero ver o quadro completo pelo link: colunas com seus cartões,
      em poucas consultas ao banco.
      *Aceite:* com cartões ocultos, a API não devolve o texto dos cartões de outras pessoas; cada
      cartão indica se é do próprio participante; o participante é anônimo por padrão: o quadro só mostra o
      apelido do autor quando ele o informou, e o identificador secreto nunca é exibido a ninguém.
- [ ] **US2.4** Como participante, quero editar e apagar somente os meus cartões.
      *Aceite:* tentar alterar o cartão de outra pessoa é recusado; não é possível em retro encerrada.
- [ ] **US2.5** Como administrador, quero editar e apagar qualquer cartão.
- [ ] **US2.6** Como administrador, quero revelar os cartões durante a cerimônia, quando a retro
      começou com eles ocultos.
      *Aceite:* depois de revelados, todos os participantes veem os cartões de todos; a revelação é
      definitiva (os cartões não voltam a ficar ocultos).

## Sprint 3 — Votos e ações
- [ ] **US3.1** Como participante, quero votar em cartões, respeitando o limite de votos definido
      pelo administrador.
      *Aceite:* o limite é contado por participante; ultrapassá-lo, votar com a votação desabilitada
      ou votar em retro encerrada é erro de negócio; cada participante vota no máximo uma vez em
      um mesmo cartão (regra fixa, não configurável); votar de novo no mesmo cartão é erro de negócio.
- [ ] **US3.2** Como participante, quero retirar um voto meu.
      *Aceite:* o voto retirado volta a ficar disponível dentro do limite.
- [ ] **US3.3** Como participante, quero ver os cartões ordenados por número de votos.
      *Aceite:* com a contagem configurada como oculta, a API não devolve os totais.
- [ ] **US3.4** Como administrador, quero liberar a votação durante a cerimônia, quando a retro
      começou com ela desabilitada.
      *Aceite:* ao liberar a votação, os cartões ainda ocultos passam a ficar visíveis automaticamente.
- [ ] **US3.5** Como administrador, quero registrar ações (descrição, responsável, prazo) a partir de um cartão.
- [ ] **US3.6** Como desenvolvedor do front, quero a API documentada e navegável no navegador.
- [ ] **US3.7** Como administrador, quero exibir a contagem de votos para todos a qualquer momento, quando a
      retro começou com ela oculta.
      *Aceite:* depois de exibida, todos os participantes veem os totais de votos.

## Sprint 4 — Segurança
- [ ] **US4.1** Como administrador, quero fazer login.
      *Aceite:* não existe cadastro de usuários nem operação pública para criar contas; as credenciais
      vêm de configuração externa; a senha nunca é guardada nem exposta em texto puro; credenciais
      inválidas retornam 401.
- [ ] **US4.2** Como dono do sistema, quero que todas as operações do administrador exijam login
      (criar, listar, configurar, encerrar, revelar cartões, liberar votação, editar ou apagar
      qualquer cartão, registrar ações).
      *Aceite:* sem login, essas operações retornam 401.
- [ ] **US4.3** Como participante, quero acessar a retro somente pelo link, sem login.
      *Aceite:* as operações do participante não exigem login; sem um link válido, nada é acessível.
- [ ] **US4.4** Como desenvolvedor do front, quero chamar a API a partir de outra origem (localhost:4200).

## Sprint 5 — Tempo real
- [ ] **US5.1** Como participante, quero ver novos cartões e votos sem recarregar a página.
- [ ] **US5.2** Como administrador, quero iniciar um timer visível para todos os participantes.

## Sprint 6 — Mensageria
- [ ] **US6.1** Ao encerrar uma retro, o sistema deve publicar um evento com as ações definidas.
- [ ] **US6.2** Mensagens que falharem no processamento não podem se perder nem travar a fila.
- [ ] **US6.3** O Mini-Jira deve criar um cartão para cada ação recebida.

## Sprint 7 — Qualidade e entrega
- [ ] **US7.1** Testes de banco rodando contra um PostgreSQL real.
- [ ] **US7.2** Aplicação e dependências sobem com um único comando.
- [ ] **US7.3** Os testes rodam automaticamente a cada push no GitHub.
- [ ] **US7.4** Aplicação publicada na internet.
- [ ] **US7.5** O README documenta as decisões do projeto e as limitações conhecidas, incluindo o que
      acontece com o participante anônimo que troca de navegador.

---

## Evolução futura (depois da entrega da Sprint 7)

Itens deixados de fora do primeiro ciclo. Só começam depois que a aplicação estiver publicada.

## Sprint 8 — Personalização
- [ ] **US8.1** Como administrador, quero montar um modelo próprio de colunas ao criar a retro.
      *Aceite:* define o nome e a ordem de cada coluna (mínimo 2, com limite máximo definido por
      você); nomes vazios ou repetidos retornam 400; a retro nasce com as colunas informadas.
- [ ] **US8.2** Como administrador, quero escolher o idioma da retro.
      *Aceite:* os textos fixos da retro (nomes das colunas dos modelos prontos e mensagens ao
      participante) aparecem no idioma escolhido; sem escolha, usa português.

## Sprint 9 — Proteção adicional
- [ ] **US9.1** Como administrador, quero proteger uma retro com senha, além do link.
      *Aceite:* sem a senha correta, o participante não vê nada da retro, mesmo com o link válido;
      a senha nunca é guardada nem exposta em texto puro; senha incorreta retorna 403; retros sem
      senha continuam funcionando só com o link.

## Sprint 10 — Cartões ricos
- [ ] **US10.1** Como participante, quero reagir a um cartão.
      *Aceite:* o participante só pode dar a mesma reação uma vez por cartão e pode retirá-la; o
      cartão mostra o total de cada reação; não é possível em retro encerrada.
- [ ] **US10.2** Como participante, quero anexar uma imagem ao meu cartão.
      *Aceite:* só imagens de tipos e tamanho aceitos (os limites são definidos por você); a
      imagem continua disponível depois de reiniciar a aplicação; só o dono do cartão e o
      administrador podem remover a imagem.
- [ ] **US10.3** Como participante, quero anexar um GIF ao meu cartão.
      *Aceite:* o participante escolhe um GIF a partir de uma busca; o cartão exibe o GIF; a
      busca indisponível não impede o participante de criar o cartão sem GIF.
- [ ] **US10.4** Como administrador, quero habilitar ou desabilitar reações, imagens e GIFs
      por retro.
      *Aceite:* recursos desabilitados são recusados pela API, e não apenas escondidos.
