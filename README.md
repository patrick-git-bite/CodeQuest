# CodeQuest

RPG desktop educativo de estudos de programacao em **Java 21**, **Java Swing / Java 2D** e **Java Sound**, desenvolvido por **Patrick Brando** e **Michael S. Boff** para o Trabalho de Grau B da disciplina de Programacao Orientada a Objetos (Centro Universitario FTEC — Caxias do Sul/RS, Orientador: **Prof. Jason Santos**).

## Proposta

O estudante escolhe uma das seis ordens de RPG (*Aventureiro*, *Bardo*, *Paladino*, *Guerreiro*, *Bruxo* ou *Feiticeiro*), cria seu personagem no *Grande Salao da Academia* e explora **3 masmorras progressivas** (*Cripta dos Iniciados*, *Torre das Trilhas* e *Cidadela Fullstack*), enfrentando seus respectivos chefes ao resolver **10 desafios praticos** de **Backend** e **Frontend** (`400 XP` totais: `200 Backend + 200 Frontend`) entre atividades polimorficas de **Quiz** e **Leitura**.

A cada resposta correta, o heroi golpeia fisicamente o chefe na arena pixel-art; ao errar, sofre contra-ataque e consome energia, podendo acampar na **Fogueira da Floresta** e aticar as brasas para restaurar `100/100` de energia. Somente ao concluir todos os desafios (`10/10`), o jogador atinge o **Nivel Maximo (Nivel 5)**, revela a **Ascensao Suprema** em `16:9` e desbloqueia a **Troca Sucessiva de Classe (`1/6` ate `6/6`)** — revelando o **Final Secreto do Panteao das Seis Ordens** ao consagrar todas as classes.

## Funcionalidades principais

- **Grande Salao da Academia & Criacao de Personagem (`PainelCenaHeroi`):** escolha de nome e ordem de RPG com trilha sonora medieval continua sem interrupcao na selecao.
- **Arena de Batalha 2D nas Masmorras (`PainelArenaMasmorra`):** cenarios exclusivos para cada masmorra com barra de HP do chefe (*Guardiao Esqueleto*, *Golem Arcano* e *Soberano Abissal*), animacao de investida com *screen shake* no acerto, contra-ataque no erro e chefe derrotado ao vencer a masmorra.
- **Cutscenes Estilo Anime de Golpe Final (`PainelCutsceneGolpeFinal`):** 18 cenas widescreen `16:9` (`6 classes x 3 chefes`) exibindo o golpe classico exclusivo da Ordem ao derrotar cada chefe, com replay ao clicar na arena concluida.
- **Descanso Interativo na Fogueira da Floresta (`PainelCutsceneFogueira`):** 6 cenas noturnas `16:9` de acampamento com som real de lenha crepitando e floresta; segure `Espaco` (ou clique 3x em *Aticar a Fogueira*) para aquecer o acampamento e restaurar `100/100` de energia.
- **Ascensao Suprema no Nivel Maximo & Multiclasse Sucessiva (`1/6` a `6/6`):**
  - **Niveis 1 e 2:** *Aprendiz da Ordem* com locucao introdutoria;
  - **Niveis 3 e 4:** despertar do traje oficial da Ordem e avanco pelas masmorras;
  - **Nivel 5 (`MAX` — somente ao concluir `10/10`):** retrato lateral evoluido com moldura dourada (`*_action.png`), cena central widescreen `16:9` animada (`*_supremo.png`), locucao lendaria e liberacao do botao **Trocar Classe** (reiniciando as masmorras via copia polimorfica para evoluir a proxima Ordem do Nivel 1 ao Maximo).
- **Final Secreto Verdadeiro (`6/6` — `PainelCutscenePanteao`):** ao consagrar todas as 6 Ordens, exibe *O Panteao das Seis Ordens* com todos os herois reunidos, fanfarra real e pergaminho animado de creditos finais.
  - *Atalhos de apresentacao para demonstracao em banca:* `Ctrl + Shift + P` (marca `5/6` Ordens dominadas para fechar a 6a ao vivo) e `Ctrl + Shift + F` (abre diretamente o Final Secreto `6/6`).
- **Motor de Audio com *Stream* Continuo e *Audio Ducking* (`SomJogo`):** 6 trilhas sonoras de RPG/acampamento em loop continuo que reduzem suavemente o volume (~20%) durante as 18 locucoes narradas e retornam a 100% automaticamente, alem de impactos fisicos reais de *auto-attack* (`AA`) por classe, som de falta de energia e efeitos de combate.

## Conceitos de POO e Tecnologias

- **Java 21 (LTS) + Java Swing / Java 2D / Java Sound:** interface grafica desktop customizada e motor de audio sem bibliotecas externas.
- **Encapsulamento:** `Personagem`, `Masmorra` e `Desafio` protegem seus atributos internos (`private`), calculando nivel, arquetipo e progresso dinamicamente sem *setters* abertos.
- **Composicao e Colecoes Imutaveis:** `Masmorra` compoe `List<Desafio>` e `Quiz` compoe `List<String>`, expondo copias defensivas com `List.copyOf`.
- **Classe Abstrata, Heranca e Polimorfismo Duplo:** `Desafio` define o Template Method `public final boolean tentar(Personagem, String)` e o contrato polimorfico `criarCopiaReiniciada()`, especializados por `Quiz` e `Leitura`.
- **Tratamento de Excecoes:** tres excecoes customizadas de dominio (`PreRequisitoNaoAtendidoException`, `EnergiaEsgotadaException` e `RespostaInvalidaException`), alem de validacoes com `IllegalArgumentException` e `Math.addExact`.

## Estrutura do projeto

```text
src/       # pacotes codequest.dominio, codequest.interfacegrafica e Main
resources/ # avatares, masmorras, finalizacoes, fogueira, ascensao (PNG) e sons/trilhas (WAV)
tests/     # 4 suites automatizadas de dominio e interface Swing + audio
docs/      # requisitos, modelo UML e artigo academico do Grau B (.md e .docx)
```

## Como compilar e executar

Com JDK 21 instalado (com suporte grafico para abrir a janela Swing), execute na raiz do projeto:

```bash
javac -Xlint:all -d out src/codequest/dominio/*.java src/codequest/interfacegrafica/*.java src/codequest/Main.java
java -cp out:resources codequest.Main
```

> No Windows, utilize `;` no lugar de `:` (`java -cp out;resources codequest.Main`). Tambem e possivel abrir o projeto no VS Code / IntelliJ / Eclipse e clicar diretamente em **Run** em `src/codequest/Main.java`.

## Como executar as 4 suites de testes automatizados

```bash
javac -Xlint:all -d out src/codequest/dominio/*.java src/codequest/interfacegrafica/*.java src/codequest/Main.java tests/codequest/dominio/*.java tests/codequest/interfacegrafica/*.java
java -cp out:resources codequest.dominio.PersonagemTeste
java -cp out:resources codequest.dominio.DesafioTeste
java -cp out:resources codequest.dominio.MasmorraTeste
java -cp out:resources codequest.interfacegrafica.JanelaJogoTeste
```

## Documentacao

- [Requisitos e regras de negocio](docs/requisitos.md)
- [Modelo de dominio e diagrama UML](docs/modelo-dominio.md)
- [Artigo do Trabalho de Grau B (Markdown)](docs/artigo-grau-b.md)
- [Artigo do Trabalho de Grau B (Word .docx)](docs/Artigo_CodeQuest_Grau_B.docx)
