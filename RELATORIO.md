# Relatório da atividade

## Integrante
Raynara Lorrane Silva Alves

Repositório: https://github.com/raynaralorrane4/Atividade-3
Branch: aluno/raynara

## Prompts utilizados
**Prompt 1 – Arquitetura (Passo 3)**
"Leia AGENTS.md e .github/copilot-instructions.md. Não altere arquivos. Explique a arquitetura do projeto, as regras de domínio e quando cada Skill deve ser usada."
Resumo: o Copilot descreveu as camadas Controller → Service → Repository → H2, as regras de domínio (título de 3 a 100 caracteres, descrição de até 500, status PENDING, IN_PROGRESS ou DONE) e as 4 Skills (backend-java, frontend, testing, code-review). Conferi com o código e a resposta estava correta.

**Prompt 2 – Fluxo do POST /api/tasks (Passo 4)**
"Use as regras de AGENTS.md e a Skill backend-java. Não altere arquivos. Explique o fluxo completo de POST /api/tasks, do JSON recebido até a gravação no H2, citando as classes envolvidas."
Resumo: descreveu o caminho desde @RequestBody e @Valid no TaskController, a validação do TaskRequest, TaskService.create com @Transactional, repository.save, conversão para TaskResponse e resposta 201 com header Location.

**Prompt 3 – Plano da prioridade (Passo 7)**
"Leia AGENTS.md e use backend-java, frontend e testing quando aplicável. Novo requisito: toda tarefa deve possuir prioridade LOW, MEDIUM ou HIGH. Não implemente ainda. Analise impactos em entidade, DTOs, serviço, API, frontend, validação e testes. Apresente um plano incremental e os arquivos afetados."

**Prompt 4 – Implementação da prioridade**
"Aprovo o plano com dois ajustes: 1) tratar HttpMessageNotReadableException no GlobalExceptionHandler, retornando 400 com ApiError padronizado, sem expor detalhes internos; 2) incluir teste de controller com @WebMvcTest para POST e PUT cobrindo 201, 200 e 400. Não adicione dependências novas. Implemente em pequenas etapas, preserve a arquitetura e rode os testes ao final de cada etapa."

**Prompt 5 – Depuração (Passo 9)**
"A listagem deixou de funcionar. Não altere nada ainda. Investigue frontend e backend, identifique causa raiz, apresente evidência e proponha a menor correção. Aguarde minha autorização para editar."
Depois da evidência: "Autorizo a correção mínima proposta. Altere somente a constante api em app.js para /api/tasks e rode mvn test."

**Prompt 6 – Plano da busca por título e filtro por status (desafio final)**
"Leia AGENTS.md e use backend-java, frontend e testing quando aplicável. Novo requisito: busca por título e filtro por status. GET /api/tasks?title=copilot&status=PENDING deve funcionar; os dois parâmetros são opcionais e funcionam separadamente; a busca por título ignora maiúsculas e minúsculas; os filtros aparecem no frontend; nenhum Controller acessa Repository diretamente; status inválido retorna 400 em ApiError. Não implemente ainda. Apresente um plano incremental, os arquivos afetados e as opções com trade-offs. Não adicione dependências."

**Prompt 7 – Implementação dos filtros**
"Aprovo o plano com métodos derivados do Spring Data, com dois ajustes: título ausente, vazio ou só com espaços é tratado como sem filtro e passa por trim(); status vazio é tratado como sem filtro e status desconhecido retorna 400 em ApiError. O frontend não envia filtros vazios. Implemente em pequenas etapas, preserve Controller → Service → Repository, não adicione dependências e rode mvn test ao final."

**Prompt 8 – Code review (Passo 10)**
"Use a Skill code-review. Analise somente o git diff atual e não edite arquivos. Classifique achados em CRITICAL, HIGH, MEDIUM, LOW ou SUGGESTION. Para cada achado, mostre arquivo, evidência, impacto e correção recomendada. Verifique aderência ao AGENTS.md e testes faltantes."

## Plano proposto pelo Copilot
**Prioridade:** criar o enum TaskPriority (LOW, MEDIUM, HIGH); adicionar o campo obrigatório em Task, TaskRequest (@NotNull) e TaskResponse; propagar no TaskService; tratar entrada inválida com 400 em JSON; adicionar um select no index.html e enviar, editar e exibir a prioridade no app.js; adaptar e ampliar os testes; validar com mvn test e revisar o git diff.

**Busca e filtro:** o Copilot comparou três opções: métodos derivados do Spring Data (recomendada), uma consulta JPQL com parâmetros opcionais e Specifications. Plano em 5 etapas: (1) consultas no Repository e seleção no Service; (2) Controller com @RequestParam opcionais e tratamento de status inválido no GlobalExceptionHandler; (3) campos de filtro no frontend, com URLSearchParams; (4) testes de repository, service e controller; (5) atualização do AGENTS.md e validação final.

## Alterações aceitas e rejeitadas
**Aceitas:**
- Plano da prioridade, com o enum TaskPriority, campo obrigatório e propagação por DTOs, service e frontend.
- Atualização do AGENTS.md com a prioridade e com os parâmetros de filtro.
- Métodos derivados do Spring Data para a busca, por serem simples e tipados para apenas dois critérios.
- Tratamento de status inválido com 400 em ApiError.

**Ajustes que exigi:**
- Prioridade: o plano deixava como "possivelmente" o tratamento de JSON inválido e como opcionais os testes de controller. Verifiquei que o GlobalExceptionHandler só tratava TaskNotFoundException e MethodArgumentNotValidException, então uma prioridade desconhecida geraria um erro fora do padrão ApiError. Também a validação (@NotNull, 400) só é exercitada na camada web, não no service. Exigi os dois.
- Filtros: pedi trim() no título e o tratamento de status vazio como sem filtro, pontos que o plano não definia.

**Rejeitadas:**
- Persistir o H2 em arquivo e trocar create-drop por update: proposta do Copilot no primeiro diagnóstico do erro. Não tinha relação com a falha e ampliava o escopo.
- JPQL com parâmetros opcionais e Specifications: complexidade desnecessária para dois filtros.
- Teste automatizado de JavaScript (SUGGESTION do code review): exigiria dependência nova.

## Evidências de testes
- mvn test: BUILD SUCCESS, 23 testes (service com Mockito, controller com @WebMvcTest e repository com H2), sem falhas.
- Teste manual na interface: criei 3 tarefas com títulos e status diferentes. A busca por "estudar" e por "ESTUDAR" retornou as mesmas tarefas, o filtro por status mostrou só as tarefas daquele status e a combinação de título e status funcionou.
- API: GET /api/tasks?status=XYZ retornou HTTP 400 com JSON de erro.

## Erro investigado e causa raiz
**Erro provocado:** troquei a constante api em app.js de /api/tasks para /api/task.
**Sintoma:** a listagem deixou de carregar. O Console do navegador mostrou o erro "GET /api/task 404 (Not Found)".
**Diagnóstico:** na primeira tentativa, o Copilot não achou o erro porque a alteração ainda não estava salva, e propôs mudar a configuração do H2; rejeitei. Depois de salvar a alteração e informar o erro do console, ele identificou a causa.
**Causa raiz:** o frontend chamava /api/task (singular), mas o TaskController só mapeia /api/tasks (plural).
**Evidência:** em teste local, /api/task retornou 404 e /api/tasks retornou 200.
**Correção:** voltar a constante api para /api/tasks (uma linha). Depois da correção, a listagem voltou e o git status não mostrou o app.js modificado, portanto o erro proposital não foi commitado.

## Resultado do code review
Usei a Skill code-review sobre o git diff, incluindo o arquivo novo TaskRepositoryTest.java, que não aparece no diff padrão. Não houve achados CRITICAL, HIGH, MEDIUM ou LOW.

Houve um achado de nível SUGGESTION: não há teste automatizado para a montagem dos parâmetros de filtro no app.js. Não apliquei, porque o projeto não tem framework de teste de JavaScript e adicionar dependência fugiria do AGENTS.md. Compensei com o teste manual na interface e com os testes MVC do backend.

Aderência ao AGENTS.md confirmada: o Controller não acessa o Repository, não há dependências novas, os erros retornam JSON (ApiError) e nenhum stack trace é exposto.

## Aprendizados
- Pedir o plano antes da implementação deixou o trabalho mais organizado e me deixou decidir o que aceitar.
- O plano do Copilot veio bom, mas deixou pontos importantes como opcionais, e eu precisei exigir o tratamento de erros e os testes de controller.
- Na depuração, o Copilot só achou a causa quando informei a evidência (o erro do console). Sem isso, ele propôs uma correção errada.
- O resumo do Copilot ("os testes passaram") não substitui conferir: rodei o mvn test e testei na tela.
- O AGENTS.md e as Skills ajudaram a manter o Copilot dentro da arquitetura e do escopo.