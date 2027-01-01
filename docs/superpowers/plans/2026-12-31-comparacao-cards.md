# Comparação por Viagem com RodaCoop Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Comparar cada viagem local com as viagens reais do portal RodaCoop em cards, mostrando diferenças de valor/km/paradas e permitindo aprovar viagens `Ag Cooperado` no portal.

**Architecture:** Parser HTML e cálculo de comparação são funções puras em `data/remote` e `domain`; cliente HTTP Ktor autentica no portal WebForms e executa aprovação; Room/Supabase persistem os campos novos de `billing_records`; ViewModel orquestra sync/aprovação e a tela Compose renderiza os cards e o diálogo de confirmação.

**Tech Stack:** Kotlin, Jetpack Compose Material 3, Room 2.7, Supabase-kt postgrest, Ktor client Android 3.1.1, kotlinx.serialization, JUnit4.

**Spec:** `docs/superpowers/specs/2026-12-31-comparacao-cards-design.md`

**Mockup aprovado:** `docs/mockups/comparacao-cards.png` (fonte `comparacao-cards.html`)

## Global Constraints

- Não adicionar dependências novas (build offline; Ktor Android e kotlinx.serialization já existem).
- Credenciais só de `RodaCoopCredentialStore` em memória durante a chamada; nunca em log, código, Room, Supabase ou commit.
- Aprovação no portal é irreversível: só executar após diálogo de confirmação e somente em registro `Ag Cooperado`.
- Nunca inventar dados financeiros; sem registro RodaCoop mostrar `—`.
- Não commitar, fazer push, gerar release ou alterar `app/build.gradle` sem pedido explícito do usuário.
- Windows/PowerShell: `$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'`; build com `.\gradlew.bat :app:compileReleaseKotlin --offline`; testes com `.\gradlew.bat :app:testDebugUnitTest --offline`.
- Manter comportamento existente de Histórico, Home, Viagens, auto-update e assinatura.

## Review Focus

- Portal retorna linha com múltiplas viagens no mesmo dia: card soma RodaCoop e lista cada rota com botão individual apenas para `Ag Cooperado`.
- Registro RodaCoop já aprovado/pago não pode exibir botão aprovar nem disparar POST.
- Aprovação que falha no ASMX ou não muda a situação no portal não pode marcar como aprovado localmente.
- Parser com HTML do portal contendo `&nbsp;`, acentos/encoding e valores pt-BR (`1.234,56`) não pode gerar número/dados errados.
- Sync sem credenciais salvas, com senha errada ou sem rede deve manter dados locais e mostrar mensagem honesta, sem apagar histórico.

---

### Task 1: Campos RodaCoop no modelo, Room e Supabase

**Files:**
- Modify: `app/src/main/java/com/controlederotas2/app/data/TripModels.kt`
- Modify: `app/src/main/java/com/controlederotas2/app/data/local/AppDatabase.kt`
- Modify: `app/src/main/java/com/controlederotas2/app/data/TripRepository.kt`
- Modify: `supabase/schema.sql`
- Create: `supabase/migrations/20261231_add_rodacoop_fields.sql`

**Interfaces:**
- Consumes: `BillingRecord`, `BillingEntity`, `TripDao`, `RemoteBilling` existentes.
- Produces: `BillingRecord` e `BillingEntity` com `portalHandle: Long? = null`, `situacao: String? = null`, `quinzena: String? = null`, `operacao: String? = null`, `tipoViagem: String? = null`, `apuradoEm: String? = null`; Room versão 3 com `MIGRATION_2_3`.

- [ ] **Step 1: Adicionar campos em `BillingRecord` e `BillingEntity`**

Em `TripModels.kt`, `BillingRecord` recebe os 6 campos novos com default `null`. Em `AppDatabase.kt`, `BillingEntity` recebe os mesmos 6 campos com default `null`, mantendo `@PrimaryKey(autoGenerate = true) id`.

- [ ] **Step 2: Migrar Room para versão 3**

Em `AppDatabase.kt`, `@Database(..., version = 3)` e criar:

```kotlin
private val migration2To3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE billing_records ADD COLUMN portalHandle INTEGER")
        db.execSQL("ALTER TABLE billing_records ADD COLUMN situacao TEXT")
        db.execSQL("ALTER TABLE billing_records ADD COLUMN quinzena TEXT")
        db.execSQL("ALTER TABLE billing_records ADD COLUMN operacao TEXT")
        db.execSQL("ALTER TABLE billing_records ADD COLUMN tipoViagem TEXT")
        db.execSQL("ALTER TABLE billing_records ADD COLUMN apuradoEm TEXT")
    }
}
```

Registrar `.addMigrations(migration1To2, migration2To3)` no builder.

- [ ] **Step 3: Atualizar mapeamento e sync Supabase**

Em `TripRepository.kt`: `RemoteBilling` ganha `@SerialName("portal_handle") val portalHandle: Long? = null`, `val situacao: String? = null`, `val quinzena: String? = null`, `val operacao: String? = null`, `@SerialName("tipo_viagem") val tipoViagem: String? = null`, `@SerialName("apurado_em") val apuradoEm: String? = null`. `BillingEntity.toModel()` e o mapeamento em `pullFromSupabase` passam os campos.

- [ ] **Step 4: Versionar SQL Supabase**

Criar `supabase/migrations/20261231_add_rodacoop_fields.sql` e adicionar as mesmas colunas em `supabase/schema.sql` (`portal_handle bigint`, `situacao text`, `quinzena text`, `operacao text`, `tipo_viagem text`, `apurado_em text`) na tabela `public.billing_records`.

- [ ] **Step 5: Verificar compilação**

Run: `$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'; .\gradlew.bat :app:compileReleaseKotlin --offline`
Expected: `BUILD SUCCESSFUL`.

---

### Task 2: Modelo do portal e parser HTML

**Files:**
- Create: `app/src/main/java/com/controlederotas2/app/data/remote/RodaCoopModels.kt`
- Create: `app/src/main/java/com/controlederotas2/app/data/remote/RodaCoopHtmlParser.kt`
- Create: `app/src/test/resources/rodacoop_faturamento_fixture.html`
- Create: `app/src/test/java/com/controlederotas2/app/data/remote/RodaCoopHtmlParserTest.kt`

**Interfaces:**
- Produces:
  - `data class PortalTrip(val date: LocalDate, val routeNumber: String, val portalHandle: Long, val situacao: String, val kilometers: Double, val stops: Int, val total: Double, val domFeriado: Double? = null, val incentive: Double? = null, val quinzena: String? = null, val operacao: String? = null, val tipoViagem: String? = null, val apuradoEm: String? = null)`
  - `object RodaCoopHtmlParser { fun parseTrips(html: String): List<PortalTrip>; fun parseHiddenInputs(html: String): Map<String, String> }`
  - `fun toBillingRecord(): BillingRecord` em `PortalTrip` (em `RodaCoopModels.kt`).

- [ ] **Step 1: Criar fixture sanitizada**

`app/src/test/resources/rodacoop_faturamento_fixture.html` com tabela `ContentMain_gridPrefaturaRodacoop`: cabeçalhos iguais ao portal, linha `Ag Cooperado` com botão `AprovaViagemFaturamento(3428390,500521435)`, linha `Ag Faturamento` com botão `display:none` e input `Aprovado`, linha com `&nbsp;` em campos opcionais, valores `275,00`, `19,39`, `294,39`, `0,00`, `62` e datas `29/12/2026`/`30/12/2026`. Sem dados pessoais reais.

- [ ] **Step 2: Escrever testes do parser**

Testes mínimos em `RodaCoopHtmlParserTest`:
- `parsesPendingAndApprovedRows`: retorna 2+ linhas; linha 1 `situacao == "Ag Cooperado"`, `portalHandle == 3428390L`, `routeNumber == "500521435"`, `date == LocalDate.of(2026, 12, 29)`, `stops == 62`, `total == 294.39`, `kilometers == 0.0`.
- `parsesApprovedRowKeepsHandleFromHiddenButton`: linha `Ag Faturamento` ainda tem `portalHandle` e `situacao` corretos.
- `parsesBrazilianNumbersAndNullOptionalValues`: `275,00`/`1.234,56` e célula vazia/`&nbsp;` viram `null` onde aplicável.
- `parseHiddenInputsExtractsViewStateAndEventValidation`: extrai `__VIEWSTATE`, `__EVENTVALIDATION`, `__EVENTTARGET`, `__VIEWSTATEGENERATOR`.
- `ignoresMalformedRowWithoutHandle`: linha sem onclick conhecido é ignorada sem lançar.

- [ ] **Step 3: Rodar testes para falhar**

Run: `.\gradlew.bat :app:testDebugUnitTest --offline --tests "com.controlederotas2.app.data.remote.RodaCoopHtmlParserTest"`
Expected: FAIL por classes não existentes.

- [ ] **Step 4: Implementar modelos e parser**

`RodaCoopModels.kt` com `PortalTrip` e `toBillingRecord()`. `RodaCoopHtmlParser`:
- localizar `<table ... id="ContentMain_gridPrefaturaRodacoop"`, iterar `<tr class="rows">...</tr>`, extrair células `<td>` removendo tags/decodificando entidades (`&nbsp;` → vazio, `&amp;`, `&#231;` etc.) e normalizar espaços.
- posições das colunas conforme cabeçalho do portal: 0 ação, 1 data aprovação, 2 situação, 3 quinzena, 4 operação, 5 placa, 6 cooperado, 7 cpf, 8 bloqueio, 9 rota, 10 data, 11 tipo, 12 paga, 13 modal, 14 locadoras, 15 proprietário, 16 apurado em, 17 km, 18 paradas, 19 indicador, 20 recibo, 21 frete, 22 vlr km, 23 vlr parada, 24 pedágio, 25 dom/feriado, 26 incentivo, 27 impulso, 28 deslocamento, 29 ajudante, 30 frete combustível, 31 locação, 32 vlr abastecimento, 33 total.
- handle de `AprovaViagemFaturamento\((\d+),(\d+)\)` ou `VisualizarViagemFaturamento\((\d+)\)`; rota da célula 9; data `dd/MM/yyyy`; números pt-BR (`.` milhar, `,` decimal); paradas inteiro; opcionais vazios/`0` conforme campo (domFeriado/incentive `null` quando vazio).
- `parseHiddenInputs` com regex `<input[^>]+type="hidden"[^>]+name="([^"]+)"[^>]*value="([^"]*)"` (aceitar atributos em qualquer ordem via parsing simples de tag).

- [ ] **Step 5: Rodar testes para passar**

Run: `.\gradlew.bat :app:testDebugUnitTest --offline --tests "com.controlederotas2.app.data.remote.RodaCoopHtmlParserTest"`
Expected: PASS.

---

### Task 3: Cálculo de comparação por data

**Files:**
- Create: `app/src/main/java/com/controlederotas2/app/domain/ComparisonCalculator.kt`
- Create: `app/src/test/java/com/controlederotas2/app/domain/ComparisonCalculatorTest.kt`

**Interfaces:**
- Consumes: `LocalTrip`, `PortalTrip`, `monthTripGross` (`HistoryExport.kt`), `isWorkDay`.
- Produces:
  - `data class TripComparison(val date: LocalDate, val localGross: Double, val localKm: Int, val localStops: Int, val localTripCount: Int, val portalTrips: List<PortalTrip>)` com `portalGross: Double?`, `valueDiff: Double?`, `kmDiff: Double?`, `stopsDiff: Int?`.
  - `fun compareTripsByDate(trips: List<LocalTrip>, portalTrips: List<PortalTrip>, year: Int): List<TripComparison>`
  - `fun canApproveInPortal(trip: PortalTrip): Boolean` (`situacao.equals("Ag Cooperado", ignoreCase = true) && portalHandle > 0`).
- Regra: agrupa viagens locais trabalhadas (`isWorkDay()`) por data e registros do portal por data, filtra ano, une datas, ordena decrescente. `localGross` soma `monthTripGross`; `localKm`/`localStops` somam só viagens trabalhadas. `portalGross` soma `total` dos registros; `valueDiff = portalGross - localGross` (ou null sem portal); km/paradas `portal - local`.

- [ ] **Step 1: Escrever testes**

`ComparisonCalculatorTest`:
- `pairsLocalTripAndPortalTripOnSameDate`: local bruto `356.30`, portal `294.39` → `valueDiff == -61.91` (delta 0.001), `canApproveInPortal == true`.
- `sumsMultiplePortalTripsOnSameDate`: 2 registros no mesmo dia somam `portalGross`; lista ambos; botão individual via `canApproveInPortal`.
- `localWithoutPortalHasNullDiffs`.
- `portalWithoutLocalHasLocalZeroAndNullLocalValues` (card somente RodaCoop: `localTripCount == 0`, `portalGross` presente, `valueDiff == null`).
- `nonWorkedTripDoesNotSumLocalValues`.
- `filtersByYearAndSortsDescending`.
- `approvedStatusCannotBeApprovedAgain`: `Ag Faturamento`, `Recibo Pago`, `Ag Recibo` → `false`.
- `preservesCentsInDifferences`.

- [ ] **Step 2: Rodar para falhar**

Run: `.\gradlew.bat :app:testDebugUnitTest --offline --tests "com.controlederotas2.app.domain.ComparisonCalculatorTest"`
Expected: FAIL por classes não existentes.

- [ ] **Step 3: Implementar `ComparisonCalculator.kt`**

Funções puras sem Android; usar `YearMonth`/`LocalDate` e `monthTripGross` existente. Para local sem portal: `portalGross`, `valueDiff`, `kmDiff`, `stopsDiff` nulos. Para portal sem local: `localGross = 0.0`, `localKm = 0`, `localStops = 0`, `localTripCount = 0`, diffs nulos (UI mostra `—` no local).

- [ ] **Step 4: Rodar para passar**

Run: `.\gradlew.bat :app:testDebugUnitTest --offline --tests "com.controlederotas2.app.domain.ComparisonCalculatorTest"`
Expected: PASS.

---

### Task 4: Cliente HTTP do portal RodaCoop (login, pull e aprovação)

**Files:**
- Create: `app/src/main/java/com/controlederotas2/app/data/remote/RodaCoopPortalClient.kt`
- Create: `app/src/test/java/com/controlederotas2/app/data/remote/RodaCoopPortalLogicTest.kt` (apenas lógica pura testável, se extraída)

**Interfaces:**
- Consumes: `RodaCoopHtmlParser`, `PortalTrip`.
- Produces:
  - `sealed class PortalResult<out T> { data class Success<T>(val data: T); object InvalidCredentials; data class Error(val message: String) }`
  - `class RodaCoopPortalClient { suspend fun fetchTrips(username: String, password: String): PortalResult<List<PortalTrip>>; suspend fun approveTrip(username: String, password: String, trip: PortalTrip): PortalResult<Unit> }`

- [ ] **Step 1: Implementar cliente Ktor**

Usar `HttpClient(Android)` com `install(HttpCookies)`, `expectSuccess = false`, timeout 30s, headers `User-Agent: Mozilla/5.0` e `Referer` nas chamadas. Fluxo `fetchTrips`:
1. `GET /Intranet/Login?act=3` → `parseHiddenInputs(page)`.
2. `POST` form-urlencoded no mesmo login com hidden inputs + `ctl00$ContentPlaceHolder1$txtLoginEmail`, `txtPassword`, `drpDatabase=StandardConnection`, `btnEnter=Entrar`.
3. Se resposta contiver campo `txtPassword`/form de login → `PortalResult.InvalidCredentials`.
4. `GET /Intranet/Pages/Gestao/rdCoop/FaturamentoCooperado`; se redirecionar/voltar login → `InvalidCredentials`; se HTML não contiver `ContentMain_gridPrefaturaRodacoop` → `PortalResult.Error("Página de faturamento não reconhecida.")`.
5. `RodaCoopHtmlParser.parseTrips(html)`.

`approveTrip`:
1. Login igual ao acima.
2. `GET` página de faturamento; `hidden = parseHiddenInputs(html)`.
3. Validar que existe linha com `portalHandle == trip.portalHandle` e `canApproveInPortal`; senão `PortalResult.Error("Viagem não está disponível para aprovação.")`.
4. `POST /RodacoopScript.asmx/AprovaViagemFaturamento` com `Content-Type: application/json; charset=utf-8`, corpo `{"pHandle":"<handle>"}`; interpretar resposta JSON `{"d":["..."]}` (serialização simples com kotlinx.serialization ou regex): se `d[0]` não vazio → `PortalResult.Error(mensagem do portal)`.
5. `POST` na página de faturamento (form-urlencoded) com `hidden` + `ctl00$ContentMain$hidHandleAprovar=<handle>` + `ctl00$ContentMain$btnConfirmaAprovacao=Confirmar`.
6. `GET` novamente a página e parsear; se o handle ainda estiver com `situacao == "Ag Cooperado"` → `PortalResult.Error("Portal não confirmou a aprovação.")`; senão `PortalResult.Success(Unit)`.
7. Exceções de rede → `PortalResult.Error("Falha de conexão com o portal RodaCoop.")`; nunca logar credenciais.

- [ ] **Step 2: Extrair/testar lógica pura necessária**

Se a montagem do formulário/validação de resposta JSON for separada em funções internas testáveis, cobrir em `RodaCoopPortalLogicTest`: corpo do ASMX com handle, resposta `{"d":[""]}` aceita, `{"d":["erro"]}` vira erro, checagem de linha elegível. Sem novo dependency de MockEngine.

- [ ] **Step 3: Compilar e testar**

Run: `.\gradlew.bat :app:compileReleaseKotlin --offline` e `.\gradlew.bat :app:testDebugUnitTest --offline --tests "com.controlederotas2.app.data.remote.*"`
Expected: `BUILD SUCCESSFUL` e testes PASS.

---

### Task 5: Persistência local/Supabase e ViewModel de Comparação

**Files:**
- Modify: `app/src/main/java/com/controlederotas2/app/data/local/AppDatabase.kt`
- Modify: `app/src/main/java/com/controlederotas2/app/data/TripRepository.kt`
- Create: `app/src/main/java/com/controlederotas2/app/ui/comparison/ComparisonViewModel.kt`

**Interfaces:**
- Consumes: `PortalTrip`, `RodaCoopPortalClient`, `RodaCoopCredentialStore`, `TripRepository`, `SupabaseConfig`.
- Produces:
  - `TripDao.replaceBilling(records: List<BillingEntity>)` (transação `@Transaction fun replaceBilling` chamando `clearBilling()` + `insertBilling`; ou método `suspend fun replaceBilling` com `@Transaction` em DAO).
  - `TripRepository.replaceBilling(records: List<BillingRecord>)`.
  - `TripRepository.pushBillingToSupabase(userId: String, records: List<BillingRecord>)`.
  - `data class ComparisonUiState(val syncing: Boolean = false, val approvingHandle: Long? = null, val message: String? = null, val isError: Boolean = false)`
  - `class ComparisonViewModel(repository: TripRepository, appContext: Context) : ViewModel` com `val uiState: StateFlow<ComparisonUiState>`, `fun syncFromPortal()`, `fun approveTrip(trip: PortalTrip)`, `fun clearMessage()`, `companion object { fun factory(repository, appContext): ViewModelProvider.Factory }`.

- [ ] **Step 1: Implementar persistência**

`TripRepository.replaceBilling(records)` converte `BillingRecord` → `BillingEntity` e chama DAO transacional. `pushBillingToSupabase`:
- obter `SupabaseConfig.client.auth.currentUserOrNull()?.id` ou receber userId; se nulo, retornar sem erro;
- apagar apenas registros do usuário: `client.from("billing_records").delete { filter { eq("user_id", userId) } }`;
- inserir `RemoteBillingInsert(userId = userId, date = record.date.toString(), kilometers = ..., stops = ..., total = ..., domFeriado = ..., incentive = ..., routeNumber = ..., portalHandle = ..., situacao = ..., quinzena = ..., operacao = ..., tipoViagem = ..., apuradoEm = ...)`;
- falhas de Supabase não devem desfazer o salvamento local; retornar `Result<Unit>` para quem chama decidir mensagem.

`AppDatabase` manter `replaceBilling` em `@Transaction` para não deixar tabela vazia em falha.

- [ ] **Step 2: Implementar `ComparisonViewModel`**

- `syncFromPortal()`: se já `syncing`, ignora; verifica `RodaCoopCredentialStore.getUsername/getPassword`; se ausentes → `message = "Salve usuário e senha do RodaCoop em Ajustes."`, `isError = true`. `viewModelScope.launch`: `uiState.syncing = true`; `withContext(Dispatchers.IO)` chama `client.fetchTrips(user, pass)`; em `Success`: `repository.replaceBilling(trips.map { it.toBillingRecord() })`, tenta `repository.pushBillingToSupabase(userId, records)` em `runCatching` (se falhar, mensagem de aviso não fatal, dados locais salvos); `message = "Dados da RodaCoop atualizados."`; em `InvalidCredentials` → `"Usuário ou senha do RodaCoop inválidos."`; em `Error` → mensagem do erro.
- `approveTrip(trip)`: valida `canApproveInPortal(trip)` e credenciais; `approvingHandle = trip.portalHandle`; chama `client.approveTrip`; em sucesso chama sync interno e `message = "Viagem aprovada no portal RodaCoop."`; em falha `message` do erro, `isError = true`, não altera status local.

- [ ] **Step 3: Compilar**

Run: `.\gradlew.bat :app:compileReleaseKotlin --offline`
Expected: `BUILD SUCCESSFUL`.

---

### Task 6: Tela de Comparação em cards + confirmação + wiring

**Files:**
- Modify: `app/src/main/java/com/controlederotas2/app/ui/comparison/ComparisonScreen.kt`
- Modify: `app/src/main/java/com/controlederotas2/app/ui/shell/AppShell.kt`
- Modify: `app/src/main/java/com/controlederotas2/app/MainActivity.kt`
- Modify: `app/src/main/java/com/controlederotas2/app/ui/comparison/ComparisonViewModel.kt` (se precisar ajustar assinatura para a tela)

**Interfaces:**
- Consumes: `ComparisonViewModel`, `compareTripsByDate`, `TripComparison`, `canApproveInPortal`, `historyYears` (ou anos das viagens/portal), `ComparisonUiState`.
- Produces: `ComparisonScreen(onOpenDrawer, trips, billing, selectedYear state internally, onSync, onApprove, uiState, onClearMessage, modifier)` (ou assinatura equivalente definida no ViewModel/AppShell).

- [ ] **Step 1: Wiring ViewModel no MainActivity/AppShell**

Em `MainActivity` (ramos autenticados), criar `ComparisonViewModel` com `TripRepository` e `applicationContext`, coletar `uiState`, passar `onSync = comparisonViewModel::syncFromPortal`, `onApprove = comparisonViewModel::approveTrip`, `onClearMessage = comparisonViewModel::clearMessage` ao `AppShell`, que repassa ao `ComparisonScreen`. Disparar `syncFromPortal()` uma vez ao abrir a aba Comparação com credenciais salvas (via `LaunchedEffect` na tela/ViewModel) e também pelo botão.

- [ ] **Step 2: Implementar UI dos cards**

Seguir mockup `docs/mockups/comparacao-cards.png` e tema atual:
- Cabeçalho: menu 48dp, título `COMPARAÇÃO`, seletor de ano (anos derivados de `trips`/`billing`/`portal`, padrão atual).
- Botão `ATUALIZAR RODACOOP` 48dp; estado `syncing` desabilita e mostra `Atualizando...`; mensagem de sucesso/erro visível; botão limpar mensagem opcional.
- Resumo opcional: local/ RodaCoop/ diferença do ano (só valores reais; sem dados → `—`).
- Lista de cards de `compareTripsByDate`:
  - card com data, cidade/trips locais, rotas RodaCoop; diferenças com centavos e cor (verde > 0, vermelho < 0, cinza = 0/ausente) e `—` quando ausente;
  - badge de situação por registro RodaCoop (`Ag Cooperado`, `Ag Faturamento`, `Recibo Pago`, etc.);
  - botão `APROVAR NO PORTAL` (48dp) somente quando `canApproveInPortal(trip)`; outros registros apenas badge;
  - estado vazio honesto: sem credenciais → orientar Ajustes; sem dados RodaCoop → "Nenhum dado RodaCoop sincronizado."; sem viagens → "Nenhuma viagem neste ano."
  - sem `18000.0`, sem fórmulas fake, sem fallback de SharedPreferences.
- Diálogo de confirmação (estado local `pendingApproval: PortalTrip?`): mostra data, rota, valor, situação, aviso "Atenção! Após aprovar o faturamento, não será mais possível alterar as informações no portal RodaCoop."; botões `CANCELAR` e `CONFIRMAR APROVAÇÃO`; ao confirmar chama `onApprove(trip)` e fecha; durante `approvingHandle == handle` desabilita botões e mostra progresso.

- [ ] **Step 3: Compilar e rodar testes existentes**

Run: `.\gradlew.bat :app:compileReleaseKotlin --offline` e `.\gradlew.bat :app:testDebugUnitTest --offline`
Expected: `BUILD SUCCESSFUL`; 61+ testes existentes passam.

---

### Task 7: Revisão final e validação

**Files:** nenhum novo (correções conforme achados).

- [ ] **Step 1: Varredura de segredos e dados fake**

Confirmar que o working tree nao contem segredos conhecidos (tokens, senhas, usuarios reais) nem valores financeiros fake (`18000.0`/`15000.0`/formulas inventadas) em `ComparisonScreen`; `git status` sem lixo.

- [ ] **Step 2: Build e testes completos**

Run: `$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'; .\gradlew.bat :app:compileReleaseKotlin --offline; .\gradlew.bat :app:testDebugUnitTest --offline`
Expected: `BUILD SUCCESSFUL` em ambos; todos os testes passam.

- [ ] **Step 3: Revisão pelo supervisor**

Chamar o subagente `supervisor` (somente leitura) para revisar estrutura, segurança, parser, fluxo de aprovação e build. Corrigir achados com `funcionario` e revisar de novo até `APROVADO`.

- [ ] **Step 4: Aplicar migração Supabase e teste controlado**

Entregar ao usuário o SQL de `supabase/migrations/20261231_add_rodacoop_fields.sql` para aplicar no painel Supabase. Teste de aprovação real só com confirmação do usuário, escolhendo uma viagem `Ag Cooperado` e ciente de que é irreversível.

- [ ] **Step 5: Reportar**

Informar arquivos, comandos/resultados, limitações e pendências. Não commitar/push/release sem pedido explícito.
