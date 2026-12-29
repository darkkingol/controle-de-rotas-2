# Controle de Rotas 2

App Android do Controle de Rotas, separado do repositório antigo. O nome exibido no aparelho é **Controle de Rotas**; o "2" fica apenas no repositório e no pacote técnico.

- Pacote: `com.controlederotas2.app`
- Linguagem: Kotlin + Jetpack Compose (Material 3)
- Android: `minSdk 24`, `compileSdk 35`, `targetSdk 35`
- Backend: Supabase (Auth, Postgrest e Storage)
- Tema visual: "Estrada e asfalto"

## Estado atual

- Projeto Android criado.
- Tela de Login implementada: entrar, criar conta, confirmação de e-mail e "Continuar conectado".
- Testes unitários de validação, mensagens de erro e fluxo de login.
- Demais telas entram depois da aprovação de cada mockup.

## Configuração local

Copie `local.properties.example` para `local.properties` e preencha:

```properties
sdk.dir=C\:\\Users\\SEU_USUARIO\\AppData\\Local\\Android\\Sdk
SUPABASE_URL=https://SEU-PROJETO.supabase.co
SUPABASE_ANON_KEY=SUA_ANON_PUBLIC_KEY
```

`local.properties` não é versionado. Use apenas a chave pública (`anon`/`publishable`) do Supabase no app; nunca coloque a `service_role` nem a senha do banco.

No Supabase, mantenha o provedor **Email** habilitado em Authentication e a confirmação de e-mail ligada.

## Build e testes

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

APK de debug gerado em `app\build\outputs\apk\debug\app-debug.apk`.
