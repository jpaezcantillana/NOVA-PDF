# NOVA PDF para Android

<div align="center">
  <img src="assets/cover.png" width="100%" alt="Portada del proyecto">
</div>

**NOVA PDF** é um leitor de PDF e biblioteca de documentos para Android, desenvolvido com Kotlin e Jetpack Compose. A aplicação prioriza o uso offline: permite abrir, ler e organizar PDFs no próprio dispositivo, sem conta e sem enviar documentos para a nuvem.

**Outros idiomas:** [English](README.md) · [Español](README.es.md) · [简体中文](README.zh-CN.md) · [हिन्दी](README.hi.md) · [العربية](README.ar.md) · [Français](README.fr.md) · [বাংলা](README.bn.md) · [Русский](README.ru.md) · [اردو](README.ur.md) · [Bahasa Indonesia](README.id.md)

## Recursos desta versão

- Importação de PDFs pelo seletor de arquivos do Android e abertura de PDFs recebidos de outros aplicativos.
- Renderização sob demanda com o `PdfRenderer` nativo do Android e zoom por pinça.
- Biblioteca local persistente com nome, tamanho, número de páginas, última abertura e progresso de leitura.
- Alteração do **nome exibido dentro do NOVA PDF** pelo menu do documento. O nome é salvo no Room e permanece após reiniciar o app; o arquivo original não é renomeado nem modificado.
- Favoritos, busca por nome, marcadores de página, notas privadas e retomada da última página.
- Busca de texto no PDF no Android 15 (API 35) ou superior.
- Criação de PDF a partir de uma ou várias imagens e compartilhamento pelo Android.
- Temas claro, escuro e do sistema.
- 11 idiomas: espanhol, inglês, chinês simplificado, hindi, árabe, francês, português, bengali, russo, urdu e indonésio, além do idioma do sistema.
- Os PDFs não são enviados a servidores pelo aplicativo.

## Estado do projeto

Este repositório contém a primeira etapa do projeto. **Nem todos os recursos da especificação original estão implementados.** Desenho e marcações visuais nas páginas, incorporação de anotações ao PDF, OCR, scanner com câmera, mesclagem, divisão, compressão, reorganização de páginas, edição de formulários e assinaturas ainda não estão disponíveis.

A compilação e os testes em um dispositivo Android físico não foram executados no ambiente atual. Faça a validação antes de publicar uma versão.

## Tecnologias e requisitos

Kotlin, Jetpack Compose, Material 3, MVVM, Navigation Compose, Room, DataStore, Android Storage Access Framework, `PdfRenderer`, `PdfDocument` e AndroidX AppCompat. Requer Android Studio, JDK 17, Android SDK Platform 37 e Android 8.0 (API 26) ou superior. A primeira sincronização Gradle precisa de internet.

## Abrir e executar

Abra no Android Studio a pasta `NovaPDF` que contém `settings.gradle.kts`, instale o Android SDK Platform 37 quando solicitado, aguarde a sincronização Gradle e execute `app`. No Windows, gere o APK debug com:

```bat
gradlew.bat assembleDebug
```

Para gerar o AAB, execute `gradlew.bat bundleRelease` e configure a assinatura de release com segurança antes da distribuição.

## Importar, manter e renomear PDFs

Escolha **Open a PDF** ou **Import** no seletor Android. O app mantém a permissão URI persistente quando o provedor permite; para PDFs compartilhados com permissão temporária, copia o arquivo para o armazenamento privado do app. Para alterar o nome exibido na biblioteca, abra o menu de três pontos do documento e selecione **Rename**. O nome é salvo no NOVA PDF; o arquivo original não é renomeado. **Remove from library** apaga apenas o registro do app. Cópias privadas são removidas ao limpar os dados do app ou desinstalá-lo.

## Privacidade e testes

Não é necessário conta nem permissão geral de armazenamento ou Internet. Os PDFs são processados no dispositivo. Há testes unitários para normalização de nomes (`gradlew.bat test`). Testes instrumentados exigem emulador ou dispositivo (`gradlew.bat connectedAndroidTest`). Consulte [ARCHITECTURE.md](ARCHITECTURE.md) e [ROADMAP.md](ROADMAP.md). Ainda não foi escolhida uma licença open source para o projeto.
