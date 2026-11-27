# Modelo de dominio

Modelo orientado a objetos para aplicacao desktop local em Java 21 + Swing + Java Sound, mantendo o estado da sessao em memoria.

## Classes e tipos implementados

- **Personagem:** encapsula `nome`, `energia`, `experienciaBackend` e `experienciaFrontend`; calcula dinamicamente `getExperienciaGeral()`, `getNivel()` e `getArquetipo()`. Controla ganho de XP (`ganharExperiencia`), gasto de energia (`consumirEnergia`) e recuperacao (`descansar`).
- **Trilha (`enum`):** representa os eixos de estudo (`BACKEND` e `FRONTEND`).
- **Arquetipo (`enum`):** representa a especializacao calculada pelo perfil de estudos (`APRENDIZ`, `MAGO_BACKEND`, `LADINO_FRONTEND` e `ARQUIMAGO_FULLSTACK`), com nome formatado para exibicao.
- **Masmorra:** compoe uma colecao de `Desafio` (`List.copyOf` no acesso), encapsula `nome`, `dificuldade`, `nivelMinimo` e `energiaMinima`, controla permissao e validacao de entrada (`permissaoEntrada` e `validarEntrada`) e calcula progresso (`getQtdDesafiosConcluidos` e `isConcluida`).
- **Desafio (`abstract class`):** define os atributos imutaveis `tituloDesafio`, `trilha`, `recompensaXp`, `custoEnergia` e o controle de recompensa unica `concluido`. Centraliza o fluxo de execucao no Template Method `public final boolean tentar(Personagem, String)` e delega `respostaValida` e `avaliarResposta` para as subclasses.
- **Quiz (`extends Desafio`):** especializa `Desafio` com `enunciado`, lista imutavel `alternativas` (`List.copyOf`) e indice da alternativa correta (`indiceRC`).
- **Leitura (`extends Desafio`):** especializa `Desafio` com `conteudo` textual, concluido mediante confirmacao explicita (`"CONFIRMAR"`).
- **Excecoes customizadas de dominio:**
  - `EnergiaEsgotadaException`: lancada quando o custo da tentativa excede a energia atual do personagem, preservando o saldo anterior.
  - `RespostaInvalidaException`: lancada antes do consumo de energia quando a entrada informada viola o formato esperado pelo desafio.
  - `PreRequisitoNaoAtendidoException`: lancada ao tentar acessar uma `Masmorra` sem atingir o nivel minimo ou a energia minima exigida.
- **JanelaJogo (`extends JFrame`):** interface grafica Swing que compoe `Personagem`, `List<Masmorra>` e `SomJogo`, exibindo perfil, avatares evolutivos em tres estagios com narrativa personalizada, seletor de masmorras e painel polimorfico de atividades (`Quiz` e `Leitura`), delegando toda regra de negocio aos objetos de dominio.
- **SomJogo:** gerencia a reproducao de efeitos sonoros de acerto/erro, portas de masmorras e locucoes narradas por classe (`javax.sound.sampled` / PipeWire), com suporte a silenciamento e fallback seguro em ambientes sem som.
- **Main:** ponto de entrada da aplicacao desktop na thread de eventos do Swing (`SwingUtilities.invokeLater`).

## Diagrama de classes UML

```mermaid
classDiagram
    class Main {
        +main(String[] args)$ void
    }

    class JanelaJogo {
        -Personagem personagem
        -List~Masmorra~ masmorras
        -SomJogo somJogo
        +JanelaJogo()
        +JanelaJogo(Personagem personagem)
        +JanelaJogo(Personagem personagem, List~Desafio~ desafios)
        +comMasmorras(Personagem personagem, List~Masmorra~ masmorras)$ JanelaJogo
    }

    class SomJogo {
        -boolean ativo
        +alternar() boolean
        +tocarInicio(String prefixoClasse) void
        +tocarOrdem(String prefixoClasse) void
        +tocarVeterano(String prefixoClasse) void
        +tocarAcerto(String prefixoClasse) void
        +tocarErro() void
        +tocarMasmorraBloqueada() void
        +tocarEntrarMasmorra() void
        +parar() void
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
        #respostaValida(String resposta)* boolean
        #avaliarResposta(String resposta)* boolean
    }

    class Quiz {
        -String enunciado
        -List~String~ alternativas
        -int indiceRC
        #respostaValida(String resposta) boolean
        #avaliarResposta(String resposta) boolean
        +getEnunciado() String
        +getAlternativas() List~String~
    }

    class Leitura {
        -String conteudo
        #respostaValida(String resposta) boolean
        #avaliarResposta(String resposta) boolean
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
    JanelaJogo --> Personagem : exibe e aciona
    JanelaJogo "1" *-- "1..*" Masmorra : lista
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

1. **Encapsulamento:** `Personagem`, `Masmorra` e `Desafio` protegem seus atributos internos sem setters abertos. Nivel e arquetipo sao derivados do XP acumulado, impedindo estados inconsistentes.
2. **Abstracao, Heranca e Polimorfismo:** `Desafio` estabelece um contrato unico (`tentar`) consumido pela `JanelaJogo`, enquanto `Quiz` e `Leitura` sobrescrevem a validacao e correcao da resposta sem duplicar regras de energia ou recompensa unica.
3. **Composicao e Colecoes Imutaveis:** `Masmorra` compoe uma lista encapsulada de `Desafio` (exposta com `List.copyOf(...)`) e `Quiz` protege suas alternativas da mesma forma.
4. **Tratamento de Excecoes:** falhas de regra de negocio (`PreRequisitoNaoAtendidoException`, `EnergiaEsgotadaException` e `RespostaInvalidaException`) interrompem a operacao preservando o estado anterior do objeto e sao traduzidas em feedback visual e sonoro na camada Swing.
