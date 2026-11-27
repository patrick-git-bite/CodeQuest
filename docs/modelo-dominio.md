# Modelo de dominio

Modelo orientado a objetos para aplicacao desktop local em **Java 21 + Java Swing / Java 2D + Java Sound**, mantendo o estado da sessao em memoria e separando rigorosamente as regras de negocio (`codequest.dominio`) da camada multimidia (`codequest.interfacegrafica`).

## Classes e tipos implementados

### Pacote `codequest.dominio`
- **Personagem:** encapsula `nome`, `energia`, `experienciaBackend` e `experienciaFrontend`; calcula dinamicamente `getExperienciaGeral()`, `getNivel()` e `getArquetipo()`. Controla ganho de XP (`ganharExperiencia` com protecao `Math.addExact`), gasto de energia (`consumirEnergia`) e recuperacao (`descansar`).
- **Trilha (`enum`):** representa os eixos de estudo (`BACKEND` e `FRONTEND`).
- **Arquetipo (`enum`):** representa a especializacao calculada pelo perfil de estudos (`APRENDIZ`, `MAGO_BACKEND`, `LADINO_FRONTEND` e `ARQUIMAGO_FULLSTACK`), com nome formatado para exibicao.
- **Masmorra:** compoe uma colecao encapsulada de `Desafio` (`List.copyOf` no acesso), define `nome`, `dificuldade`, `nivelMinimo` e `energiaMinima`, controla permissao e validacao de entrada (`permissaoEntrada` e `validarEntrada`), calcula progresso (`getQtdDesafiosConcluidos` e `isConcluida`) e produz instancias zeradas via `criarCopiaReiniciada()`.
- **Desafio (`abstract class`):** define os atributos imutaveis `tituloDesafio`, `trilha`, `recompensaXp`, `custoEnergia` e o controle de recompensa unica `concluido`. Centraliza o fluxo de execucao no Template Method `public final boolean tentar(Personagem, String)` e declara os metodos polimorficos `respostaValida`, `avaliarResposta` e `criarCopiaReiniciada()`.
- **Quiz (`extends Desafio`):** especializa `Desafio` com `enunciado`, lista imutavel `alternativas` (`List.copyOf`) e indice da alternativa correta (`indiceRC`).
- **Leitura (`extends Desafio`):** especializa `Desafio` com `conteudo` textual, concluido mediante confirmacao explicita (`"CONFIRMAR"`).
- **Excecoes customizadas de dominio:**
  - `EnergiaEsgotadaException`: lancada quando o custo da tentativa excede a energia atual do personagem, preservando o saldo anterior.
  - `RespostaInvalidaException`: lancada antes do consumo de energia quando a entrada informada viola o formato esperado pelo desafio.
  - `PreRequisitoNaoAtendidoException`: lancada ao tentar acessar uma `Masmorra` sem atingir o nivel minimo ou a energia minima exigida.

### Pacote `codequest.interfacegrafica` e `codequest.Main`
- **JanelaJogo (`extends JFrame`):** orquestra a interface Swing compondo `Personagem`, `List<Masmorra>`, os paineis cinematograficos 2D, o seletor sucessivo das 6 Ordens (`1/6` ate `6/6`) e o motor `SomJogo`, delegando toda regra de negocio ao dominio.
- **PainelCenaHeroi (`extends JPanel`):** renderiza em `16:9` responsivo tanto o *Grande Salao da Academia* (niveis iniciais/intermediarios) quanto a cena animada de *Ascensao Suprema* no Nivel Maximo.
- **PainelArenaMasmorra (`extends JPanel`):** renderiza a batalha lateral 2D dentro de cada masmorra com barra de HP do chefe, *screen shake* e os 4 estados de combate (`EXPLORANDO`, `HEROI_ATACANDO`, `MONSTRO_ATACANDO` e `BOSS_DERROTADO`).
- **PainelCutsceneGolpeFinal (`extends JPanel`):** overlay cinematografico estilo anime em tela cheia exibindo o golpe classico da Ordem ao derrotar cada chefe (`18 cenas`).
- **PainelCutsceneFogueira (`extends JPanel`):** acampamento noturno interativo na floresta onde o jogador atica a fogueira para restaurar `100/100` de energia.
- **PainelCutscenePanteao (`extends JPanel`):** cutscene secreta desbloqueada ao consagrar `6/6` Ordens, exibindo os 6 herois reunidos e o pergaminho rolante de creditos finais.
- **SomJogo:** gerencia trilhas sonoras continuas em loop com *audio ducking* em tempo real durante locucoes narradas, impactos fisicos de combate por classe e efeitos de interface/energia.
- **Main:** ponto de entrada da aplicacao desktop na Event Dispatch Thread (`SwingUtilities.invokeLater`).

## Diagrama de classes UML

```mermaid
classDiagram
    class Main {
        +main(String[] args)$ void
    }

    class JanelaJogo {
        -Personagem personagem
        -List~Masmorra~ masmorras
        -Set~Integer~ ordensDominadas
        -SomJogo somJogo
        +JanelaJogo()
        +JanelaJogo(Personagem personagem)
        +JanelaJogo(Personagem personagem, List~Desafio~ desafios)
        +comMasmorras(Personagem personagem, List~Masmorra~ masmorras)$ JanelaJogo
    }

    class PainelCenaHeroi {
        -boolean modoSupremo
        +definirEstado(String classe, String retrato, boolean supremo) void
    }

    class PainelArenaMasmorra {
        -EstadoCombate estado
        +atualizarCena(...) void
        +registrarGolpeHeroi(int xp, boolean derrotouBoss) void
        +registrarGolpeMonstro(int energiaPerdida) void
    }

    class PainelCutsceneGolpeFinal {
        +exibir(...) void
    }

    class PainelCutsceneFogueira {
        +exibir(...) void
    }

    class PainelCutscenePanteao {
        +exibir(String nomeHeroi, Runnable aoFechar) void
    }

    class SomJogo {
        -boolean ativo
        -boolean emDestaqueVoz
        +alternar() boolean
        +iniciarTrilhaSalao(boolean modoSupremo) void
        +iniciarAmbienteMasmorra(int indiceMasmorra) void
        +iniciarAmbienteFogueira() void
        +tocarInicio(String prefixoClasse) void
        +tocarOrdem(String prefixoClasse) void
        +tocarVeterano(String prefixoClasse) void
        +tocarAcerto(String prefixoClasse) void
        +tocarFinalizador(String prefixoClasse) void
        +tocarErro() void
        +tocarSemEnergia() void
        +tocarAticarBrasa() void
        +encerrarTudo() void
    }

    class Personagem {
        -String nome
        -int experienciaBackend
        -int experienciaFrontend
        -int energia
        +ganharExperiencia(Trilha trilha, int quantidade) void
        +consumirEnergia(int quantidade) void
        +descansar() void
        +getNivel() int
        +getArquetipo() Arquetipo
        +getExperienciaGeral() int
        +getExperienciaBackend() int
        +getExperienciaFrontend() int
        +getEnergia() int
    }

    class Trilha {
        <<enumeration>>
        BACKEND
        FRONTEND
    }

    class Arquetipo {
        <<enumeration>>
        APRENDIZ
        MAGO_BACKEND
        LADINO_FRONTEND
        ARQUIMAGO_FULLSTACK
        -String nome
        +getNome() String
    }

    class Masmorra {
        -String nome
        -String dificuldade
        -int nivelMinimo
        -int energiaMinima
        -List~Desafio~ desafios
        +adicionarDesafio(Desafio desafio) void
        +permissaoEntrada(Personagem personagem) boolean
        +validarEntrada(Personagem personagem) void
        +getQtdDesafiosConcluidos() int
        +isConcluida() boolean
        +criarCopiaReiniciada() Masmorra
        +getDesafios() List~Desafio~
    }

    class Desafio {
        <<abstract>>
        -String tituloDesafio
        -Trilha trilha
        -int recompensaXp
        -int custoEnergia
        -boolean concluido
        +tentar(Personagem personagem, String resposta) boolean
        +criarCopiaReiniciada()* Desafio
        #respostaValida(String resposta)* boolean
        #avaliarResposta(String resposta)* boolean
    }

    class Quiz {
        -String enunciado
        -List~String~ alternativas
        -int indiceRC
        #respostaValida(String resposta) boolean
        #avaliarResposta(String resposta) boolean
        +criarCopiaReiniciada() Quiz
        +getEnunciado() String
        +getAlternativas() List~String~
    }

    class Leitura {
        -String conteudo
        #respostaValida(String resposta) boolean
        #avaliarResposta(String resposta) boolean
        +criarCopiaReiniciada() Leitura
        +getConteudo() String
    }

    class EnergiaEsgotadaException {
        <<exception>>
    }

    class RespostaInvalidaException {
        <<exception>>
    }

    class PreRequisitoNaoAtendidoException {
        <<exception>>
    }

    Main --> JanelaJogo : inicia
    JanelaJogo *-- SomJogo : controla audio
    JanelaJogo *-- PainelCenaHeroi : exibe salao
    JanelaJogo *-- PainelArenaMasmorra : exibe combate
    JanelaJogo *-- PainelCutsceneGolpeFinal : golpe final
    JanelaJogo *-- PainelCutsceneFogueira : descanso
    JanelaJogo *-- PainelCutscenePanteao : final 6/6
    JanelaJogo --> Personagem : exibe e aciona
    JanelaJogo "1" *-- "1..*" Masmorra : gerencia
    Masmorra "1" *-- "0..*" Desafio : compoe
    Masmorra ..> PreRequisitoNaoAtendidoException : lanca
    Desafio --> Personagem : consome energia e concede XP
    Desafio --> Trilha : pertence a
    Personagem --> Arquetipo : calcula
    Personagem --> Trilha : acumula XP por
    Personagem ..> EnergiaEsgotadaException : lanca
    Desafio ..> RespostaInvalidaException : lanca
    Desafio <|-- Quiz
    Desafio <|-- Leitura
```

## Separacao de responsabilidades e pilares de POO

1. **Encapsulamento:** `Personagem`, `Masmorra` e `Desafio` protegem seus atributos internos sem *setters* abertos. Nivel e arquetipo sao derivados do XP acumulado, impedindo estados inconsistentes.
2. **Abstracao, Heranca e Polimorfismo:** `Desafio` estabelece o contrato unico `tentar(...)` e a clonagem polimorfica `criarCopiaReiniciada()`, enquanto `Quiz` e `Leitura` especializam a validacao, a correcao e a reinicializacao para o sistema de multiclasse sem usar `if/else` de tipo no dominio.
3. **Composicao e Colecoes Imutaveis:** `Masmorra` compoe uma lista encapsulada de `Desafio` (exposta com `List.copyOf(...)`) e `Quiz` protege suas alternativas da mesma forma.
4. **Tratamento de Excecoes:** falhas de regra de negocio (`PreRequisitoNaoAtendidoException`, `EnergiaEsgotadaException` e `RespostaInvalidaException`) interrompem a operacao preservando o estado anterior do objeto e sao traduzidas em feedback visual e sonoro na camada Swing.
