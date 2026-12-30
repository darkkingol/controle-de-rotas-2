# Histórico Implementation Plan

**Goal:** Implementar a tela Histórico (fechamento mensal/anual) aprovada no mockup `mockups/historico.png`, com exportação Excel e navegação para Viagens filtradas pelo mês, mantendo edição das viagens.

**Architecture:** Cálculo puro em `domain` (`HistoryCalculator`, `HistoryExport`), UI Compose em `ui/history`, navegação no `AppShell` e filtro opcional em `TripsScreen`.

**Tech Stack:** Kotlin, Jetpack Compose Material 3, Room (dados já existentes), FileProvider para compartilhar `.xls`.

**Spec:** mockup `mockups/historico.png` + requisito do usuário: ao tocar em "VER VIAGENS", abrir Viagens filtradas pelo mês com edição disponível.

## Global Constraints

- Não alterar app antigo.
- Chip de comparação RodaCoop mostra apenas valor com sinal (`+R$ ...` verde, `−R$ ...` vermelho, `BATEU` cinza).
- Exportação em Excel compatível (`.xls`, tabela HTML) via share sheet.
- Dados vêm de `trips` e `billing_records` já sincronizados do Supabase.
- Testes unitários para cálculo e exportação.

## Review Focus

- Mês sem faturamento RodaCoop: chip neutro "SEM FATURAMENTO".
- Ano sem dados: resumo zerado e aviso de lista vazia.
- Viagem "Não trabalhei": aparece na lista do mês, sem somar bruto/km/paradas.
- Edição de viagem filtrada mudando de mês: formulário continua editando o registro correto.
- Exportação com caracteres especiais (HTML escapado).

## Tasks

### Task 1: Cálculo do histórico
- Create `domain/HistoryCalculator.kt`: `HistoryMonthSummary`, `YearHistory`, `computeYearHistory`, `historyYears`.
- Test `HistoryCalculatorTest`: totais do mês, totais do ano, filtro de meses, comparação com sinal, ano vazio, "Não trabalhei".

### Task 2: Exportação
- Create `domain/HistoryExport.kt`: `buildMonthExcel`, `buildYearExcel`, `escapeHtml`.
- Test `HistoryExportTest`: cabeçalhos, linhas, escape, totais.

### Task 3: Tela Histórico
- Create `ui/history/HistoryScreen.kt` fiel ao mockup; compartilhar arquivo Excel via FileProvider.

### Task 4: Navegação e edição
- Modify `AppShell.kt`: estado de filtro de mês para Viagens.
- Modify `TripsScreen.kt`: filtro por mês, lista completa do mês, "LIMPAR", rolar até a lista, editar/excluir funcionando.

### Task 5: Build, testes, versão e release
- Rodar testes + `assembleRelease`, atualizar versão `0.4.0` (versionCode 4), publicar release no GitHub para auto-update.
