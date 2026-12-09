# Quiet

Quiet e um aplicativo para Android focado no bloqueio de chamadas indesejadas, spams e golpes por meio do conceito de lista branca (whitelist). A premissa e simples: se o numero que esta ligando nao estiver na sua lista de contatos autorizados, a chamada e interceptada e encerrada sem emitir alertas ou notificacoes.

O projeto e totalmente gratuito, sem anuncios, sem paywall e sem rastreamento de dados.

## Site e downloads

O site oficial do projeto pode ser acessado em [floatingskies.github.io/Quiet](https://floatingskies.github.io/Quiet/). Para ativa-lo, abra **Settings > Pages** no GitHub e escolha a branch `main` e a pasta `/ (root)`.

* **Ultimo APK lancado:** [baixar Quiet-debug.apk](https://github.com/floatingskies/Quiet/releases/latest/download/Quiet-debug.apk).
* **Compilacoes recentes:** consulte [GitHub Actions](https://github.com/floatingskies/Quiet/actions/workflows/android-apk.yml) e baixe o artefato `Quiet-debug-apk` de uma compilacao bem-sucedida. Os artefatos ficam disponiveis por 30 dias.
* **Codigo-fonte:** [github.com/floatingskies/Quiet](https://github.com/floatingskies/Quiet).

O workflow gera um APK de depuracao em cada atualizacao da branch principal, pull request ou execucao manual. Ao enviar uma tag como `v1.0.0`, ele tambem publica o APK em um GitHub Release. O arquivo e destinado a testes: como builds de depuracao de execucoes diferentes do CI podem usar assinaturas distintas, talvez seja necessario desinstalar a versao anterior antes de instalar uma atualizacao.

---

## Como funciona

O aplicativo opera com base em uma lista de permissoes configurada pelo usuario. Qualquer numero fora dessa lista e silenciosamente descartado. A chamada e encerrada antes mesmo de o telefone tocar ou gerar notificacoes de chamada perdida.

### Comportamento da lista vazia

Caso a lista branca esteja totalmente vazia, todas as chamadas recebidas serao bloqueadas. Excecoes para numeros de emergencia (como 190, 192, 193, 197, 112 e 911) podem ser ativadas nas configuracoes para garantir que chamadas essenciais passem pelo filtro.

---

## Recursos

### Funcionalidades de bloqueio

* Bloqueio baseado estritamente em lista branca.
* Bloqueio 100% silencioso a partir do Android 7.0 (sem toque e sem notificacoes).
* Opcao para bloquear numeros privados ou ocultos.
* Opcao para bloquear chamadas internacionais.
* Bloqueio por DDD ou prefixos especificos.
* Agendamento de Modo Noturno para bloqueio temporario de todas as chamadas.
* Pausa temporaria da protecao por 1, 8 ou 24 horas, com retomada automatica.
* Regra de bypass para chamadas de emergencia (190, 192, 193, 197, 112 e 911).
* Lista de numeros bloqueados que prevalece sobre a lista de confianca (exceto emergencias liberadas).
* Deteccao de chamadores frequentes (sinalizacao automatica apos 3 ou mais tentativas).
* Historico local pesquisavel, com filtros por periodo e chamadas frequentes.
* Exportacao do historico em formato CSV.

### Recursos de usabilidade

* Importacao de contatos da agenda com um toque.
* Backup e restauracao da lista de confianca em JSON, sem substituir contatos existentes.
* Busca interna na lista branca.
* Remocao de entradas por gesto de deslize.
* Suporte a layouts responsivos para smartphones e tablets.
* Tema claro, escuro ou seguindo a configuracao do sistema.
* Agendamento noturno com selecao de minutos e validacao do intervalo.
* Interface desenvolvida em Material Design 3.

---

## Compatibilidade Android

O comportamento do bloqueio varia de acordo com a versao do sistema operacional devido as evolucoes das APIs nativas do Android:

| Versao do Android | Comportamento do sistema |
| --- | --- |
| Android 5.0 - 6.0 | Utiliza API de reflexao para executar `endCall()`. Pode ocorrer um toque curto antes da queda da chamada. |
| Android 7.0 - 9.0 | Utiliza `CallScreeningService` nativo. O bloqueio e totalmente silencioso. |
| Android 10 - 15 | Utiliza a permissao `ROLE_CALL_SCREENING`. O aplicativo gerencia a filtragem em segundo plano sem alterar o discador padrao do dispositivo. |

### Ajustes especificos por fabricante

Algumas personalizacoes do Android encerram processos em segundo plano para economizar bateria. Nesses casos, configuracoes adicionais sao recomendadas:

* Xiaomi / Redmi / POCO (MIUI/HyperOS): Ativar a opcao "Inicio automatico" nas configuracoes do aplicativo.
* Huawei (EMUI): Remover o aplicativo da otimizacao de bateria.
* Oppo / Realme (ColorOS): Permitir a criacao de processos em segundo plano.
* Samsung (OneUI) e Android Puro (Pixel, Motorola): Nao exigem ajustes adicionais na maioria dos cenarios.

---

## Compilacao e Construcao

Para compilar o projeto a partir do codigo-fonte:

1. Baixe e instale o Android Studio.
2. Abra a pasta raiz do projeto no ambiente.
3. Aguarde a sincronizacao das dependencias via Gradle.
4. Execute a compilacao direta para o dispositivo target.

Via linha de comando, com Gradle 8.9 instalado:

```bash
gradle assembleDebug
```

O arquivo binario gerado estara disponivel no diretorio:
`app/build/outputs/apk/debug/app-debug.apk`

### Requisitos de ambiente

* Android Studio (versao estavel mais recente)
* Java Development Kit (JDK) 17
* Gradle 8.9
* Android SDK Platform 35 (API level 35)

---

## Arquitetura e Tecnologias

* Linguagem: Kotlin
* SDK Minimo: API 21 (Android 5.0)
* SDK Alvo: API 35 (Android 15)
* Banco de Dados: Room (armazenamento local da whitelist e do historico de bloqueios)
* Interface do Usuario: Material Design 3 com ViewBinding
* Concorrencia: Kotlin Coroutines
* Padrao Arquitetural: Camadas desacopladas utilizando Activity, ViewModel e DAOs do Room

---

## Estrutura do Projeto

```text
Quiet/
├── app/src/main/java/org/floatingskies/quiet/
│   ├── App.kt                       # Classe de aplicacao e canais de notificacao
│   ├── MainActivity.kt              # Painel principal com controles e metricas
│   ├── data/
│   │   ├── AppDatabase.kt           # Configuracao do banco de dados Room
│   │   ├── WhitelistDao.kt / Entity.kt # Mapeamento e operacoes da lista branca
│   │   └── BlockedCallDao.kt / Entity.kt # Mapeamento e operacoes do log de bloqueios
│   ├── service/
│   │   └── CallBlockerService.kt    # Servico de triagem e bloqueio de chamadas
│   ├── receiver/
│   │   ├── CallReceiver.kt          # Manipulador legado para Android 5 e 6
│   │   └── BootReceiver.kt          # Restaurador de servico pos-inicializacao
│   ├── ui/
│   │   ├── onboarding/              # Fluxo de solicitacao de permissoes
│   │   ├── whitelist/               # Interface de gerenciamento da lista branca
│   │   ├── blocked/                 # Visualizacao do historico de chamadas retidas
│   │   ├── settings/                # Preferencias e parametros de bloqueio
│   │   └── dialer/                  # Atividade proxy para ROLE_CALL_SCREENING
│   └── util/
│       ├── PhoneUtils.kt            # Normalizacao e validacao de numeros
│       ├── PermissionHelper.kt      # Verificacao de permissoes em tempo de execucao
│       └── PrefsManager.kt          # Gerenciador de preferencias locais
└── app/src/main/res/
    ├── layout/                      # Layouts XML para smartphones e tablets
    ├── values/                      # Estilos, dimensoes e strings padrao
    ├── values-sw600dp/              # Dimensoes otimizadas para tablets
    └── values-night/                # Recursos para o tema escuro
```

---

## Resolucao de Problemas

| Problema | Causa Provavel | Solucao |
| --- | --- | --- |
| Chamadas nao estao sendo bloqueadas | Falta de definicao da funcao padrao no Android 10+ | Definir o Quiet como o aplicativo padrao de filtragem de chamadas no onboarding. |
| O dialogo de permissao nao e exibido | Permissao do sistema pendente | Selecionar o botao de configuracao na tela de onboarding do app. |
| Chamadas bloqueadas continuam aparecendo como perdidas | Limitacao da versao do sistema | Esse comportamento ocorre no Android 5 e 6. No Android 7 ou superior as notificacoes sao omitidas. |
| O aplicativo para de funcionar apos algum tempo | Otimizacao agressiva de bateria do fabricante | Adicionar o Quiet a lista de excecoes de economia de bateria do sistema. |

---

## Aviso Legal

O Quiet e uma ferramenta de filtragem numerica local e nao substitui registros nem protecoes policiais. Caso esteja enfrentando tentativas sistematicas de fraude ou assedio, formalize a denuncia junto aos orgaos competentes, como a Anatel e a Policia Civil.

---

## Licenca

Projeto originalmente criado por arikcloss, distribuido sob modelo totalmente open-source. O codigo-fonte e livre para modificacao, estudo e redistribuicao.
