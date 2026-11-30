# AgroConecta

Documentação técnica e evidências disponíveis nos repositórios do AgroConecta.
Os itens abaixo foram conferidos no código, no histórico Git e nas capturas do
quadro Trello enviadas nesta conversa. As capturas mostram os cartões em
“Concluído”, mas não exibem IDs nem URL do quadro.

## Repositórios e versionamento

| Projeto | Repositório remoto | Branch | Commit disponível |
|---|---|---|---|
| API | [api-agroconecta](https://github.com/marcospedrouapi-ship-it/api-agroconecta) | `main` | [47aa9d3 — Commit inicial do backend AgroConecta](https://github.com/marcospedrouapi-ship-it/api-agroconecta/commit/47aa9d380609b789b77e67aecc8328542e3f1859) |
| UI | [ui-agroconecta](https://github.com/marcospedrouapi-ship-it/ui-agroconecta) | `main` | [54f95b7 — Commit inicial do frontend AgroConecta](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/commit/54f95b76c86b211b4f65c866abbcf366d73bd646) |

Os dois repositórios locais têm `origin` apontando para os endereços acima, e
`main` estava sincronizada com `origin/main` antes desta entrega. O histórico
anterior continha apenas o commit inicial; as alterações desta entrega serão
versionadas em um commit por projeto, sem atribuição granular de cada card.

## Back-end (API)

### Tecnologias e estrutura

- **Linguagem:** Java 17.
- **Framework:** Spring Boot 3.1.5, com Spring Web para endpoints REST.
- **Persistência:** PostgreSQL.
- **ORM/acesso a dados:** Hibernate via Spring Data JPA.
- **Autenticação/autorização:** não identificada no código atual; não há
  configuração de Spring Security nem fluxo de autenticação.
- **Porta configurada:** `8080`.
- **Integração com a UI:** CORS lê origens permitidas de
  `CORS_ALLOWED_ORIGINS` (separadas por vírgula); em desenvolvimento, o padrão é
  `http://localhost:5173`.
- **Configuração de produção:** host, porta, banco, usuário, senha e porta HTTP
  podem ser definidos por variáveis de ambiente.

Estrutura observada:

| Camada | Responsabilidade | Código |
|---|---|---|
| Inicialização | Inicializa a aplicação Spring Boot | [ApiAgroconectaApplication.java](src/main/java/br/com/agroconecta/api/ApiAgroconectaApplication.java) |
| Controllers | Rotas REST de conteúdo e categoria | [ConteudoController.java](src/main/java/br/com/agroconecta/api/controller/ConteudoController.java), [CategoriaController.java](src/main/java/br/com/agroconecta/api/controller/CategoriaController.java) |
| Models | Entidades JPA `Conteudo` e `Categoria` | [model/](src/main/java/br/com/agroconecta/api/model/) |
| Repositories | Persistência via `JpaRepository` | [repository/](src/main/java/br/com/agroconecta/api/repository/) |
| Configuração | CORS para a UI local | [CorsConfig.java](src/main/java/br/com/agroconecta/api/config/CorsConfig.java) |

As dependências e versões estão declaradas no [pom.xml](pom.xml). A conexão
PostgreSQL e o mapeamento automático de tabelas estão configurados em
[application.properties](src/main/resources/application.properties). A suíte
de integração usa H2 em modo compatível com PostgreSQL, sem exigir Docker.

### Endpoints implementados

| Método | Endpoint | Comportamento | Evidência no código |
|---|---|---|---|
| `GET` | `/api/conteudos` | Lista os conteúdos | [ConteudoController.java](src/main/java/br/com/agroconecta/api/controller/ConteudoController.java) |
| `GET` | `/api/conteudos/{id}` | Busca conteúdo por ID | [ConteudoController.java](src/main/java/br/com/agroconecta/api/controller/ConteudoController.java) |
| `POST` | `/api/conteudos` | Cria conteúdo | [ConteudoController.java](src/main/java/br/com/agroconecta/api/controller/ConteudoController.java) |
| `PUT` | `/api/conteudos/{id}` | Atualiza título, descrição e categoria | [ConteudoController.java](src/main/java/br/com/agroconecta/api/controller/ConteudoController.java) |
| `DELETE` | `/api/conteudos/{id}` | Exclui conteúdo | [ConteudoController.java](src/main/java/br/com/agroconecta/api/controller/ConteudoController.java) |
| `GET` | `/api/categorias` | Lista categorias | [CategoriaController.java](src/main/java/br/com/agroconecta/api/controller/CategoriaController.java) |
| `POST` | `/api/categorias` | Cria categoria | [CategoriaController.java](src/main/java/br/com/agroconecta/api/controller/CategoriaController.java) |

### Itens de implementação identificados — API

Os oito cards da API visíveis na lista “Concluído” estão relacionados abaixo.
O status foi lido das capturas enviadas; como não há URL/IDs dos cards, o vínculo
é por título e evidência de código, não por permalink.

| Tarefa do Trello | Projeto | Status no Trello (captura) | Implementação/evidência local | Commit inicial de referência |
|---|---|---|---|---|---|
| Configuração do repositório remoto e ambiente Back-end | API | Concluído | `origin` configurado para o repositório remoto; execução em porta configurável por `PORT` | [47aa9d3](https://github.com/marcospedrouapi-ship-it/api-agroconecta/commit/47aa9d380609b789b77e67aecc8328542e3f1859) |
| Criação do Banco de Dados e Modelos (Schemas/Migrations) | API | Concluído | Entidades JPA `Categoria` e `Conteudo`; Hibernate mantém o schema | [Categoria.java](src/main/java/br/com/agroconecta/api/model/Categoria.java), [Conteudo.java](src/main/java/br/com/agroconecta/api/model/Conteudo.java) |
| Conexão do JPA/Hibernate com PostgreSQL | API | Concluído | Configuração JDBC externa; integração testada com H2 compatível com PostgreSQL | [application.properties](src/main/resources/application.properties), [pom.xml](pom.xml) |
| Estruturação do padrão MVC (Model, Repository, Controller) | API | Concluído | Camadas de modelo, repositório e controller | [model/](src/main/java/br/com/agroconecta/api/model/), [repository/](src/main/java/br/com/agroconecta/api/repository/), [controller/](src/main/java/br/com/agroconecta/api/controller/) |
| Endpoints de GET e POST para Categorias | API | Concluído | 1 teste de integração verifica criação e leitura persistida | [CategoriaController.java](src/main/java/br/com/agroconecta/api/controller/CategoriaController.java), [CategoriaControllerIntegrationTest.java](src/test/java/br/com/agroconecta/api/controller/CategoriaControllerIntegrationTest.java) |
| Endpoints completos (GET, POST, PUT, DELETE) para Conteúdos | API | Concluído | 1 teste de integração percorre o ciclo CRUD e confirma persistência | [ConteudoController.java](src/main/java/br/com/agroconecta/api/controller/ConteudoController.java), [ConteudoControllerIntegrationTest.java](src/test/java/br/com/agroconecta/api/controller/ConteudoControllerIntegrationTest.java) |
| Configuração/Habilitação de CORS | API | Concluído | Origens configuráveis; 2 testes verificam origem permitida e bloqueio de origem externa | [CorsConfig.java](src/main/java/br/com/agroconecta/api/config/CorsConfig.java), [CorsConfigIntegrationTest.java](src/test/java/br/com/agroconecta/api/config/CorsConfigIntegrationTest.java) |
| Testes: validação de requisições via Thunder Client | API | Concluído (conforme captura) | Cobertura executável adicionada com Spring MockMvc; coleção/relatório do Thunder Client não foi fornecido | [src/test/](src/test/) |

## Front-end (UI)

O repositório da interface declara React 18, React Router 6, Axios e Vite no
[package.json do projeto UI](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/blob/main/package.json).
As rotas, páginas e componentes abaixo são referências ao código versionado
no [repositório UI](https://github.com/marcospedrouapi-ship-it/ui-agroconecta).

### Tarefas da UI relacionadas ao Trello

As imagens mostram sete cards da UI e um card de integração Front-end/API em
“Concluído”. A integração foi contada como a oitava tarefa da UI por ser o
trabalho que conecta as telas às rotas da API.

| Tarefa do Trello | Projeto | Status no Trello (captura) | Implementação/evidência local | Commit inicial de referência |
|---|---|---|---|---|---|
| Criação do repositório no GitHub/GitLab e inicialização do projeto Front-end | UI | Concluído | Aplicação React iniciada e versionada no repositório remoto | [main.jsx](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/blob/main/src/main.jsx) |
| Estrutura base de Layout e Roteamento de Páginas | UI | Concluído | Rotas do mural, criação e edição mantidas | [App.jsx](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/blob/main/src/App.jsx) |
| Conectar Front-end aos Endpoints da API | UI/Integração | Concluído | Cliente HTTP usa `VITE_API_URL` e preserva localhost como padrão de desenvolvimento | [api.js](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/blob/main/src/api.js) |
| Tabela de Listagem e Formulário de Cadastro | UI | Concluído | Mural tabular e formulário com título, descrição e categoria | [ListaConteudos.jsx](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/blob/main/src/pages/ListaConteudos.jsx), [NovoConteudo.jsx](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/blob/main/src/pages/NovoConteudo.jsx) |
| Componente Navbar (Cabeçalho) | UI | Concluído | Barra de navegação responsiva | [Navbar.jsx](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/blob/main/src/components/Navbar.jsx) |
| Tela de Edição de Conteúdo | UI | Concluído | Carrega dados atuais e envia atualização | [EditarConteudo.jsx](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/blob/main/src/pages/EditarConteudo.jsx) |
| Select dinâmico para Categorias | UI | Concluído | Formulários carregam as categorias da API | [NovoConteudo.jsx](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/blob/main/src/pages/NovoConteudo.jsx), [EditarConteudo.jsx](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/blob/main/src/pages/EditarConteudo.jsx) |
| Estilização com a paleta verde AgroConecta | UI | Concluído | Tema responsivo compartilhado entre mural, navbar e formulários | [styles.css](https://github.com/marcospedrouapi-ship-it/ui-agroconecta/blob/main/src/styles.css) |

## Evidências e validação

- **API:** `mvn test` — 4 testes aprovados, 0 falhas; integração com banco H2
  em modo PostgreSQL. O Docker não está disponível neste ambiente, então o
  PostgreSQL real de produção ainda não foi exercitado.
- **UI:** `npm run build` — build de produção aprovado.
- **UI/E2E:** `npm run test:e2e` — 3 jornadas Playwright aprovadas (listar e
  excluir, criar com categoria e editar). Essas jornadas interceptam a API com
  respostas controladas; a persistência real é verificada separadamente nos
  testes da API.
- **Relatório detalhado:** [runtime-validation-report.md](runtime-validation-report.md).
- **Histórico:** commits iniciais de referência estão ligados acima. As
  alterações desta entrega serão publicadas em commits nos dois repositórios.
- **Trello:** as capturas indicam 8 cards da API e 8 tarefas UI/integração
  concluídos. Login/recuperação, dashboard, autenticação e regras de negócio
  aparecem em “A fazer”/“Backlog” e não foram contados como concluídos.

## Preparação para publicação

- **API no Render:** [render.yaml](render.yaml) define um serviço Docker e um
  PostgreSQL. O [Dockerfile](Dockerfile) executa os testes no build e empacota a
  aplicação.
- **UI na Vercel:** [vercel.json](../ui-agroconecta/vercel.json) configura o
  fallback das rotas SPA. No projeto Vercel, definir `VITE_API_URL` com a URL
  pública da API.
- Depois dos dois deploys, definir `CORS_ALLOWED_ORIGINS` no Render para a
  origem exata da UI Vercel e redeployar a API.

Os repositórios ainda não estão conectados a serviços Render/Vercel. Portanto
não há URL pública criada nesta etapa. Para publicar: conectar o repositório da API
ao Blueprint do Render e o repositório `ui-agroconecta` à Vercel; preencher as
duas variáveis acima com as URLs emitidas pelas plataformas. As capturas do
Trello não incluem o endereço do quadro nem IDs dos cards; esses links podem
ser acrescentados quando estiverem disponíveis.
