# Quebra-Cabeça em Blocos

Jogo Android de encaixar peças em um tabuleiro 8×8, com tema de joias. O objetivo é posicionar as peças de forma estratégica para completar linhas e colunas, que somem e geram pontos. A partida termina quando nenhuma das peças disponíveis cabe mais no tabuleiro.

Projeto desenvolvido como **Trabalho Final** da disciplina **Desenvolvimento de Aplicativos para Dispositivos Móveis** do curso de Análise e Desenvolvimento de Sistemas da **PUC Goiás**, com o Prof. Fernando Gonçalves Abadia.

---

## Sumário

- [Equipe](#equipe)
- [Como jogar](#como-jogar)
- [Pontuação](#pontuação)
- [Modos de jogo](#modos-de-jogo)
- [Telas do aplicativo](#telas-do-aplicativo)
- [Funcionalidades](#funcionalidades)
- [Recorde e configurações locais](#recorde-e-configurações-locais)
- [Integração com o WebService](#integração-com-o-webservice)
- [Funcionamento offline e tratamento de erros](#funcionamento-offline-e-tratamento-de-erros)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Créditos dos sons](#créditos-dos-sons)
- [Tecnologias](#tecnologias)
- [Como executar](#como-executar)
- [Como verificar a integração no Logcat](#como-verificar-a-integração-no-logcat)

---

## Equipe

| Integrante | Responsabilidade |
|---|---|
| **Hemily Barbuda de Jesus Ramos** | Lógica do jogo: tabuleiro, peças, encaixe, limpeza de linhas e colunas, pontuação e fim de partida |
| **Gabriel Brito Falcão** | Integração com o WebService (envio e consulta de partidas) e tela de Histórico com RecyclerView |
| **Sophia Eduarda Lima** | Tela inicial, tela de perfil (apelido + foto com a câmera), recorde local, identidade visual, sons e documentação |

---

## Como jogar

1. Ao abrir o jogo pela primeira vez, aparece a tela **Crie seu perfil**: informe um **apelido** e, se quiser, **tire uma foto** com a câmera. O apelido identifica suas partidas no histórico e a foto aparece na tela inicial. Os dois ficam salvos no aparelho e podem ser trocados em **Configurações → Editar perfil** ou tocando na foto da tela inicial.
2. Na tela inicial, toque em **Clássico**.
3. Abaixo do tabuleiro aparecem **3 peças** de formatos diferentes.
4. **Segure uma peça e arraste** até o tabuleiro. Enquanto ela é arrastada, fica do tamanho das casas e uma **prévia** em amarelo-claro mostra exatamente onde ela vai ficar.
5. **Solte** para encaixar. Se a peça não couber naquele lugar, a prévia não aparece e a peça volta para baixo.
6. Quando uma **linha ou coluna** fica completamente preenchida, ela é removida e você ganha pontos.
7. Depois que as 3 peças forem usadas, chegam **3 peças novas**.
8. No modo Clássico, a partida **termina quando nenhuma das peças restantes cabe** em lugar nenhum do tabuleiro.
9. Ao final, uma janela mostra o resultado e permite **jogar novamente** ou **voltar ao início**.

A qualquer momento é possível **desistir** da partida. O jogo pede confirmação antes de encerrar.

---

## Pontuação

| Ação | Pontos |
|---|---|
| Cada quadradinho de peça colocado no tabuleiro | 1 ponto |
| Cada linha ou coluna removida | 10 pontos |
| Combo (várias linhas ou colunas removidas na mesma jogada) | os pontos das linhas são multiplicados pela quantidade removida |

**Exemplos:**
- 1 linha removida: 10 pontos
- 2 linhas na mesma jogada: (10 + 10) × 2 = 40 pontos
- 3 linhas na mesma jogada: (10 + 10 + 10) × 3 = 90 pontos

Os combos também mostram uma mensagem animada sobre o tabuleiro:

| Linhas removidas de uma vez | Mensagem |
|---|---|
| 2 | Ótimo! |
| 3 | Excelente! |
| 4 | Incrível! |
| 5 ou mais | Espetacular! |

A pontuação é atualizada **em tempo real** no topo da tela durante toda a partida.

---

## Modos de jogo

### Clássico
Modo principal e sem fim definido: enquanto houver espaço, novas peças continuam chegando. O objetivo é fazer a maior pontuação possível e superar o recorde.

A partida **termina somente quando nenhuma das peças disponíveis cabe no tabuleiro**. Não existe vitória nesse modo: o desafio é quantos pontos o jogador consegue fazer antes de o tabuleiro travar.

**O recorde e o histórico do WebService consideram apenas o modo Clássico**, para que todas as pontuações sejam comparadas nas mesmas condições.

### Aventura (em desenvolvimento)
Modo dividido em níveis, cada um com uma **meta** mostrada no topo da tela. Existem dois tipos de nível:

| Tipo de nível | Meta | Como avança |
|---|---|---|
| **Meta de pontos** | Atingir uma pontuação, por exemplo 300 pontos | A barra de progresso sobe conforme o jogador encaixa peças e remove linhas, seguindo as mesmas regras de pontuação do Clássico |
| **Meta de joias** | Coletar uma quantidade de cada joia, por exemplo 14 diamantes e 14 corações | O nível começa com alguns blocos já no tabuleiro, alguns com joias, e as peças também podem trazer joias. Ao remover a linha ou coluna onde está uma joia, ela é coletada e o número da meta diminui |

**Vitória e derrota**

| Resultado | Quando acontece | O que aparece |
|---|---|---|
| **Vitória** | A meta é atingida (pontuação alcançada ou todas as joias coletadas) | Mensagem "Muito bem!" e janela com os botões **Próximo nível** e **Início** |
| **Derrota** | Nenhuma peça cabe mais no tabuleiro antes de a meta ser atingida | Janela "Não foi dessa vez" com os botões **Tentar de novo** e **Início** |

Quando o jogador chega à metade da meta, aparece a mensagem **"50% concluído"**.

**Níveis**

| Nível | Tipo | Dificuldade |
|---|---|---|
| 1 | Meta de pontos | Normal |
| 2 | Meta de joias | Normal |
| 3 | Meta de joias, com mais blocos iniciais no tabuleiro | **Difícil** (botão de acesso em destaque) |

O nível alcançado fica salvo no aparelho, então o jogador continua de onde parou.

---

## Telas do aplicativo

| Tela | O que mostra |
|---|---|
| **Perfil** | Aparece na primeira abertura: foto redonda tirada com a câmera, campo do apelido e botão Começar a jogar. Também serve para editar o perfil depois |
| **Inicial** | Nome do jogo, foto e apelido do jogador, recorde atual, os botões Clássico, Aventura e Histórico e a engrenagem das Configurações |
| **Jogo** | Pontuação atual, recorde, tabuleiro 8×8, as 3 peças disponíveis e o botão Desistir |
| **Fim de partida (Clássico)** | Janela (AlertDialog) com a pontuação final, aviso de novo recorde e as opções Jogar novamente e Início |
| **Histórico** | Lista (RecyclerView) com as partidas da equipe, alternando entre Últimas 10 e Top 10 |
| **Configurações** | Cartão do perfil (foto, apelido e botão Editar perfil) e interruptores para ligar e desligar os sons e a vibração |

---

## Funcionalidades

### Obrigatórias
- [x] Tela inicial com identidade visual, recorde e botões de Novo Jogo e Histórico
- [x] Pontuação em tempo real
- [x] Feedback visual das jogadas (peça acompanhando o dedo, prévia do encaixe, linhas removidas, combos)
- [x] Fim de partida claro, quando nenhuma peça cabe mais
- [x] AlertDialog de fim de jogo com pontuação, "Jogar novamente" e "Início"
- [x] Confirmação ao desistir da partida
- [x] Recorde salvo, exibido e atualizado com SharedPreferences
- [x] Envio da partida ao WebService (POST) ao final do jogo
- [x] Consulta das partidas no WebService (GET)
- [x] Tela de Histórico com RecyclerView: últimas 10 partidas e top 10 pontuações
- [x] Data, pontuação e jogador em cada item do histórico
- [x] Destaque visual para os 3 primeiros colocados (ouro, prata e bronze)
- [x] Mensagens para histórico vazio e para falha de conexão
- [x] Jogo funcionando sem internet, mantendo o recorde local

### Extras
- [x] Peças arrastadas com o dedo, com prévia de onde vão encaixar
- [x] Mensagens animadas de combo ("Ótimo!", "Excelente!", "Incrível!", "Espetacular!")
- [x] Sons de encaixe, linha removida, combo, fim de jogo e novo recorde
- [x] Vibração ao remover linhas e no fim da partida
- [x] Tela de Configurações (perfil, sons e vibração)
- [x] Tela de perfil com apelido e foto tirada pela câmera (FileProvider), exibida na tela inicial
- [ ] Modo Aventura com níveis de meta de pontos e meta de joias
- [ ] Barra de progresso da meta nos níveis de pontos
- [ ] Mensagens de progresso ("25% concluído", "50% concluído", "Muito bem!")
- [ ] Animação de limpeza: as casas da linha removida mostram um 👍 antes de sumir
- [ ] Pontos ganhos aparecendo sobre o tabuleiro
- [ ] Mensagem especial ao completar todos os níveis da Aventura
- [x] Anúncios de teste (AdMob): banner no Histórico e anúncio em tela cheia ao jogar novamente

---

## Recorde e configurações locais

O recorde é guardado no próprio aparelho com **SharedPreferences**, então continua salvo mesmo depois de fechar o app ou sem internet.

- Ao abrir a tela inicial e a tela de jogo, o recorde salvo é lido e exibido.
- Ao final de cada partida, a pontuação é comparada com o recorde.
- Se for maior, o recorde é atualizado e a janela de fim de jogo avisa que houve um **novo recorde**.

Também ficam salvos em SharedPreferences o **apelido** e as opções de **sons** e **vibração**. A **foto do perfil** fica na pasta interna do app (`files/fotos/perfil.jpg`). Todos os nomes usados estão reunidos na classe `Preferencias`, para que todas as telas leiam e gravem os mesmos dados.

---

## Integração com o WebService

O jogo usa o WebService disponibilizado pelo professor para registrar as partidas e montar o histórico.

| Item | Valor |
|---|---|
| Endereço | `https://ferdinandizdoom.com/trabalho_final/api/jogadas.php` |
| Formato | JSON |
| Grupo da equipe | `GHS-blocks` |

O campo `grupo` separa as partidas deste jogo das partidas dos outros projetos da turma, já que o banco é compartilhado.

Toda a comunicação fica concentrada na classe `ApiClient`. As requisições rodam em segundo plano (ExecutorService) e o resultado volta para a tela principal (Handler), para não travar o jogo.

### Envio da partida (POST)

Disparado automaticamente ao final de cada partida, inclusive quando o jogador desiste.

**Requisição**
```
POST https://ferdinandizdoom.com/trabalho_final/api/jogadas.php
Content-Type: application/json
```

```json
{
  "jogador": "apelido",
  "grupo": "GHS-blocks",
  "pontuacao": 150,
  "duracao": 60,
  "novoRecorde": true
}
```

| Campo | Tipo | Descrição |
|---|---|---|
| `jogador` | texto | Apelido escolhido pelo jogador |
| `grupo` | texto | Identificador da equipe no WebService |
| `pontuacao` | número | Pontos feitos na partida |
| `duracao` | número | Duração da partida, em segundos |
| `novoRecorde` | verdadeiro/falso | Indica se a partida superou o recorde local |

A data não é enviada: o servidor registra a data atual automaticamente.

### Consulta do histórico (GET)

**Últimas 10 partidas da equipe**
```
GET https://ferdinandizdoom.com/trabalho_final/api/jogadas.php?grupo=GHS-blocks&limite=10
```

**Resposta**
```json
{
  "sucesso": true,
  "jogadas": [
    {
      "id": 1,
      "jogador": "apelido",
      "grupo": "GHS-blocks",
      "data": "2026-12-06",
      "pontuacao": 150,
      "duracao": 60
    }
  ]
}
```

| Lista | Como é montada |
|---|---|
| **Últimas 10** | O servidor já devolve as partidas da mais recente para a mais antiga, então o app usa o filtro `limite=10` |
| **Top 10** | O servidor não ordena por pontuação, então o app busca as partidas do grupo, ordena da maior para a menor pontuação e exibe as 10 primeiras |

O JSON recebido é lido com `JSONObject` e `JSONArray`, convertido em uma lista de objetos `Jogada` e exibido na RecyclerView.

---

## Funcionamento offline e tratamento de erros

| Situação | Comportamento do app |
|---|---|
| Sem internet durante a partida | O jogo funciona normalmente |
| Sem internet ao terminar a partida | O recorde local é salvo e o app avisa que não foi possível enviar a partida |
| Sem internet ao abrir o Histórico | Mensagem de falha de conexão com o botão "Tentar novamente" |
| Nenhuma partida cadastrada | Mensagem informando que ainda não há partidas |
| Servidor demorando para responder | Indicador de carregamento enquanto aguarda, com tempo limite de 8 segundos |

---

## Estrutura do projeto

```
app/src/main/
├── java/br/com/blocos/quebracabeca/
│   ├── MainActivity.java           → tela inicial
│   ├── JogoActivity.java           → partida
│   ├── HistoricoActivity.java      → histórico de partidas
│   ├── ConfiguracoesActivity.java  → perfil, sons e vibração
│   ├── PerfilActivity.java         → apelido e foto do jogador
│   ├── FotoPerfil.java             → salva e mostra a foto do perfil
│   ├── Preferencias.java           → nomes usados no SharedPreferences
│   ├── UiInsets.java               → ajuste das margens da tela
│   ├── model/
│   │   ├── Peca.java               → formatos das peças e sorteio
│   │   └── Jogada.java             → partida vinda do WebService
│   ├── adapter/
│   │   └── JogadaAdapter.java      → adapter da RecyclerView do histórico
│   └── rede/
│       └── ApiClient.java          → GET e POST no WebService
└── res/
    ├── anim/      → animações das mensagens de combo
    ├── drawable/  → fundos, cartões e ícone de configurações
    ├── layout/    → telas e item da lista
    ├── raw/       → sons do jogo
    └── values/    → textos (strings.xml) e cores (colors.xml)
```

---

## Créditos dos sons

Efeitos sonoros do [Pixabay](https://pixabay.com/sound-effects/), de uso livre:

| Som | Autor |
|---|---|
| Encaixe da peça | DRAGON-STUDIO |
| Linha removida | Universfield |
| Combo | Koi Roylers |
| Fim de jogo | Mori_sound |
| Novo recorde | Nicholas Panek |

---

## Tecnologias

| Recurso | Uso no projeto |
|---|---|
| Java + layouts XML (Views) | Linguagem e interface |
| View Binding | Acesso aos componentes das telas |
| OnTouchListener + MotionEvent | Arrastar as peças até o tabuleiro |
| RecyclerView | Lista do histórico |
| AlertDialog | Fim de partida e confirmação de desistência |
| SharedPreferences | Recorde, apelido, sons e vibração |
| HttpURLConnection | Requisições GET e POST |
| ExecutorService + Handler | Rede em segundo plano sem travar a tela |
| JSONObject / JSONArray | Montagem e leitura dos dados do WebService |
| Animation (res/anim) | Mensagens de combo aparecendo e sumindo |
| SoundPool e MediaPlayer | Efeitos curtos (encaixe, linha, combo) e sons longos (fim, recorde) |
| Vibrator | Vibração ao remover linhas e no fim da partida |
| Câmera (ActivityResultContracts.TakePicture) + FileProvider | Foto do perfil do jogador |
| ShapeableImageView | Foto do perfil em formato redondo |

- minSdk 28 (Android 9) · targetSdk 36
- Android Studio com Gradle (Kotlin DSL)

---

## Como executar

1. No Android Studio, acesse **File → New → Project from Version Control**.
2. Cole o endereço deste repositório e clique em **Clone**.
3. Aguarde a sincronização do Gradle.
4. Execute em um emulador ou aparelho com **Android 9 ou superior**.

Para o envio das partidas e o histórico funcionarem, o aparelho precisa estar conectado à internet. Sem conexão, o jogo continua funcionando e o recorde local é mantido.

---

## Como verificar a integração no Logcat

As chamadas ao WebService e os eventos da partida são registrados no **Logcat** do Android Studio.
1. Execute o app pelo Android Studio.
2. Abra a aba **Logcat**.
3. Filtre pela tag desejada:
    - **`WebService`**: endereço chamado, JSON enviado no POST e resposta do servidor;
    - **`JogoActivity`**: fim de partida, pontuação, duração e indicação de novo recorde.

Isso permite acompanhar a comunicação com o servidor durante a demonstração.
