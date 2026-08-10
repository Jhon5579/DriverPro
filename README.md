# Driver Pro - Controle de Ganhos (Android nativo)

App Android nativo em **Kotlin + Jetpack Compose + Material 3 + Room (MVVM)** para
motoristas de aplicativo controlarem ganhos, gastos, metas e lucro real.

## Funcionalidades

- Splash screen animada com logo e frase "Controle seus ganhos. Dirija melhor."
- Cadastro do motorista (foto da galeria, nome, cidade, carro/moto, marca, modelo, ano)
- Configuracao de custos (combustivel R$/l, consumo km/l, manutencao mensal, outros)
- Dashboard com semaforo de desempenho (vermelho / laranja / amarelo / verde)
  calculado por meta atingida + lucro liquido + R$/KM + R$/hora
- Cards: ganho bruto, gastos, lucro liquido, KM rodados, horas, R$/KM
- Metas diaria, semanal e mensal com barras de progresso e mensagem de parabens
- Lancamento de ganhos (Uber / 99 / Outro) com calculo automatico de R$/KM e R$/hora
- Controle de gastos por categoria (Combustivel, Manutencao, Alimentacao, Lavagem, Outros)
- Calendario mensal com cores por desempenho e resumo do dia
- Relatorios diario / semanal / mensal com grafico de barras
- Melhor e pior corrida com comparacao percentual automatica
- Analise do motorista (mensagens automaticas de inteligencia de desempenho)
- Configuracoes: tema escuro, backup futuro, politica de privacidade, sobre
- Estrutura pronta para AdMob e plano Premium (`monetization/Monetization.kt`)

## Estrutura

```
app/src/main/java/com/driverpro/app/
├─ data/            Room: entidades, DAOs, database, repositorio, Prefs
├─ viewmodel/       MainViewModel (MVVM)
├─ ui/theme/        Tema escuro profissional (verde/amarelo/vermelho)
├─ ui/components/   Semaforo, cards, barras de meta, grafico, banner de anuncio
├─ ui/screens/      Splash, Perfil, Dashboard, Ganhos, Gastos, Calendario, Relatorios, Config
├─ ui/nav/          Navegacao com barra inferior
└─ monetization/    AdMob / Premium (preparado)
```

## Como abrir e compilar

1. Instale o **Android Studio Ladybug (2024.2)** ou mais novo, com **JDK 17**.
2. `File > Open` e selecione a pasta `DriverPro`.
3. O projeto nao inclui o binario do Gradle Wrapper. Na primeira abertura o
   Android Studio baixa o Gradle automaticamente. Se preferir pelo terminal,
   rode uma vez: `gradle wrapper --gradle-version 8.7`
4. Aguarde o **Gradle Sync** baixar as dependencias.
5. Rode no emulador ou celular com `Run > Run 'app'`.

## Gerar APK

- `Build > Build Bundle(s) / APK(s) > Build APK(s)`
- Saida: `app/build/outputs/apk/debug/app-debug.apk`
- Terminal: `./gradlew assembleDebug` (ou `assembleRelease`)

## Gerar AAB para a Google Play

1. `Build > Generate Signed Bundle / APK > Android App Bundle`
2. Crie ou selecione sua **keystore** (.jks) e preencha as senhas.
3. Escolha a variante `release` e finalize.
4. Saida: `app/build/outputs/bundle/release/app-release.aab`
5. Terminal: `./gradlew bundleRelease`

## Ativar o Google AdMob (futuro)

1. `app/build.gradle.kts`: adicione
   `implementation("com.google.android.gms:play-services-ads:23.5.0")`
2. `AndroidManifest.xml`: descomente o `meta-data` com o `APPLICATION_ID`.
3. `monetization/Monetization.kt`: descomente `MobileAds.initialize(context)`.
4. `ui/components/AdBanner.kt`: troque o placeholder por um `AndroidView { AdView(it) }`.

## Firebase (futuro)

Adicione o `google-services.json` em `app/`, o plugin
`com.google.gms.google-services` e sincronize. O repositorio
(`data/DriverRepository.kt`) ja isola o acesso a dados para facilitar o backup em nuvem.

## Aviso

O Driver Pro nao possui vinculo com Uber ou 99.
