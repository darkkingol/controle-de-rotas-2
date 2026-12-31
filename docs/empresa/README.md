# Sistema de Empresa — Controle de Rotas 2

## Papéis

- **Gerente** (`.opencode/agents/gerente.md`): entende o pedido, define escopo e critério de aceite, delega, integra e responde ao usuário. Não aceita entrega sem revisão do supervisor.
- **Funcionário** (`.opencode/agents/funcionario.md`): implementa apenas o escopo recebido, corrige código, roda build/testes. Não faz commit, push, release nem delega.
- **Supervisor** (`.opencode/agents/supervisor.md`): revisa estrutura, segurança, build e regressões. Somente leitura. Emite veredito `APROVADO` ou `REPROVADO`.

## Fluxo padrão

1. Gerente registra a tarefa no backlog e define critério de aceite.
2. Gerente chama o funcionário com instruções e arquivos permitidos.
3. Funcionário entrega relatório com arquivos alterados, comandos e resultado.
4. Ao funcionário finalizar, o gerente chama o supervisor automaticamente para revisar a entrega.
5. Se `REPROVADO`, gerente devolve os achados ao funcionário.
6. Se `APROVADO`, gerente valida localmente e só então considera concluído.
7. O gerente só inicia novas alterações quando o usuário pedir.
8. Commit, push, bump de versão e release só com pedido explícito do usuário.

## Regras de segurança

- Tokens, senhas e chaves nunca entram no repositório, em código, APK, logs, commits ou mensagens.
- Credenciais do RodaCoop ficam no aparelho, criptografadas com Android Keystore.
- O app nunca usa simulação/DEMO como se fosse dado real sem aviso explícito.
- Releases devem manter a mesma assinatura e `versionCode` crescente.
- `local.properties`, `keystore.properties` e arquivos `.env` não são versionados.

## Onde ficam os segredos (fora do repositório)

Crie `C:\Users\Diego\.config\controle-de-rotas\secrets.env` com base em `secrets.env.example` e restrinja o acesso ao usuário Windows. Exemplo de variáveis:

- `GITHUB_TOKEN` — token com `Contents: Read and write` para publicar releases.
- `RODACOOP_USER` — usuário de teste do portal RodaCoop (opcional, só para investigação local).
- `RODACOOP_PASS` — senha do portal RodaCoop (opcional, só para investigação local).
- `SUPABASE_URL` e `SUPABASE_ANON_KEY` — ficam em `local.properties`; nunca commitar.
- `SUPABASE_SERVICE_ROLE_KEY` — apenas se alguma tarefa administrativa exigir; nunca no app.

## Critério de pronto

- Compila (`:app:compileReleaseKotlin`) e testes passam (`:app:testDebugUnitTest`).
- Supervisor aprovou.
- Sem segredos expostos.
- Comportamento real, sem dados fake apresentados como reais.
