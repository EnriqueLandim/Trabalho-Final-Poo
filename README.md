# Guardiões da Relíquia

Aventura tática por turnos, de um jogador contra o computador, em **Java + Swing**.
O guardião precisa vencer **três encontros seguidos** (Lagarto, Urso e Leão) para recuperar a relíquia.
Cada inimigo tem um jeito próprio de lutar, e o jogo avisa o que ele vai fazer: quem presta atenção nos avisos
gasta menos poções e faz mais pontos.

Trabalho final de Programação Orientada a Objetos (FURB).

---

## 1. Requisitos

| Item | Versão |
|---|---|
| Java | **17 ou mais novo** (JDK para compilar; qualquer Java 17+ para jogar) |
| IDE | Eclipse (qualquer versão recente, com JUnit 5, que já vem nele) |
| Testes | JUnit 5 (`org.junit.jupiter`) |
| Sistema | Windows (também roda em Linux e macOS) |

Não usa internet, banco de dados, bibliotecas externas, threads, temporizadores nem `Thread.sleep`.

## 2. Estrutura da pasta

```
TrabalhoGuardioes/
├── README.md                     este manual
├── .project  .classpath  .settings/   projeto do Eclipse (Java 17, UTF-8, JUnit 5)
├── src/guardioes/
│   ├── dominio/        regras do jogo (não usam Swing nem arquivos)
│   ├── persistencia/   salvamento, ranking e pasta de dados
│   └── tela/           interface Swing
├── test/guardioes/     testes JUnit (dominio e persistencia)
├── dist/GuardioesDaReliquia.jar     jogo executável
├── docs/javadoc/index.html          documentação Javadoc gerada
├── docs/diagrama-de-classes.png     diagrama de classes (também .svg e .dot)
└── exemplo/            partida.sav (partida em andamento) e ranking.txt de exemplo
```

## 3. Abrir no Eclipse

1. Descompacte o ZIP em qualquer pasta (pode ter espaços e acentos).
2. **File > Import... > General > Existing Projects into Workspace > Next**.
3. Em *Select root directory*, clique em **Browse** e escolha a pasta `TrabalhoGuardioes`. Marque o projeto e clique em **Finish**.
4. O projeto já vem com Java 17, UTF-8 e JUnit 5. Se aparecer erro de JRE: *botão direito no projeto > Properties > Java Build Path > Libraries*, selecione a JRE e troque pela instalada.

### Jogar pelo Eclipse
Abra `src/guardioes/tela/Principal.java` e clique em **Run** (ou botão direito > *Run As > Java Application*).

### Rodar os testes
Botão direito na pasta `test` (ou no projeto) > **Run As > JUnit Test**. Resultado esperado: **31 testes verdes**.
Os testes não abrem janela e usam pastas temporárias (`@TempDir`), então nunca mexem nos seus salvamentos.

### Gerar o Javadoc de novo
**Project > Generate Javadoc...** → marque o projeto → *Destination*: pasta `docs/javadoc` do projeto → **Next** duas vezes →
em *Extra Javadoc options* escreva `-encoding UTF-8 -charset UTF-8 -docencoding UTF-8` → **Finish**.
O ponto de entrada é `docs/javadoc/index.html`.

### Gerar o .jar de novo
1. Rode o jogo uma vez pelo Eclipse (isso cria a *launch configuration*).
2. **File > Export... > Java > Runnable JAR file > Next**.
3. *Launch configuration*: `Principal - TrabalhoGuardioes`. *Export destination*: `...\TrabalhoGuardioes\dist\GuardioesDaReliquia.jar`.
4. *Library handling*: qualquer opção (o jogo não usa bibliotecas externas). **Finish**.

## 4. Jogar fora do Eclipse

No Windows, abra o *Prompt de Comando* na pasta `dist` e digite:

```
java -jar GuardioesDaReliquia.jar
```

(Em muitos computadores basta dar dois cliques no `.jar`.)

**Para testar o salvamento de exemplo:** *Jogo > Pasta de dados...* → escolha a pasta `exemplo` → *Jogo > Carregar partida*.
Ela traz a Arqueira "Ana Lúcia" no encontro 2, contra o Urso, com 7 turnos jogados. O ranking de exemplo aparece em *Jogo > Ranking*.

## 5. Como jogar

| Comando | O que faz | Quando está habilitado |
|---|---|---|
| Atacar | Ataque básico | Em combate |
| Defender | O próximo dano recebido cai pela metade | Em combate |
| Habilidade (nome e custo no botão) | Habilidade da classe; gasta recurso | Em combate (sem recurso: aviso de ação inválida) |
| Usar poção | +30 de vida | Em combate (gasta o turno) e entre encontros (não gasta turno) |
| Próximo encontro | Começa o próximo encontro | Só entre encontros |
| Nova partida / Jogar novamente | Pede nome e classe | Sempre |
| Menu *Jogo* | Nova partida, Salvar, Carregar, Ranking, Pasta de dados, Sair | Salvar: só com partida em andamento |

A tela mostra nome e classe, barras de vida e recurso, o inimigo e a vida dele, o encontro, os turnos, as poções, a pontuação,
o estado (Em combate, Encontro vencido, VITÓRIA, DERROTA) e o histórico de cada ação e de seus efeitos, separado por turno.
O cartão do herói mostra os selos **[defesa ativa]** e **[FRACO]**; o cartão do inimigo mostra uma **dica** sobre a próxima ação
("Dica: Ferido: vai soltar a cauda!", "Dica: Vai dar o bote!", "Dica: Ofegante: não vai atacar."). A dica é calculada a partir
do estado atual; o inimigo só decide de fato no próprio turno, dentro de `agir`, no mesmo fluxo da ação do jogador.

## 6. Regras e fórmulas

Todos os cálculos usam números inteiros.

### Turno
Uma rodada é **uma ação válida do jogador** e, se o inimigo continuar vivo, **a ação do inimigo**.
Uma **ação inválida** (sem poção, sem recurso, vida cheia, partida encerrada, combate sem inimigo) é recusada com mensagem,
**não altera nada e não gasta turno**. Cada clique resolve o turno inteiro; não existe laço esperando o jogador.

### Dano, defesa e vida
- **Dano básico:** `max(1, ataque − defesa do alvo)` (`Regras.calcularDano`).
- **Defender:** o próximo dano recebido vira `max(1, dano / 2)` e a defesa se desfaz.
- **Vida:** sempre entre 0 e o máximo; a cura nunca passa do máximo; com vida 0 o personagem não age (fim da partida).
- **Herói fraco:** vida ≤ 1/3 do máximo, calculado com inteiros: `vida × 3 <= vidaMaxima` (Guerreiro: 40 ou menos).

### Heróis

| | Guerreiro | Arqueiro | Mago |
|---|---:|---:|---:|
| Vida | 120 | 100 | 90 |
| Ataque | 16 | 18 | 20 |
| Defesa | 8 | 5 | 3 |
| Recurso máximo | 30 | 30 | 40 |
| Custo da habilidade | 10 | 10 | 15 |
| Habilidade | **Golpe Duplo:** dois ataques básicos | **Tiro Certeiro:** `ataque + 10`, ignora a defesa | **Drenar Vida:** `max(1, ataque + 10 − defesa)` e cura metade do dano |

### Inimigos (dificuldade crescente)

| Encontro | Inimigo | Vida | Ataque | Defesa | Como decide |
|---|---|---:|---:|---:|---|
| 1 | Lagarto | 50 | 12 | 2 | **Pela própria vida:** morde sempre; com 20 de vida ou menos **solta a cauda** e recupera 15 (uma vez só) |
| 2 | Urso | 70 | 15 | 4 | **Pelo sorteio e pela vida do herói:** 30% de "Patada Pesada" (`ataque + 10`); com o herói **fraco**, Patada Pesada sempre |
| 3 | Leão | 100 | 18 | 5 | **Por um ciclo de 4 ações:** Mordida, Mordida, **Bote** (`ataque + 15`) e **ofegante** (não ataca) |

Os três decidem de formas diferentes de propósito: um olha para si mesmo, outro olha para o herói e o último segue um
padrão. Na `Partida` isso é sempre a mesma linha: `inimigo.agir(personagem, sorteio)`.

### Entre encontros e itens
- O jogador começa com **2 poções**. Cada uso consome uma; sem estoque, a ação é recusada.
- Ao vencer o encontro 1 ou 2 há um **sorteio de recompensa**: 50% de chance de o inimigo deixar **uma poção**.
- Entre encontros dá para usar poções (sem gastar turno) antes de avançar.
- Ao avançar, a **vida e as poções são mantidas** e o herói recupera **metade do recurso máximo** (sem passar do máximo).

### Pontuação (nunca negativa)
```
pontos = 100 × encontros vencidos − 2 × turnos
se vitória: pontos += 500 + vida restante + 50 × poções que sobraram
pontuação = max(0, pontos)
```
Exemplo: vitória em 14 turnos, com 60 de vida e 1 poção sobrando → `300 − 28 + 500 + 60 + 50 = 882`.

### Ranking
Guarda **nome, classe, pontuação, turnos e resultado** de toda partida encerrada (vitória ou derrota).
Ordem: **maior pontuação**; empate → **menos turnos**; novo empate → **nome em ordem alfabética** (`EntradaRanking.compareTo`).

## 7. Arquivos (persistência no Windows)

| Arquivo | Onde | Formato |
|---|---|---|
| `guardioes-config.txt` | `C:\Users\<usuário>\` | Texto UTF-8 com uma linha: o caminho da pasta de dados escolhida |
| `partida.sav` | pasta de dados | **Binário por serialização** (versão 1) |
| `ranking.txt` | pasta de dados | **Texto UTF-8** (versão 1) |

- **Pasta de dados:** padrão `C:\Users\<usuário>\GuardioesDaReliquia`, trocável em *Jogo > Pasta de dados...*. É criada com
  `mkdirs()` quando não existe. Se o caminho for um arquivo, o jogo avisa. Caminhos com espaços e acentos funcionam
  (`File` + UTF-8).
- **Formato de `partida.sav`:** `writeUTF("GUARDIOES-DA-RELIQUIA")`, `writeInt(1)` (versão) e `writeObject(partida)`.
  O objeto `Partida` leva junto personagem, inimigo, inventário, encontro, turnos, estado e o `Random`
  (assim recarregar não muda os próximos sorteios). Todas as classes gravadas têm `serialVersionUID`.
- **Formato de `ranking.txt`:** 1ª linha `RANKING-GUARDIOES;1`; depois `nome;classe;pontuacao;turnos;resultado`.
  Por isso o nome não pode ter `;`.
- **Gravação segura (não perde um salvamento válido):** grava primeiro em `partida.sav.tmp` (ou `ranking.txt.tmp`, ou `guardioes-config.txt.tmp`).
  Só se a gravação terminar sem erro, `Files.move(..., REPLACE_EXISTING)` troca o arquivo antigo pelo novo.
  Se der erro no meio, o temporário é descartado e o arquivo antigo continua intacto.
- **Carregamento seguro:** `carregar()` devolve uma partida **nova**. A tela só troca a partida atual depois que a leitura deu
  certo, então um arquivo ruim nunca estraga a partida em uso.
- **Erros tratados, com mensagem clara e sem fechar o jogo:** arquivo inexistente, arquivo de outro programa,
  versão diferente, arquivo cortado ou corrompido (`EOFException`, `StreamCorruptedException`), classe de outra versão
  (`InvalidClassException`), dados inconsistentes (`Partida.estaConsistente()`: valores fora dos limites, partida encerrada,
  herói sem vida, inimigo que não é o do encontro, inimigo morto em combate ou vivo entre encontros), linha inválida no ranking e falhas de
  leitura ou gravação. Não há nenhum `catch` vazio.
- **Quando salva:** só entre turnos completos (cada clique resolve um turno inteiro antes de devolver o controle) e só
  com partida em andamento.

## 8. Modelagem orientada a objetos

![Diagrama de classes](docs/diagrama-de-classes.png)

- **Encapsulamento:** todos os atributos são `private`. Não há *setters* para vida, recurso ou estado: eles só mudam pelas
  ações (`receberDano`, `curar`, `usarHabilidade`...), que conferem as regras. Os construtores só criam objetos válidos.
- **Herança e abstração:** `Personagem` (abstrata) → `Guerreiro`, `Arqueiro`, `Mago`; `Inimigo` (abstrata) → `Lagarto`,
  `Urso`, `Leao`. Métodos abstratos: `aplicarHabilidade`, `getClasse`, `getNomeHabilidade` e `agir`.
- **Polimorfismo real:** `Partida` guarda `Personagem personagem` e `Inimigo inimigo`. `personagem.usarHabilidade(inimigo)`
  executa o Golpe Duplo, o Tiro Certeiro ou o Drenar Vida conforme o objeto; `inimigo.agir(...)` executa a decisão de
  cada inimigo; `inimigo.getAviso()` tem uma versão padrão (sem aviso) em `Inimigo` e é sobrescrito pelo Lagarto e pelo
  Leão, então a tela mostra o aviso sem saber qual inimigo é. **Nenhum `if` pergunta o tipo da classe.**
  O único `switch` cria o objeto certo no início (escolha do jogador ou número do encontro).
- **Modelo de método:** `Personagem.usarHabilidade` confere e desconta o recurso (igual para todos) e só então chama o
  `aplicarHabilidade` da subclasse (o que muda).
- **Composição:** `Partida` cria e contém `Inventario`, `Personagem` e `Inimigo`.
- **Pacotes:** `dominio` (regras, testável sem tela), `persistencia` (arquivos) e `tela` (Swing). A tela não tem regra de
  jogo e o domínio não imprime nem abre janela: as ações devolvem o texto para o histórico.
- **Exceções próprias (checked, `extends Exception`):** `AcaoInvalidaException` (ação que a regra recusa; sempre lançada
  **antes** de mudar o estado), `NomeInvalidoException` (mensagem fixa) e `PersistenciaException` (traduz erros de arquivo).

## 9. Testes automatizados (JUnit 5)

31 testes, em `test/guardioes`. Matriz do enunciado:

| Caso | Tipo | Teste |
|---|---|---|
| 1 | + | `PartidaTest.construcaoValidaInicializaAtributosEInventario` |
| 2 | + | `PartidaTest.ataqueCalculaDanoEAtualizaVida` |
| 3 | + | `PersonagemTest.defesaReduzProximoDanoEDepoisExpira` |
| 4 | + | `PersonagemTest.habilidadePelaReferenciaAbstrataUsaComportamentoDaSubclasse` |
| 5 | + | `ArquivoPartidaTest.salvarECarregarPreservaEstadoCompleto` |
| 6 | − | `PersonagemTest.construtorRejeitaNomeInvalido` |
| 7 | − | `PartidaTest.habilidadeSemRecursoEhRecusada` |
| 8 | − | `PartidaTest.pocaoSemEstoqueEhRecusada` |
| 9 | − | `ArquivoPartidaTest.arquivoCorrompidoEhRecusadoEPreservaPartidaAtual` |
| 10 | − | `PartidaTest.acaoAposFimDaPartidaEhBloqueada` |

Testes extras de limites e regras: cura máxima, vida zero, dano mínimo, limite exato de herói fraco (41 não, 40 sim),
Drenar Vida, transição de encontro (metade do recurso), recompensa que vem e que não vem, vitória com bônus de poções,
pontuação nunca negativa, cauda do Lagarto (só uma vez), Urso pelo sorteio e contra herói fraco, ciclo do Leão,
ordenação e desempate do ranking, ranking inválido, versão incompatível, partida encerrada não salva, salvamento com dados
incoerentes recusado, ranking e
configuração com acentos e espaços.

**Aleatoriedade controlada:** a `Partida` recebe o `Random` no construtor. Os testes passam `new Random(42)` (semente fixa →
mesmos números sempre) ou um `SorteioFixo` (classe dos testes que estende `Random` e devolve sempre o mesmo número:
0 = todo sorteio favorável, 99 = todo sorteio desfavorável).

## 10. Onde cada item do enunciado está

| Enunciado | Onde está no código |
|---|---|
| 2. Três encontros, três classes, vitória/derrota, pontuação | `Partida.concluirTurno`, `Partida.calcularPontuacao`, `Guerreiro/Arqueiro/Mago` |
| 3. Turno = ação do jogador + ação do inimigo; inválida não gasta turno | `Partida.atacar/defender/usarHabilidade/usarPocao` → `concluirTurno` |
| 4. Fórmulas, limites de vida, poções, estados, ranking | `Regras`, `Personagem.receberDano/curar`, `Inventario`, `Partida.sortearRecompensa`, `EstadoPartida`, `EntradaRanking` |
| 4. Dois ou mais inimigos com decisões diferentes | `Lagarto.agir`, `Urso.agir`, `Leao.agir` |
| 5. Abstrata, herança, polimorfismo, composição, pacotes | `Personagem`, `Inimigo`, `Partida`; diagrama em `docs/` |
| 6. Exceções próprias, validar antes de alterar, carregamento íntegro | `AcaoInvalidaException`, `NomeInvalidoException`, `PersistenciaException`, `JanelaPrincipal.carregar` |
| 7. Swing, botões por estado, histórico, sem threads | `JanelaPrincipal.atualizarTela`, `executar`, `registrar` |
| 8. Pasta configurável, formato com versão, gravação segura | `Configuracao`, `ArquivoPartida`, `ArquivoRanking` |
| 9. Javadoc e .jar | `docs/javadoc/index.html`, `dist/GuardioesDaReliquia.jar` |
| 10. JUnit | `test/guardioes` (seção 9 acima) |

## 11. Decisões de design (e por quê)

Cada regra abaixo foi escolhida para o jogo ter alguma decisão de verdade, sem crescer em classes.

1. **Inimigos que avisam o que vão fazer.** O combate por turnos fica sem graça se o inimigo só bate. O Lagarto avisa a
   cauda, o Leão avisa o bote e a pausa. O jogador que lê o aviso se defende na hora certa e economiza poção.
   No código é um único método polimórfico, `getAviso()`. Ele não guarda nenhuma decisão: só calcula a dica a partir do
   estado atual. A decisão acontece em `agir`, no mesmo turno, como o enunciado exige.
2. **Três formas diferentes de decidir.** O Lagarto decide pela própria vida, o Urso pelo sorteio e pela vida do herói,
   o Leão por um ciclo fixo. Assim o enunciado ("decisões diferentes") é cumprido com comportamentos que se percebem
   jogando, não só com números diferentes.
3. **Herói fraco a 1/3 da vida.** Deixar a vida cair demais contra o Urso é castigado com a Patada Pesada garantida.
   A conta é `vida * 3 <= vidaMaxima` para não usar divisão (com `int`, `vidaMaxima / 3` arredondaria para baixo).
4. **Recurso volta só pela metade entre encontros.** Se voltasse inteiro, não haveria motivo para economizar a
   habilidade. Com metade, usar a habilidade num inimigo quase morto custa caro no próximo encontro.
5. **Poção sorteada como recompensa, e o sorteio é salvo.** O `Random` faz parte da `Partida` serializada. Quem salva
   antes de vencer e recarrega para tentar de novo recebe o MESMO resultado: não dá para "recarregar até dar sorte".
   Isso só funciona porque o jogo salva o objeto inteiro, inclusive o `Random`.
6. **Bônus por poção que sobrou.** Sem ele, a estratégia ótima seria gastar todas as poções. Com ele, vencer sem
   precisar delas vale mais.
7. **Ação inválida × ação ruim.** Ação inválida (sem poção, sem recurso, vida cheia) é recusada e não gasta turno.
   Já defender quando o inimigo vai ficar ofegante é só uma jogada ruim: é válida e gasta o turno.

### O que ficou de fora de propósito

- **Arena com distância e movimento:** daria mais estratégia, mas multiplicaria as regras, as classes e os testes.
- **Vários tipos de poção e de item:** uma poção só já cobre o requisito do inventário.
- **Mais de um salvamento (slots):** o enunciado pede salvar e carregar; um arquivo, com gravação segura, basta.

## 12. Como o código foi construído

O código foi gerado com apoio de IA e revisado para seguir os padrões trabalhados na disciplina, para que cada
parte possa ser explicada:

- exceções próprias `extends Exception` (checked), como `NumeroMenorIgualZeroException` das aulas;
- arquivo texto com `PrintWriter` e `Scanner` em UTF-8 (slide 12) e serialização com `ObjectOutputStream`,
  `ObjectInputStream`, `Serializable` e `serialVersionUID` (slide 13), lendo na mesma ordem da gravação;
- `File`, `exists()`, `isDirectory()` e `mkdirs()` para a pasta de dados (slide 09);
- "se o arquivo não existe, começa vazio" no ranking e gravação em temporário antes de substituir (exercício 10);
- o modelo nunca imprime; a tela chama o modelo e mostra as mensagens.

O que vai além do visto em aula foi mantido mínimo e está comentado no código: `Files.move` (troca do temporário pelo
arquivo definitivo), `Comparable` (ordenação do ranking), *lambdas* nos botões e `SwingUtilities.invokeLater` no `main`.
