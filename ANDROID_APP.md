# Nosso Tempo — app Android

App simples em Kotlin + Jetpack Compose que mostra há quanto tempo você e sua namorada estão juntos, em dias, horas, minutos e segundos — com um widget para a tela inicial (e tela de bloqueio, em aparelhos que suportam).

## Como abrir e rodar

1. Abra a pasta raiz deste repositório no **Android Studio** (Koala/Ladybug ou mais recente). O Studio detecta o `settings.gradle.kts` e gera o Gradle Wrapper automaticamente na primeira sincronização.
   - Se preferir linha de comando, rode `gradle wrapper` uma vez (com o Gradle instalado) para gerar `gradlew`/`gradlew.bat`, e depois `./gradlew assembleDebug`.
2. Rode o módulo `app` em um dispositivo/emulador com Android 8.0 (API 26) ou superior.
3. Na primeira abertura, toque em **"Escolher data"** e selecione o dia em que vocês começaram a namorar. A tela principal passa a mostrar o contador ao vivo (dias / horas / minutos / segundos).

## Adicionando o widget

- **Tela inicial:** toque e segure num espaço vazio → Widgets → procure por "Nosso Tempo" → arraste para a tela.
- **Tela de bloqueio:** o widget é registrado com a categoria `keyguard`, então em aparelhos que ainda oferecem widgets de tela de bloqueio pelas próprias configurações do fabricante (ex.: alguns Samsung com One UI, em *Ajustes → Tela de bloqueio → Widgets*) ele deve aparecer na lista.
  - **Importante:** o Android "puro" (AOSP/Pixel) removeu o suporte a widgets na tela de bloqueio a partir do Android 5.0 — hoje isso só existe em customizações de alguns fabricantes. Não há como o app "forçar" esse recurso onde o sistema não oferece essa opção nativamente.

## Como o contador em tempo real funciona sem gastar bateria

O widget usa um `Chronometer` nativo do Android para a parte de horas:minutos:segundos — esse componente é atualizado pelo próprio processo do launcher a cada segundo, sem exigir que o app fique rodando em segundo plano. Um alarme exato (`AlarmManager`) é reagendado uma vez por dia só para "virar" a contagem de dias no horário certo, e é restaurado automaticamente após reiniciar o aparelho.

## Estrutura principal

- `MainActivity.kt` — tela em Compose com seletor de data e contador ao vivo.
- `TimeTogetherPrefs.kt` — persiste a data escolhida.
- `TimeTogetherCalculator.kt` — cálculo de dias/horas/minutos/segundos, usado pela tela e pelo widget.
- `widget/TimeTogetherWidgetProvider.kt` — lógica do widget (RemoteViews + Chronometer).
- `widget/WidgetUpdateScheduler.kt` — agenda a virada diária via `AlarmManager`.
- `widget/BootReceiver.kt` — re-agenda tudo após reiniciar o celular.
