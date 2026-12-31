# Backlog — Controle de Rotas 2

## Em andamento / próximo
- [ ] T1 — Armazenamento criptografado de credenciais RodaCoop no aparelho + tela de login/salvar/limpar. (em execução pelo funcionário)
- [ ] T2 — Integração HTTP real com portal RodaCoop (bloqueada por login válido e autorização de acesso).
- [ ] T3 — Reconstruir APK v0.4.4 verdadeiro (versionCode 10 / versionName 0.4.4), corrigir auto-update e substituir asset da release v0.4.4.
- [ ] T4 — Sincronização Supabase completa (push + pull + limpeza ao trocar de conta).
- [ ] T5 — Rotacionar token GitHub exposto e senha RodaCoop exposta; remover segredos do histórico quando aplicável.
- [ ] T6 — Completar telas Histórico/Comparação/Login RodaCoop e revisar UX.
- [ ] T7 — Ampliar testes unitários e de build.

## Revisão do supervisor — bloqueadores antes de commit/release
- [ ] Revogar token GitHub exposto e senha RodaCoop; limpar scripts `.ps1` e `release_body.json`; avaliar purga do histórico Git.
- [ ] `git add` do rename `ui/roda_coop/RodaCoopBillingService.kt` -> `util/RodaCoopBillingService.kt`.
- [ ] Ligar `AppSection.COMPARAR` ao `ComparisonScreen` e decidir barra inferior (4 ícones).
- [ ] Corrigir fallback de faturamento anual no Histórico e alinhar exportação.
- [ ] Ajustar layout/áreas de toque e `statusBarsPadding` no login RodaCoop.

## Concluído
- [x] Restaurar compilação quebrada (355 erros em 5 arquivos) — funcionário; compilação e 61 testes passam; supervisor aprovou a compilação, reprovou a entrega por bloqueadores de segurança/navegação acima.
- [x] Remover credenciais RodaCoop hardcoded do código (working tree; histórico ainda pendente).
- [x] Remover cálculos/dados simulados de Comparação e Histórico.
