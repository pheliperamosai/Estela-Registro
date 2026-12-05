# Estela Registro Flutuante 1.0
Aplicativo Android nativo, independente, para anotação manual de experimentos. Não injeta código, não acessa memória ou arquivos de outro aplicativo, não usa captura de tela, acessibilidade, automação de toques ou internet. Não modifica mira ou FPS. A permissão de sobreposição permite apenas desenhar o painel do próprio aplicativo. Nenhuma aprovação da Garena é afirmada; use sobreposição sobre o jogo somente se permitida, caso contrário use o app fora dele. Não tente contornar bloqueios de sobreposição.

## Compilar
Opção local: abrir esta pasta no Android Studio com JDK 17, SDK 35, Gradle 8.9 e AGP 8.7.3. Sincronizar e escolher Build > Build APK(s). Ou executar `gradle :app:assembleDebug` se essas ferramentas já estiverem instaladas. Saída: `app/build/outputs/apk/debug/app-debug.apk`.

Opção remota: criar repositório privado no GitHub, enviar o conteúdo inteiro desta pasta (incluindo `.github/workflows/build.yml`) à raiz e executar Actions > Compilar Estela APK > Run workflow. Se houver push para main/master, o workflow também inicia automaticamente. Baixar o artefato Estela-Registro-APK da execução bem-sucedida e extrair o APK. A compilação remota não foi executada neste ambiente. O APK debug é assinado pela chave debug do ambiente que o compilar; uma atualização assinada com outra chave exigirá desinstalação (exporte seus registros antes).

## Usar
1. Instale o APK e abra Estela Registro. Autorize sobreposição e abra o painel. Permita notificações se desejar acesso ao controle de parada.
2. A bolha ESTELA pode ser arrastada pela barra e aberta/recolhida com um toque. O painel ocupa apenas a região visível da tela; posicione longe dos comandos do outro app.
3. Selecione FPS (Normal, Alto, Alto + quadros) e mira (Sem mira, 2x, 4x, Ponto vermelho, AWM). Não altera configuração do jogo: é só um rótulo de registro.
4. Opção rápida: toque Dano / %, informe os valores mostrados ao final de um teste e salve. Não precisa registrar tiro por tiro. Pode digitar só um dos campos. Percentuais inválidos são rejeitados (0–100).
5. Opção detalhada: registre + Capa, + Corpo, + Erro manualmente. Capa/acertos = capa / (capa + corpo); erros não entram no denominador. Não pressupõe que o jogo utilize essa mesma fórmula. Lotes são separados dos tiros individuais. Desfazer remove o último registro global, mesmo que seja de outro perfil.
6. Abra o app para copiar ou compartilhar o CSV por texto. Dados persistem localmente até desinstalação ou limpeza dos dados do app. Não há reset automático.
7. Feche pelo painel, app ou notificação. Caso o sistema ou jogo oculte a sobreposição, não há mecanismo de contorno.

## Verificação
O modelo de registro Java pode ser testado sem Android SDK. A compilação do aplicativo e testes de overlay em aparelho real ficam pendentes. Não há garantia de compatibilidade com Android/Samsung específico ou com o Free Fire.
