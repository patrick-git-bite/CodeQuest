# CodeQuest

RPG desktop educativo de estudos de programacao em Java 21, Java Swing e Java Sound, desenvolvido por **Patrick Brando** e **Michael S. Boff** para o Trabalho de Grau B da disciplina de Programacao Orientada a Objetos (Prof. Jason Santos).

## Proposta

O estudante escolhe uma das seis ordens de RPG (*Aventureiro*, *Bardo*, *Paladino*, *Guerreiro*, *Bruxo* ou *Feiticeiro*), cria seu personagem e explora **3 masmorras progressivas** (*Cripta dos Iniciados*, *Torre das Trilhas* e *Cidadela Fullstack*), resolvendo **10 desafios praticos** de **Backend** e **Frontend** (600 XP totais) entre atividades de **Quiz** e **Leitura**. Conforme acumula experiencia, seu personagem evolui de nivel, muda dinamicamente de arquetipo tecnico (*Aprendiz*, *Mago do Backend*, *Ladino do Frontend* ou *Arquimago Fullstack*) e desbloqueia novas artes, efeitos sonoros e locucoes epicas de RPG ate atingir a consagracao Veterana no nivel 5+.

## Funcionalidades principais

- **Criacao de personagem:** escolha de nome e ordem de RPG com previa visual e sonora.
- **Painel de atributos em tempo real:** retrato, nivel geral, afinidade de estudos, XP por trilha, barra de XP, barra de energia e botao *Descansar*.
- **Tres masmorras com pre-requisitos (`Masmorra`):** controle de nivel minimo, energia minima, dificuldade e progresso individual de desafios, lancando `PreRequisitoNaoAtendidoException` quando bloqueadas.
- **Desafios polimorficos (`Desafio`, `Quiz` e `Leitura`):** recompensa concedida uma unica vez por atividade concluida, validacao previa com `RespostaInvalidaException` e consumo controlado com `EnergiaEsgotadaException`.
- **Evolucao visual, narrativa e sonora em 3 fases (`SomJogo`):**
  - **Niveis 1 e 2:** *Aprendiz da Ordem* com locucao de boas-vindas;
  - **Niveis 3 e 4 (200+ XP):** despertar do retrato oficial da Ordem + locucao e tema da classe + desbloqueio da 2a masmorra;
  - **Nivel 5+ (400+ XP):** *Ascensao Veterana* com cena completa de acao (`_action.png`), cronica lendaria personalizada, locucao epica + tema orquestral completo e desbloqueio da 3a masmorra.

## Conceitos de POO e Tecnologias

- **Java 21 (LTS) + Java Swing / Java 2D / Java Sound (`javax.sound.sampled`):** interface grafica desktop customizada e sistema completo de efeitos sonoros e locucoes WAV sem frameworks externos.
- **Encapsulamento:** `Personagem`, `Masmorra` e `Desafio` protegem seus atributos internos sem setters soltos, derivando nivel, arquetipo e conclusao sob demanda.
- **Composicao e Colecoes Imutaveis:** `Masmorra` compoe `List<Desafio>` e `Quiz` compoe `List<String>`, expondo copias defensivas com `List.copyOf`.
- **Classe Abstrata, Heranca e Polimorfismo:** `Desafio` define o contrato comum no Template Method `public final boolean tentar(Personagem, String)`, especializado por `Quiz` e `Leitura`.
- **Tratamento de Excecoes:** tres excecoes customizadas de dominio (`PreRequisitoNaoAtendidoException`, `EnergiaEsgotadaException` e `RespostaInvalidaException`), alem de validacoes com `IllegalArgumentException` e `Math.addExact`.

## Estrutura do projeto

```text
src/       # pacotes codequest.dominio, codequest.interfacegrafica e Main
resources/ # retratos/cenas em PNG, efeitos/locucoes em WAV e creditos
tests/     # 4 suites automatizadas de dominio e interface Swing
docs/      # requisitos, modelo UML e artigo academico do Grau B
```

## Como compilar e executar

Com JDK 21 instalado (com suporte grafico para abrir a janela Swing), execute na raiz do projeto:

```bash
javac -d out src/codequest/dominio/*.java src/codequest/interfacegrafica/*.java src/codequest/Main.java
java -cp out:resources codequest.Main
```

> No Windows, utilize `;` no lugar de `:` (`java -cp out;resources codequest.Main`). Tambem e possivel abrir o projeto no VS Code / IntelliJ / Eclipse e clicar diretamente em **Run** em `src/codequest/Main.java`.

## Como executar as 4 suites de testes automatizados

```bash
javac -d out src/codequest/dominio/*.java src/codequest/interfacegrafica/*.java src/codequest/Main.java tests/codequest/dominio/*.java tests/codequest/interfacegrafica/*.java
java -cp out codequest.dominio.PersonagemTeste
java -cp out codequest.dominio.DesafioTeste
java -cp out codequest.dominio.MasmorraTeste
java -cp out:resources codequest.interfacegrafica.JanelaJogoTeste
```

## Documentacao

- [Requisitos e regras de negocio](docs/requisitos.md)
- [Modelo de dominio e diagrama UML](docs/modelo-dominio.md)
- [Artigo do Trabalho de Grau B (Markdown)](docs/artigo-grau-b.md)
- [Artigo do Trabalho de Grau B (Word .docx)](docs/Artigo_CodeQuest_Grau_B.docx)
