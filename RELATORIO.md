# Relatório da atividade

## Integrante
Raynara Lorrane Silva Alves

## Prompts utilizados
**Prompt 1 – Arquitetura**
"Leia AGENTS.md e .github/copilot-instructions.md. Não altere arquivos. Explique a arquitetura do projeto, as regras de domínio e quando cada Skill deve ser usada."
Resumo: o Copilot descreveu as camadas Controller → Service → Repository → H2, as regras de domínio e as 4 Skills (backend-java, frontend, testing, code-review). Conferi com o código e estava correto.

**Prompt 2 – Fluxo do POST /api/task**
"Use as regras de AGENTS.md e a Skill backend-java. Não altere arquivos. Explique o fluxo completo de POST /api/tasks, do JSON recebido até a gravação no H2, citando as classes envolvidas."
Resumo: descreveu o caminho desde @RequestBody/@Valid em TaskController, a validação do TaskRequest, TaskService.create com @Transactional, repository.save, conversão para TaskResponse e resposta 201 com header Location.

**Prompt 3 – Plano da prioridade**
"Leia AGENTS.md e use backend-java, frontend e testing quando aplicável. Novo requisito: toda tarefa deve possuir prioridade LOW, MEDIUM ou HIGH. Não implemente ainda. Analise impactos [...] Apresente um plano incremental e os arquivos afetados."

**Prompt 4 – Implementação com ajustes**
"Aprovo o plano com dois ajustes: 1) tratar HttpMessageNotReadableException no GlobalExceptionHandler com 400 e ApiError padronizado; 2) incluir teste de controller com @WebMvcTest para POST e PUT. Não adicione dependências novas. Implemente em pequenas etapas [...]"

## Plano proposto pelo Copilot
Novo enum TaskPriority (LOW, MEDIUM, HIGH); campo obrigatório em Task, TaskRequest (@NotNull) e TaskResponse; propagação no TaskService; tratamento de entrada inválida (400 em JSON); campo select no index.html e envio/edição/exibição no app.js; testes adaptados e ampliados; validação final com mvn test e revisão do git diff.

## Alterações aceitas e rejeitadas
**Aceitas:**
- Plano completo, na ordem proposta.
- Enum TaskPriority, campo obrigatório e persistido como texto.
- Atualização da regra de domínio no AGENTS.md.
- Campo de prioridade no frontend.

**Ajustes que exigi:**
- O plano dizia "possivelmente ampliar" o GlobalExceptionHandler. Verifiquei que ele só tratava TaskNotFoundException e MethodArgumentNotValidException, então um JSON com prioridade desconhecida geraria um erro fora do padrão ApiError. Exigi o tratamento.
- O plano deixava os testes de controller como opcionais. Como a validação (@NotNull → 400) só acontece na camada web, exigi o @WebMvcTest.
- O plano citava "prioridade nula" como teste de service, mas o service não passa pelo Bean Validation, então esse caso foi testado no controller.

O Copilot não identificou o erro porque a alteração ainda não estava salva no arquivo, e propôs persistir o H2 em arquivo. Rejeitei, porque não tinha relação com a falha e ampliava o escopo.

## Evidências de testes
mvn test: BUILD SUCCESS, 10 testes passando (testes de service adaptados e 6 cenários MVC: 201, 200 e 400 para prioridade ausente e desconhecida em POST e PUT).

## Erro investigado e causa raiz
## Resultado do code review
## Aprendizados
