# Estela Registro Flutuante 1.1 — OCR experimental

Atualização do aplicativo de registro manual. Não modifica jogos, não injeta código, não acessa memória de outros processos e não envia comandos ao jogo. O OCR lê a imagem obtida pelas APIs públicas de captura de tela, após consentimento explícito. Se o Android ou aplicativo impedir captura, não há tentativa de contornar esse bloqueio.

## Compilar

No repositório existente, envie os arquivos do pacote de atualização preservando o diretório `Estela_Registro_Flutuante/`. Mantenha `.github/workflows/build.yml` na raiz (a versão v4 já corrigida). Commit em main inicia a compilação. O projeto usa Java 17, AGP 8.7.3, Gradle 8.9, Android SDK 35 e ML Kit text-recognition 16.0.1 (modelo incluído no APK). Baixe o artefato Estela-Registro-APK.

## Uso

1. Instale o APK. Caso a assinatura da compilação de depuração tenha mudado, `adb install -r` pode falhar com INSTALL_FAILED_UPDATE_INCOMPATIBLE. Exporte o CSV da versão antiga antes de qualquer desinstalação; remover o app apaga os dados locais. Não desinstale automaticamente.
2. Abra Estela. Autorize sobreposição. No botão 3, inicie a leitura automática. Autorize a captura no diálogo do Android; se disponível, escolha somente a janela do aplicativo de treino.
3. Selecione FPS e mira no painel. Recolha-o sem fechá-lo. Mantenha a tela de resultados visível por pelo menos alguns segundos para duas leituras; o intervalo mínimo é de dois segundos entre inícios de OCR, não uma garantia de latência.
4. Quando ambos os rótulos e números forem reconhecidos de forma idêntica em duas leituras consecutivas, o par é salvo como lote no CSV existente. O painel indica o resultado salvo. A repetição imediata da mesma leitura não gera novos registros. Para registrar novamente um par idêntico em um novo teste, a tela anterior deve desaparecer por pelo menos três leituras válidas sem o par. Resultados diferentes e estáveis podem ser salvos mesmo sem sair da tela; totais que mudam durante o teste podem gerar mais de um lote. Desfazer remove a última linha (não rearma a mesma captura).
5. O OCR só aceita rótulos explícitos de dano e porcentagem de cabeça; não tenta adivinhar números sem rótulos. Se não reconhecer, envie uma imagem da tela de resultados para ajustar o leitor. O modo manual continua disponível.
6. Pare a captura pela notificação, pelo botão Parar leitura automática ou fechando o painel. A projeção também termina se o Android revogar a sessão. O app não salva imagens nem texto OCR bruto; guarda somente os registros CSV. O reconhecimento ocorre localmente com ML Kit.

## Testes locais de lógica

```
javac -d out app/src/main/java/br/estela/registro/LogBook.java app/src/main/java/br/estela/registro/ResultReader.java tests/Test.java tests/TestOCR.java
java -cp out Test
java -cp out TestOCR
```

Resultado: testes antigos de CSV e 26 verificações do parser/filtro de duplicatas passaram, usando textos sintéticos. Não houve compilação Android nem teste de captura/OCR real neste ambiente. O custo de desempenho e a compatibilidade com a tela de resultados real permanecem desconhecidos. O uso de um aplicativo flutuante junto ao jogo depende das regras da plataforma.
