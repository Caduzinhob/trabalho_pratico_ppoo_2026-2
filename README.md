# World of Zuul: Casa Mal-Assombrada

Trabalho Prático de **Práticas de Programação Orientada a Objetos**

É um jogo de aventura em Java baseado no *World of Zuul* do livro de Barnes & Kölling (*Programação orientada a objetos com Java*, cap. "Design de Classes"). Você é um caçador de tesouros em uma casa abandonada e mal-assombrada. Os comandos são textuais, como no Zuul original, mas são digitados em uma **interface gráfica**. A interface mostra o mapa da casa, o personagem andando pelos cômodos, as tentativas restantes, a durabilidade da chave mestra e as dicas encontradas.

---

## Sumário

- [Como o jogo funciona](#como-o-jogo-funciona)
- [Como compilar e executar](#como-compilar-e-executar)
- [Tutorial: sua primeira partida](#tutorial-sua-primeira-partida)
- [Comandos](#comandos)
- [A interface gráfica](#a-interface-gráfica)
- [Arquivos texto do jogo](#arquivos-texto-do-jogo)
- [Organização do código](#organização-do-código)
- [Requisitos do trabalho e onde são atendidos](#requisitos-do-trabalho-e-onde-são-atendidos)
- [Problemas comuns](#problemas-comuns)

---

## Como o jogo funciona

### Objetivo

Um **tesouro** está enterrado embaixo de um dos cômodos da casa. Você carrega na mochila **uma única carga explosiva**. Quando achar que está no cômodo certo, use a carga para abrir um buraco no chão:

- **Cômodo certo:** você recupera o tesouro e **vence**.
- **Cômodo errado:** a carga é desperdiçada e você **perde**.

### Regras

| Regra | Como funciona |
|---|---|
| **Início** | O jogador sempre começa na **Sala de TV**. |
| **Tentativas** | No início é sorteado um número entre **10 e 30**. Cada tentativa de abrir uma porta gasta 1, mesmo que a porta não abra. Se chegar a 0 antes de você recuperar o tesouro, você **perde**. |
| **Portas emperradas** | Cada porta pode estar *funcionando* ou *emperrada*. O estado de **todas** as portas é sorteado de novo no início e **depois de cada tentativa**. |
| **Chave mestra** | Tem durabilidade sorteada entre **1 e 10**. Depois de coletada, é usada automaticamente quando uma porta está emperrada: a porta abre, **não gasta tentativa** e a durabilidade diminui em 1. |
| **Dicas** | Há **duas dicas** escondidas na casa, no formato *"O tesouro não está no(a) X"*, sempre com um cômodo X onde o tesouro realmente não está. |
| **Descoberta** | Dicas e chave aparecem só na **primeira vez** em que você entra no cômodo onde elas estão. |
| **Sorteio** | As posições do tesouro, das dicas e da chave são sorteadas a cada partida e gravadas em `gabarito.txt`. |

### Mapa da casa

```
 ┌──────────┬───┬──────────┐
 │ Quarto 1 │ C │ Quarto 2 │
 ├──────────┤ o ├──────────┤
 │   WC 1   │ r │   WC 2   │
 ├──────────┤ r ├──────────┤
 │  Sala de │ e │  Cozinha │
 │  Jantar  │ d │          │
 ├──────────┴───┴──────────┤
 │ Sala de TV │ Área de    │
 │            │ Serviço    │
 └────────────┴────────────┘
```

Ligações entre os cômodos (portas):

```
Sala de TV ── Sala de Jantar ──┬── Corredor ──┬── Quarto 1
                               │              ├── Quarto 2
                               │              ├── WC 1
                               │              └── WC 2
                               └── Cozinha ── Area de Servico
```

---

## Como compilar e executar

### Pré-requisitos

- **JDK 8 ou superior** (`javac` e `java`).
- Execute sempre a partir da **pasta raiz do projeto**, porque o jogo lê `recursos/casa.txt` e as imagens de `recursos/imagens/` por caminho relativo.

### Pelo terminal (PowerShell, CMD, Bash)

Na pasta raiz do projeto:

```bash
javac -encoding UTF-8 -d bin principal/*.java modelo/*.java modelo/itens/*.java comandos/*.java gui/*.java gui/elementos/*.java gui/busca/*.java arquivos/*.java
java -cp bin principal.Principal
```

### Pelo VS Code / Eclipse / IntelliJ

Abra a pasta do projeto e execute a classe **`principal.Principal`** (botão *Run* sobre o método `main`). Confira se o diretório de trabalho da execução é a raiz do projeto.

### Pelo BlueJ

Abra a pasta do projeto: cada subpasta aparece como um pacote. Entre no pacote `principal` e execute `void main(String[] args)` da classe `Principal`.

---

## Tutorial: sua primeira partida

> Os cômodos com dicas, chave e tesouro são sorteados a cada partida, então o que acontece com você será diferente do exemplo. As mensagens e o funcionamento, porém, são os mesmos.

### 1. Abra o jogo

Ao executar, a janela mostra:

```
Bem vindo ao jogo World of Zuul! Esse e um jogo de aventura incrivelmente legal!
Digite 'ajuda' se voce precisar de ajuda.

Voce esta no(a) Sala de TV da casa mal assombrada.
Saidas: Sala de Jantar
```

No painel esquerdo aparece o **Nº de Tentativas Restantes** (por exemplo, `17`). A **Durabilidade da Chave Mestra** começa em `0`, porque você ainda não tem a chave.

### 2. Veja os comandos

Digite no campo de texto da parte de baixo e pressione **Enter**:

```
> ajuda
Voce e um cacador de tesouros em uma casa mal assombrada.
Use 'ir <nome do ambiente>' para atravessar portas e 'explodir' quando achar o local do tesouro.
Use 'reiniciar' a qualquer momento para comecar uma nova partida.
Comandos validos: ir  explodir  observar  ajuda  reiniciar  sair
```

### 3. Ande pela casa

Use `ir` seguido do **nome completo do cômodo**. Maiúsculas e minúsculas tanto faz, mas escreva **sem acento**, como aparece em "Saidas":

```
> ir sala de jantar
Voce esta no(a) Sala de Jantar da casa mal assombrada.
Saidas: Sala de TV | Corredor | Cozinha
```

No mapa, o personagem **caminha célula por célula** até o centro do cômodo, pela rota calculada com o algoritmo A*. O contador de tentativas diminui em 1.

### 4. Porta emperrada

Às vezes a casa "não deixa" você passar:

```
> ir corredor
A porta esta emperrada e nao abriu! Voce gastou uma tentativa.
```

Você continua no mesmo cômodo e perde a tentativa. As portas são sorteadas de novo, então basta tentar outra vez:

```
> ir corredor
Voce esta no(a) Corredor da casa mal assombrada.
Saidas: Quarto 1 | Quarto 2 | WC 1 | WC 2
```

### 5. Encontre dicas e a chave mestra

Ao entrar pela primeira vez em um cômodo com algo escondido:

```
> ir wc 1
Voce encontrou uma dica: "O tesouro nao esta no(a) Cozinha"
Voce esta no(a) WC 1 da casa mal assombrada.
Saidas: Corredor
```

A dica também aparece no painel **Dicas Encontradas**, à direita.

```
> ir quarto 2
Voce encontrou a Chave Mestra! Durabilidade: 6.
```

A partir daí, quando uma porta estiver emperrada, a chave é usada automaticamente:

```
> ir corredor
A porta estava emperrada, mas voce usou a Chave Mestra! (Tentativas nao foram gastas).
```

O painel esquerdo passa a mostrar a durabilidade restante da chave.

### 6. Use a carga explosiva

Com as dicas, elimine cômodos. Quando estiver no cômodo onde acredita estar o tesouro:

```
> explodir

VITORIA! Voce detonou a carga explosiva no local exato e recuperou o tesouro!
```

Se errar:

```
DERROTA! Voce usou sua unica carga explosiva no ambiente errado e o tesouro nao estava aqui.
```

Se as tentativas acabarem antes:

```
DERROTA! Suas tentativas de abertura de porta acabaram antes de recuperar o tesouro.
```

### 7. Jogue de novo

Não é preciso fechar a janela. Digite `reiniciar` ou clique no botão **Reiniciar**. Se a partida ainda estiver em andamento, o jogo pede confirmação antes, porque o progresso será perdido. Uma nova partida é sorteada e um novo `gabarito.txt` é gravado.

> **Dica para testar/apresentar:** abra o `gabarito.txt` (criado na pasta raiz ao iniciar cada partida) para ver onde estão o tesouro, as dicas e a chave.

---

## Comandos

| Comando | Exemplo | O que faz |
|---|---|---|
| `ir <cômodo>` | `ir sala de jantar` | Tenta abrir a porta para o cômodo vizinho. Gasta 1 tentativa, exceto quando a chave mestra abre uma porta emperrada. |
| `observar` | `observar` | Mostra de novo onde você está e as saídas. |
| `explodir` | `explodir` | Usa a única carga explosiva no cômodo atual. Termina a partida com vitória ou derrota. |
| `ajuda` | `ajuda` | Mostra as instruções e a lista de comandos. |
| `reiniciar` | `reiniciar` | Começa uma nova partida (pede confirmação se houver uma em andamento). |
| `sair` | `sair` | Encerra a partida atual. Depois disso, só `reiniciar` é aceito. |

---

## A interface gráfica

```
┌───────────────────┬─────────────────────────────┬──────────────────────┐
│ Nº de Tentativas  │                             │  Dicas Encontradas:  │
│ Restantes:        │      MAPA DA CASA           │                      │
│       13          │  (paredes, letreiros e o    │  O tesouro nao esta  │
│                   │   personagem se movendo)    │  no(a) WC 1          │
│ Durabilidade da   │                             │                      │
│ Chave Mestra:     │                             │  O tesouro nao esta  │
│        7          │                             │  no(a) Cozinha       │
├───────────────────┴─────────────────────────────┴──────────────────────┤
│ Mensagens do jogo (histórico com rolagem)                              │
│ >  [ campo de comando .................................. ] [Reiniciar] │
└────────────────────────────────────────────────────────────────────────┘
```

---

## Arquivos texto do jogo

### `recursos/casa.txt` (entrada)

Um único arquivo define o **mapa** (paredes e letreiros) e os **ambientes** (cômodos e portas). Cada linha tem campos separados por `;`, e linhas iniciadas por `#` são comentários:

```
DIMENSOES;18;21                  # linhas;colunas do grid do mapa
AMBIENTE;Sala de TV;15;4         # nome;linha;coluna do centro do comodo
PORTA;Sala de TV;Sala de Jantar  # liga dois ambientes ja declarados
PAREDE;0;0                       # bloco de parede na linha 0, coluna 0
LETRA;15;2;S                     # letra de letreiro na posicao indicada
```

O arquivo é validado ao carregar. Qualquer problema gera uma `ArquivoInvalidoException` com o **número da linha** e o motivo, mostrado em uma janela de erro. Exemplos:

```
Linha 4: valor numerico invalido -> "PAREDE;3;abc"
Linha 4: PORTA referencia o ambiente 'Banheiro', que nao foi declarado antes -> "PORTA;Sala de TV;Banheiro"
Linha 4: posicao (40,2) fora do mapa 18x21 -> "PAREDE;40;2"
```

### `gabarito.txt` (saída)

Gravado na pasta raiz a cada nova partida:

```
=== GABARITO DO JOGO - WORLD OF ZUUL ===
Tesouro enterrado em: WC 2
Dica 1 em [Quarto 2]: O tesouro nao esta no(a) Quarto 1
Dica 2 em [WC 2]: O tesouro nao esta no(a) Quarto 2
Chave Mestra em: Area de Servico (Durabilidade: 4)
```

---

## Organização do código

```
trabalho_pratico_ppoo_2026-2/
├── principal/        Principal                       → ponto de entrada (main)
├── modelo/           Jogo, Ambiente, Porta, Posicao  → regras do jogo
│   └── itens/        Item (abstrata), Dica, ChaveMestra, Tesouro
├── comandos/         Analisador, Comando, PalavrasComando → interpretação do texto digitado
├── arquivos/         GerenciadorArquivos, ArquivoInvalidoException → leitura/gravação dos .txt
├── gui/              JanelaSimulacao, Mapa           → janela e painel do mapa
│   ├── elementos/    ElementoMapa (abstrata), Parede, Letra, Jogador → o que é desenhado no mapa
│   └── busca/        HeuristicaAEstrela, No          → busca de caminho A*
├── recursos/         casa.txt, imagens/              → dados lidos pelo jogo
├── docs/             diagrama_uml.html               → fonte do diagrama de classes
└── Diagrama_UML.pdf                                  → diagrama de classes UML
```

### Fluxo de um comando

1. O jogador digita `ir cozinha` e pressiona Enter em `JanelaSimulacao`.
2. A janela repassa o texto para `Jogo.processarEntradaUsuario`.
3. `Analisador` transforma o texto em um `Comando` (ação `ir`, complemento `cozinha`), consultando o vocabulário de `PalavrasComando`.
4. `Jogo` pede ao `Ambiente` atual a `Porta` para "cozinha" e decide se ela abre: porta funcionando, porta emperrada com chave, ou porta emperrada sem chave. Depois sorteia de novo o estado de todas as portas.
5. Se a porta abrir, o `Mapa` calcula a rota com `HeuristicaAEstrela` e anima o `Jogador` célula por célula com um `javax.swing.Timer`.
6. O novo `Ambiente` chama `aoEntrarNoAmbiente(jogo)` em cada um dos seus `Item`s (**polimorfismo**): a `Dica` se registra, a `ChaveMestra` é coletada e o `Tesouro` continua enterrado.
7. `Jogo` atualiza os painéis da janela (tentativas, chave e dicas).

O diagrama de classes completo, com atributos, métodos e relacionamentos, está em **[Diagrama_UML.pdf](Diagrama_UML.pdf)**.

---

## Requisitos do trabalho e onde são atendidos

| Requisito | Onde |
|---|---|
| Composição / agregação | `Jogo` ◆ `Analisador`/`Mapa`; `Analisador` ◆ `PalavrasComando`; `Mapa` ◆ `Jogador`/`HeuristicaAEstrela`; `Ambiente` ◇ `Item`; `Mapa` ◇ `ElementoMapa` |
| Herança | `Item` → `Dica`, `ChaveMestra`, `Tesouro`; `ElementoMapa` → `Parede`, `Letra`, `Jogador`; `Mapa` → `JPanel`; `ArquivoInvalidoException` → `Exception` |
| Polimorfismo | `Item.aoEntrarNoAmbiente(Jogo)` chamado sobre uma `List<Item>`; `ElementoMapa.desenhar(...)` chamado sobre uma `List<ElementoMapa>` |
| Arquivo texto do gabarito | `gabarito.txt`, gravado por `GerenciadorArquivos.salvarGabarito` |
| Arquivo texto do mapa e dos ambientes | `recursos/casa.txt`, lido por `GerenciadorArquivos.carregarMapaEAmbientes` |
| Tratamento de exceção | `ArquivoInvalidoException` (exceção própria, verificada), `IOException`, `try/catch/finally` em `GerenciadorArquivos`, `Jogo` e `Principal` |
| Interface gráfica | `JanelaSimulacao` (Swing) + `Mapa` (desenho e animação) |
| Movimentação com A* | `HeuristicaAEstrela` + animação em `Mapa` |
| Javadoc | Todas as classes, construtores e métodos |
| Sem inferência de tipo nem lambda | Sem `var`; eventos tratados com classes anônimas (`new ActionListener() { ... }`) |
| Diagrama UML | `Diagrama_UML.pdf` |

---

## Problemas comuns

| Sintoma | Causa e solução |
|---|---|
| Janela de erro *"Erro ao ler ou gravar os arquivos do jogo: recursos\casa.txt (O sistema não pode encontrar...)"* | O jogo foi executado fora da pasta raiz. Rode os comandos a partir da raiz do projeto ou ajuste o diretório de trabalho na IDE. |
| `UnsupportedClassVersionError` ao executar | O `javac` e o `java` são de versões diferentes (ex.: compilou com JDK 21 e executou com Java 8). Use `java` da mesma instalação do `javac` ou compile com `javac --release 8 ...`. |
| Letra `Ç` aparece estranha no mapa | O `casa.txt` deve estar salvo em **UTF-8** (o jogo lê o arquivo em UTF-8). |
| Personagem e paredes aparecem como círculo e quadrados coloridos | As imagens de `recursos/imagens/` não foram encontradas. O jogo continua funcionando com desenhos simples. |
| *"Nao ha passagem direta para '...' a partir daqui!"* | O cômodo não é vizinho do atual ou o nome foi digitado errado. Veja as "Saidas" e digite o nome **sem acento** (ex.: `Area de Servico`). |
