# RodaCoop Integration Plan

## Goal: Implementar integrações RodaCoop no app Controle de Rotas 2

## Requirements (from spec)
- Manter integrações RodaCoop: portal, faturamento automático, aprovação de rotas, lembrete quinzena, CSV/Excel, recibos
- Recibos: metadados no Supabase, PDF sob demanda com login RodaCoop e aberto no celular
- Faturamento RodaCoop automático (login portal)

## Already Implemented
- ✅ Histórico com fechamento mensal/anual (tela HistoryScreen.kt)
- ✅ Exportação Excel/CSV (HistoryExport.kt - buildMonthExcel, buildYearExcel)
- ✅ Auto-update via GitHub Releases
- ✅ Testes unitários (12/12 passando)

## Tasks Remaining

### Task 1: Login no Portal RodaCoop
- Create `ui/roda-coop/LoginScreen.kt` with email/senha fields
- Implement API call to RodaCoop auth endpoint
- Remember login ("Continuar conectado" checkbox)
- Clear tokens on sign out
- Error handling for invalid credentials

### Task 2: Faturamento Automático RodaCoop
- Create `domain/RodaCoopBillingService.kt`
- Fetch billing data from RodaCoop portal API
- Integrate with `HistoryCalculator` comparison state
- Chip showing RodaCoop value with signed comparison (already implemented in HistoryChip)
- Auto-sync billing records to Supabase on app start

### Task 3: Recibos (Receipts)
- Create `ui/rodas/ReceiptsScreen.kt` 
- List receipts from Supabase Storage bucket
- Implement PDF download under demand (requires RodaCoop login)
- Open PDF in default viewer on mobile
- Metadata: {novoUid}/{reciboId}.pdf no bucket Supabase

### Task 4: Aprovação de Rotas
- Integrar com fluxo existente de Viagens
- Status de aprovação por viagem (pending/approved/rejected)
- Fluxo de aprovação admin/proprietário

### Task 5: Lembrete de Quinzena
- Implementar notificação push quinzenal
- Calcular baseando no HomeCalculator (já tem period FIRST_FORTNIGHT/SECOND_FORTNIGHT)
- Tela de configuração em Ajustes

### Task 6: CSV/Excel Export (já parcialmente)
- ✅ Histórico exportação já implementada
- ⚠️ Exportação de viagens CSV ainda pendente (vieiras screen)

## API Endpoints (a definir com time RodaCoop)
- POST /auth/login - login no portal
- GET /faturamento - faturamento mensal/quinzenal  
- GET /recibos - listar recibos do usuário
- GET /recibo/{id} - download PDF do recibo

## Data Flow
1. Usuário faz login no portal RodaCoop (tela própria)
2. Dados de faturamento são buscados e sincronizados no Supabase
3. Tela Histórico compara faturamento local vs RodaCoop (já implementado o chip)
4. Usuário solicita PDF de recibo → autenticado → download do bucket Supabase → aberto no celular

## Dependencies
- Credenciais de acesso ao portal RodaCoop (usuário digita no app)
- Supabase Storage bucket para PDFs de recibos
- API RodaCoop (precisa definir com time/comunidade)

## Prioridade
1. Login + Faturamento automático (higher - user requested)
2. Recibos PDF (medium - user requested)
3. Aprovação de rotas (lower - already have viagem editing)
4. Lembrete quinzena (lower - notification system)