# Comparação por viagem com dados reais da RodaCoop e aprovação no portal

Data: 2026-12-31
Status: aprovado pelo usuário (abordagem 1: integração completa agora; mockup aprovado em `docs/mockups/comparacao-cards.png` / `.html`)

## Objetivo e por quê

A tela Comparação hoje mostra totais anuais e depende de `billing_records` no Supabase, que nenhum código alimenta. O usuário quer comparar cada viagem registrada no app com a viagem correspondente da RodaCoop, ver diferenças de valores e aprovar a viagem no portal quando necessário.

## Escopo

1. Sincronizar do portal RodaCoop autenticado as viagens do cooperado, com data, rota, km, paradas, total e situação.
2. Exibir a Comparação como cards por data/viagem, pareando viagem local com registro RodaCoop da mesma data.
3. Mostrar diferenças de valor, km e paradas com sinal e cor.
4. Permitir aprovar no portal uma viagem com situação `Ag Cooperado`, com confirmação explícita de ação irreversível.
5. Persistir os dados RodaCoop localmente (Room) e sincronizar com Supabase quando houver sessão autenticada.

## Fora de escopo

- Ajustes de faturamento no modal do portal (Vlr Parada, Dom/Feriado, Pedágio, Ajudante, anexos).
- Download de recibos PDF.
- Aprovar viagens que não estejam em `Ag Cooperado`.
- Aprovação offline.
- Nova biblioteca de parse HTML ou HTTP.

## Fatos verificados do portal

- Login ASP.NET WebForms em `/Intranet/Login?act=3` com `__VIEWSTATE`, `__VIEWSTATEGENERATOR`, `__EVENTVALIDATION`, `__PREVIOUSPAGE`, campos `ctl00$ContentPlaceHolder1$txtLoginEmail`, `txtPassword`, `drpDatabase=StandardConnection`, `btnEnter`.
- Página autenticada `/Intranet/Pages/Gestao/rdCoop/FaturamentoCooperado` contém a tabela `ContentMain_gridPrefaturaRodacoop`.
- Colunas relevantes: Situação, Quinzena, Rota, Data, KM, Paradas, Frete, Vlr Km, Vlr Parada, Dom/Feriado, Incentivo, Total.
- O botão `Aprovar...` chama `AprovaViagemFaturamento(handle, rota)` e só aparece em linhas `Ag Cooperado`.
- Função JS: `POST /RodacoopScript.asmx/AprovaViagemFaturamento` com JSON `{'pHandle':'<handle>'}`; retorno vazio libera o modal.
- Confirmação: POST do formulário da página com `ctl00$ContentMain$hidHandleAprovar=<handle>` e `ctl00$ContentMain$btnConfirmaAprovacao=Confirmar`.
- Aviso do portal: "Após aprovar o faturamento, não será mais possível alterar as informações."

## Abordagens consideradas

1. **Integração completa agora (escolhida pelo usuário)**: sync real do portal, cards, diferenças e aprovação real. Atende o pedido inteiro; entrega maior e com escrita irreversível no portal.
2. **Cards primeiro, aprovação depois**: só UI usando `billing_records`; rápida, mas continua sem dados reais do portal.
3. **Aprovação local**: simples, porém não atende ao pedido de aprovar no portal.

## Decisões

- **Pareamento**: por data. Viagem local é comparada com o conjunto de registros RodaCoop da mesma data. Vários registros no mesmo dia aparecem listados no card e somados na comparação.
- **Sem par**: viagem local sem registro RodaCoop mostra "Sem registro RodaCoop"; data com registro RodaCoop sem viagem local gera card "Sem viagem local".
- **Diferença**: `RodaCoop − local` para valor; km e paradas com mesma convenção. Verde para positivo, vermelho para negativo, cinza para zero. Centavos preservados.
- **Aprovação**: somente em registro `Ag Cooperado` com handle do portal. Botão abre diálogo de confirmação com data, rota, valor e aviso de irreversibilidade. Após confirmar, executa pré-checagem ASMX, POST de confirmação e re-sincroniza para confirmar a nova situação.
- **Credenciais**: lidas apenas de `RodaCoopCredentialStore` em memória durante a chamada; nunca em log, código, banco ou Supabase.
- **Persistência**: estender `billing_records` (Room e Supabase) com `portal_handle` (bigint), `situacao` (text), `quinzena` (text), `operacao` (text), `tipo_viagem` (text), `apurado_em` (text/data). Room versão 3 com migração 2→3. SQL de migração Supabase versionado em `supabase/migrations/`.
- **Sync**: ao abrir Comparação com credenciais salvas e pelo botão "Atualizar RodaCoop". Erros de login/rede mantêm dados locais e mostram mensagem honesta. Sem credenciais, tela mostra estado vazio orientando salvar em Ajustes.
- **Supabase**: após pull do portal, grava os registros do usuário em `billing_records` (substituindo os do usuário) e mantém o pull existente para outros aparelhos. Se não houver sessão Supabase, mantém apenas local.
- **Filtro**: seletor de ano na Comparação, padrão ano atual; cards ordenados por data decrescente.

## Fluxo de dados

1. Usuário abre Comparação (ou toca Atualizar RodaCoop).
2. App obtém usuário/senha do cofre e abre sessão Ktor com cookies.
3. GET login + POST credenciais → sessão autenticada.
4. GET FaturamentoCooperado → parser extrai linhas da tabela.
5. App salva em Room (`billing_records`) e, se autenticado no Supabase, envia para `public.billing_records` do `user_id`.
6. Tela calcula cards com `trips` locais e registros RodaCoop do ano selecionado.
7. Aprovar: GET página nova para tokens → ASMX pré-checagem → POST confirmação → GET/pull novamente → atualiza situação.

## UI (cards)

Cabeçalho: menu, título "COMPARAÇÃO", seletor de ano, botão "Atualizar RodaCoop", estado de sync/erro.

Card de viagem:
```
29/12/2026 · Curitiba · Rota 500521435 · Ag Cooperado
Local:     R$ 356,30 · 180 km · 62 paradas
RodaCoop:  R$ 294,39 · 0 km · 62 paradas
Diferença: −R$ 61,91 (vermelho) · −180 km · 0 paradas
[ Aprovar no portal ]
```
- Local sem RodaCoop: valores RodaCoop "—", sem botão aprovar.
- Somente RodaCoop: local "—", botão aprovar se `Ag Cooperado`.
- Registro já aprovado/pago: badge da situação, sem botão.
- Card com múltiplos registros RodaCoop no mesmo dia lista cada rota e botão por rota elegível.

## Componentes técnicos

- `data/remote/RodaCoopPortalClient.kt`: login, GET da página, POST ASMX, POST confirmação. Recebe credenciais por parâmetro; não persiste nem loga.
- `data/remote/RodaCoopHtmlParser.kt`: funções puras para extrair linhas da tabela, valores pt-BR, datas dd/MM/yyyy e tokens hidden.
- `domain/ComparisonCalculator.kt`: pareamento por data, totais locais, diferenças e estado de aprovação; funções puras testáveis.
- `ui/comparison/ComparisonViewModel.kt` (ou estado no shell): orquestra sync/aprovação sem bloquear a UI.
- `data/TripRepository.kt` / `AppDatabase.kt`: campos novos, upsert/limpeza de billing do usuário.
- `ui/comparison/ComparisonScreen.kt`: cards, seletor de ano, confirmação, estados de carregamento/erro/vazio.
- `supabase/migrations/YYYYMMDD_add_rodacoop_fields.sql`.

## Critérios de aceite

- Parser testado com fixture HTML sanitizada do portal, cobrindo valores pt-BR, datas, situação, handle e linhas já aprovadas.
- Cálculo de pareamento/diferenças testado em JVM.
- Compilação release e testes existentes continuam passando.
- Tela exibe cards reais; sem dados RodaCoop mostra estado vazio honesto; nunca inventa valores.
- Aprovação só executa após diálogo de confirmação e só em `Ag Cooperado`; falha mostra erro e não altera situação local.
- Nenhuma credencial em código, log, Room, Supabase ou arquivos versionados.
- Supervisor revisa antes de commit/release.

## Riscos e limites

- Parser HTML é sensível a mudanças do portal; fixture e mensagens de erro explícitas mitigam.
- Aprovação é irreversível no portal; exige confirmação e teste controlado.
- Migração Supabase precisa ser aplicada pelo usuário (anon key não altera schema).
- Senha atual do RodaCoop está exposta em histórico antigo; deve ser trocada antes do uso real.
- Portal pode exigir filtros/período para listar viagens antigas; a primeira versão usa o que a página retorna por padrão.
