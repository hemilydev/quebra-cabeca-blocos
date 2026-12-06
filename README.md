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
- [Recorde local](#recorde-local)
- [Integração com o WebService](#integração-com-o-webservice)
- [Funcionamento offline e tratamento de erros](#funcionamento-offline-e-tratamento-de-erros)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Tecnologias](#tecnologias)
- [Como executar](#como-executar)
- [Como verificar a integração no Logcat](#como-verificar-a-integração-no-logcat)

---

## Equipe

| Integrante | Responsabilidade |
|---|---|
| **Hemily Barbuda de Jesus Ramos** | Lógica do jogo: tabuleiro, peças, encaixe, limpeza de linhas e colunas, pontuação e fim de partida |
| **Gabriel Brito Falcão** | Integração com o WebService (envio e consulta de partidas) e tela de Histórico com RecyclerView |
| **Sophia Eduarda Lima** | Tela inicial, apelido do jogador, recorde local, identidade visual, sons e documentação |

---

## Como jogar

1. Ao abrir o jogo pela primeira vez, informe um **apelido**. Ele fica salvo no aparelho e é usado para identificar suas partidas no histórico.
2. Na tela inicial, toque em **Novo Jogo**.
3. Abaixo do tabuleiro aparecem **3 peças** de formatos diferentes.
4. **Toque em uma peça** para selecioná-la e depois **toque na casa do tabuleiro** onde quer encaixá-la. A casa tocada corresponde ao canto superior esquerdo da peça.
5. Se a peça não couber naquela posição, o jogo avisa e nada é colocado.
6. Quando uma **linha ou coluna** fica completamente preenchida, ela é removida e você ganha pontos.
7. Depois que as 3 peças forem usadas, chegam **3 peças novas**.
8. No modo Clássico, a partida **termina quando nenhuma das peças restantes cabe** em lugar nenhum do tabuleiro. No modo Aventura, o nível também pode terminar com **vitória**, quando a meta é atingida (veja [Modos de jogo](#modos-de-jogo)).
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

Os combos também mostram uma mensagem na tela:

| Linhas removidas de uma vez | Mensagem |
|---|---|
| 2 | Ótimo! |
| 3 | Excelente! |
| 4 ou mais | Incrível! |

A pontuação é atualizada **em tempo real** no topo da tela durante toda a partida.

---

## Modos de jogo

### Clássico
Modo principal e sem fim definido: enquanto houver espaço, novas peças continuam chegando. O objetivo é fazer a maior pontuação possível e superar o recorde.

A partida **termina somente quando nenhuma das peças disponíveis cabe no tabuleiro**. Não existe vitória nesse modo: o desafio é quantos pontos o jogador consegue fazer antes de o tabuleiro travar.

**O recorde e o histórico do WebService consideram apenas o modo Clássico**, para que todas as pontuações sejam comparadas nas mesmas condições.

### Aventura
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
| **Inicial** | Nome do jogo, recorde atual, apelido do jogador e os botões Clássico, Aventura e Histórico |
| **Jogo** | Pontuação atual, recorde, tabuleiro 8×8, as 3 peças disponíveis e o botão Desistir |
| **Fim de partida (Clássico)** | Janela (AlertDialog) com a pontuação final, aviso de novo recorde e as opções Jogar novamente e Voltar ao início |
| **Fim de nível (Aventura)** | Janela de vitória (Próximo nível / Início) ou de derrota (Tentar de novo / Início) |
| **Histórico** | Lista (RecyclerView) com as partidas da equipe, alternando entre Últimas 10 e Top 10 |

---

## Funcionalidades

### Obrigatórias
- [ ] Tela inicial com identidade visual, recorde e botões de Novo Jogo e Histórico
- [ ] Pontuação em tempo real
- [ ] Feedback visual das jogadas (peça selecionada, encaixe inválido, linhas removidas, combos)
- [ ] Fim de partida claro, quando nenhuma peça cabe mais
- [ ] AlertDialog de fim de jogo com pontuação, "Jogar novamente" e "Voltar ao início"
- [ ] Confirmação ao desistir da partida
- [ ] Recorde salvo, exibido e atualizado com SharedPreferences
- [ ] Envio da partida ao WebService (POST) ao final do jogo
- [ ] Consulta das partidas no WebService (GET)
- [ ] Tela de Histórico com RecyclerView: últimas 10 partidas e top 10 pontuações
- [ ] Data, pontuação e jogador em cada item do histórico
- [ ] Destaque visual para os 3 primeiros colocados (ouro, prata e bronze)
- [ ] Mensagens para histórico vazio e para falha de conexão
- [ ] Jogo funcionando sem internet, mantendo o recorde local

### Extras
- [ ] Modo Aventura com níveis de meta de pontos e meta de joias
- [ ] Barra de progresso da meta nos níveis de pontos
- [ ] Mensagens de progresso ("25% concluído", "50% concluído", "Muito bem!")
- [ ] Mensagens variadas de incentivo nas boas jogadas ("Perfeito!", "Espetacular!", "Maravilhoso!")
- [ ] Animação de limpeza: as casas da linha removida mostram um 👍 antes de sumir
- [ ] Pontos ganhos aparecendo sobre o tabuleiro
- [ ] Mensagem especial ao completar todos os níveis da Aventura
- [ ] Sons de encaixe, remoção de linhas e fim de jogo
- [ ] Animações ao remover linhas e ao exibir combos
- [ ] Anúncios de teste com AdMob (banner e intersticial)

---

## Recorde local

O recorde é guardado no próprio aparelho com **SharedPreferences**, então continua salvo mesmo depois de fechar o app ou sem internet.

- Ao abrir a tela inicial e a tela de jogo, o recorde salvo é lido e exibido.
- Ao final de cada partida, a pontuação é comparada com o recorde.
- Se for maior, o recorde é atualizado e a janela de fim de jogo avisa que houve um **novo recorde**.

O apelido do jogador e o progresso do modo Aventura também ficam salvos em SharedPreferences.

---

## Integração com o WebService

O jogo usa o WebService disponibilizado pelo professor para registrar as partidas e montar o histórico.

| Item | Valor |
|---|---|
| Endereço | `https://ferdinandizdoom.com/trabalho_final/api/jogadas.php` |
| Formato | JSON |
| Grupo da equipe | `GHS-blocks` |

O campo `grupo` separa as partidas deste jogo das partidas dos outros projetos da turma, já que o banco é compartilhado.

Toda a comunicação fica concentrada em uma única classe de rede. As requisições rodam em segundo plano (ExecutorService) e o resultado volta para a tela principal (Handler), para não travar o jogo.

### Envio da partida (POST)

Disparado automaticamente ao final de cada partida.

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

O JSON recebido é lido com `JSONObject` e `JSONArray`, convertido em uma lista de partidas e exibido na RecyclerView.

---

## Funcionamento offline e tratamento de erros

| Situação | Comportamento do app |
|---|---|
| Sem internet durante a partida | O jogo funciona normalmente |
| Sem internet ao terminar a partida | O recorde local é salvo e o app avisa que não foi possível enviar a partida |
| Sem internet ao abrir o Histórico | Mensagem de falha de conexão no lugar da lista |
| Nenhuma partida cadastrada | Mensagem informando que ainda não há partidas |
| Servidor demorando para responder | Indicador de carregamento enquanto aguarda, com tempo limite de 8 segundos |

---

## Estrutura do projeto

```
app/src/main/
├── java/br/com/blocos/quebracabeca/
│   ├── MainActivity.java        → tela inicial
│   ├── JogoActivity.java        → partida (modos Clássico e Aventura)
│   ├── HistoricoActivity.java   → histórico de partidas
│   ├── UiInsets.java            → ajuste das margens da tela
│   ├── model/                   → classes de dados (partida, peça)
│   ├── adapter/                 → adapter da RecyclerView do histórico
│   └── rede/                    → comunicação com o WebService
└── res/
    ├── layout/                  → telas e item da lista
    ├── drawable/                → joias, peças e fundos
    ├── values/                  → textos (strings.xml) e cores (colors.xml)
    └── raw/                     → sons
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
| RecyclerView | Lista do histórico |
| AlertDialog | Fim de partida e confirmação de desistência |
| SharedPreferences | Recorde, apelido e progresso da Aventura |
| HttpURLConnection | Requisições GET e POST |
| ExecutorService + Handler | Rede em segundo plano sem travar a tela |
| JSONObject / JSONArray | Montagem e leitura dos dados do WebService |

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

Todas as chamadas ao WebService são registradas no **Logcat** do Android Studio.

1. Execute o app pelo Android Studio.
2. Abra a aba **Logcat**.
3. Filtre pela tag **`WebService`**.

Aparecem o endereço chamado, o JSON enviado no POST e o JSON recebido no GET, o que permite acompanhar a comunicação com o servidor durante a demonstração.