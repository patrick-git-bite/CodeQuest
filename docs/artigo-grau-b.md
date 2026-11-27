# CODEQUEST: DESENVOLVIMENTO DE UM RPG EDUCATIVO EM JAVA SWING APLICANDO PROGRAMAÇÃO ORIENTADA A OBJETOS

**Patrick Brando**  
patrick.brando@acad.ftec.com.br  

**Michael S. Boff**  
michael.boff@acad.ftec.com.br  

**PROFESSOR ORIENTADOR: Jason Santos**  
jason.santos@acad.ftec.com.br  

**Programação Orientada a Objetos**  
**Caxias do Sul - RS**

---

**Resumo:** O aprendizado inicial de programação frequentemente enfrenta desafios de engajamento durante a fixação de conceitos teóricos de desenvolvimento de software. Este trabalho tem como objetivo desenvolver o *CodeQuest*, um jogo desktop no estilo RPG educativo voltado à revisão prática de conteúdos de *Backend* e *Frontend*, aplicando de forma integrada os pilares da Programação Orientada a Objetos (POO) e o tratamento de exceções em Java. A metodologia adotou a linguagem Java 21 em arquitetura desacoplada entre modelo de domínio e interface gráfica multimídia construída com *Java Swing*, *Java 2D* e *Java Sound*, utilizando controle de versão colaborativo no GitHub e quatro baterias próprias de testes automatizados. No domínio, aplicaram-se encapsulamento estrito na gestão de experiência e energia do personagem, tipos enumerados para trilhas e arquétipos, composição de desafios em masmorras com pré-requisitos, classes abstratas, herança, polimorfismo em avaliação e clonagem de atividades, e três exceções customizadas de negócio. Como resultado, obteve-se uma aplicação funcional com seis ordens de RPG, combate visual em três masmorras com chefes próprios, acampamento interativo de recuperação de energia, trilha sonora contínua com *audio ducking* automático, sistema sucessivo de prestígio multiclasse (`1/6` a `6/6`) e validação integral das regras de negócio.

**Palavras-chave:** Programação Orientada a Objetos. Java. Swing. Gamificação. Tratamento de Exceções.

---

## 1 INTRODUÇÃO

O ensino e a prática de engenharia de software exigem a assimilação simultânea de fundamentos conceituais — como abstração, modularidade e regras de negócio — e de tecnologias voltadas tanto ao desenvolvimento *Backend* quanto ao *Frontend*. Nesse cenário amplo da educação em computação, estratégias baseadas em elementos de jogos (*gamificação* e jogos de interpretação de papéis, ou RPG) destacam-se por transformar exercícios de revisão em ciclos curtos de desafio, combate simbólico, feedback imediato e progressão visível ao estudante.

Apesar da ampla oferta de plataformas online extensas, estudantes iniciantes frequentemente carecem de ferramentas leves, executáveis localmente e cujo próprio código-fonte sirva como objeto de estudo claro de arquitetura orientada a objetos. O foco deste projeto consiste em preencher essa lacuna prática por meio da construção do *CodeQuest*, um software desktop autoral no qual o estudante cria um aventureiro, enfrenta chefes em masmorras temáticas respondendo desafios de programação, descansa ao redor da fogueira na floresta e evolui seu personagem em nível geral, forma visual, trilha sonora narrada e afinidade técnica (*Mago do Backend*, *Ladino do Frontend* ou *Arquimago Fullstack*).

A questão norteadora deste trabalho investiga como estruturar um jogo educativo imersivo utilizando exclusivamente recursos nativos da plataforma Java, garantindo que todas as regras de progressão, consumo de energia, pré-requisitos de masmorras, recompensa única, reinício multiclasse e validação de respostas permaneçam protegidas no modelo de domínio e desacopladas da interface gráfica. O valor acadêmico e técnico da solução reside na aplicação concreta dos pilares de Programação Orientada a Objetos estudados no semestre combinada ao uso das bibliotecas *Java Swing*, *Java 2D* e *Java Sound* como diferencial tecnológico.

Quanto à delimitação do estudo, o escopo abrange uma aplicação desktop monousuário em Java 21, com estado mantido em memória durante a sessão de uso, contemplando criação de personagem, seis ordens com evolução até a *Ascensão Suprema* no Nível Máximo (400 XP totais distribuídos entre 200 XP de *Backend* e 200 XP de *Frontend*), três masmorras progressivas reunindo dez desafios polimórficos de *Quiz* e *Leitura*, descanso interativo em fogueira e progressão sucessiva entre as seis classes até o desbloqueio do final secreto do *Panteão das Seis Ordens*. Não fazem parte do escopo autenticação em rede, banco de dados relacional, servidor web, loja de itens, modo multijogador ou compilação dinâmica de código arbitrário enviado pelo usuário.

---

## 2 OBJETIVOS

### 2.1 Objetivo Geral

Desenvolver o software desktop *CodeQuest* em Java 21 com interface gráfica e sonora em *Java Swing*, *Java 2D* e *Java Sound*, aplicando os conceitos fundamentais de Programação Orientada a Objetos e o tratamento de exceções na construção de um RPG educativo de estudos de programação.

### 2.2 Objetivos Específicos

* Modelar um domínio orientado a objetos coeso e encapsulado para representar personagens, trilhas de estudo, arquétipos evolutivos, masmorras e atividades avaliativas;
* Implementar composição, abstração, herança e polimorfismo por meio da classe `Masmorra`, da superclasse abstrata `Desafio` e das subclasses concretas `Quiz` e `Leitura`, incluindo avaliação polimórfica e cópia reiniciada para múltiplas jornadas;
* Realizar o tratamento de exceções com três classes customizadas de domínio (`PreRequisitoNaoAtendidoException`, `EnergiaEsgotadaException` e `RespostaInvalidaException`) para impedir estados inválidos;
* Construir uma interface gráfica multimídia 2D com arenas de combate contra chefes, cutscenes de golpe final, acampamento interativo e trilhas sonoras contínuas com *audio ducking* em *Java Swing* e *Java Sound*, preservando a separação entre visualização e regras de negócio;
* Validar o comportamento do domínio, da interface e do sistema de áudio por meio de quatro suítes de testes automatizados executáveis sem dependências externas.

---

## 3 MATERIAL, MÉTODOS E REFERENCIAL TEÓRICO

O desenvolvimento do *CodeQuest* foi conduzido pelos dois autores utilizando fluxo colaborativo de branches no *Git* e *GitHub* (`main` para entregas integradas e `feat/masmorra-desafio` para implementação incremental de masmorras e desafios). O ambiente técnico baseou-se no *OpenJDK 21 (LTS)*, empregando exclusivamente pacotes nativos da biblioteca padrão do Java (`java.util`, `java.io`, `java.nio.file`, `java.awt`, `javax.swing`, `javax.imageio` e `javax.sound.sampled`), assegurando reprodutibilidade em qualquer estação de trabalho com JDK 21 instalado.

### 3.1 Arquitetura e Pilares de Orientação a Objetos

O código-fonte foi organizado nos pacotes `codequest.dominio` e `codequest.interfacegrafica`, além do ponto de entrada `codequest.Main` e da árvore `tests/`. Os conceitos de POO estudados na disciplina foram aplicados nos seguintes componentes:

* **Encapsulamento e Invariantes de Estado (`Personagem` e `Masmorra`):** Os atributos internos de `Personagem` (`nome`, `experienciaBackend`, `experienciaFrontend` e `energia`) possuem visibilidade `private` e não expõem *setters* abertos. O nível geral (`1 + experienciaGeral / 100`) e o arquétipo técnico são calculados dinamicamente a partir do XP acumulado, evitando dessincronização de estado, enquanto `Math.addExact` previne *overflow* aritmético.
* **Tipos Enumerados (`Trilha` e `Arquetipo`):** Restringem em tempo de compilação os eixos de estudo (`BACKEND` e `FRONTEND`) e encapsulam os títulos formatados de especialização (`Aprendiz`, `Mago do Backend`, `Ladino do Frontend` e `Arquimago Fullstack`).
* **Composição e Coleções Imutáveis (`Masmorra` e `Quiz`):** `Masmorra` compõe uma lista interna de `Desafio`, controlando dificuldade, nível mínimo, energia mínima e cálculo de conclusão (`isConcluida`), expondo seus desafios com `List.copyOf(desafios)`. De modo análogo, `Quiz` protege suas alternativas com cópia defensiva imutável.
* **Classe Abstrata, Herança e Polimorfismo Duplo (`Desafio`, `Quiz` e `Leitura`):** `Desafio` foi declarada como `abstract class`, reunindo título, trilha, recompensa de XP, custo de energia e o estado `concluido`. No método `public final boolean tentar(Personagem, String)` — estruturado segundo o padrão comportamental *Template Method* (Gamma et al., 2000) — a superclasse controla a ordem invariável de validação, desconto de energia e recompensa única, delegando `respostaValida` e `avaliarResposta` polimorficamente às subclasses `Quiz` e `Leitura`. Adicionalmente, o método abstrato `criarCopiaReiniciada()` permite a clonagem polimórfica limpa das masmorras ao iniciar uma nova classe de prestígio sem violar o encapsulamento do estado `concluido`.
* **Tratamento de Exceções (`PreRequisitoNaoAtendidoException`, `EnergiaEsgotadaException` e `RespostaInvalidaException`):** Argumentos inválidos nos construtores lançam `IllegalArgumentException` (Deitel; Deitel, 2016), enquanto violações de regras de negócio durante a partida lançam exceções específicas: `PreRequisitoNaoAtendidoException` bloqueia o acesso a masmorras sem nível ou energia mínima; `RespostaInvalidaException` rejeita tentativas vazias ou malformadas antes de descontar energia; e `EnergiaEsgotadaException` interrompe tentativas sem saldo suficiente preservando a energia restante.

### 3.2 Diferencial Tecnológico: Renderização Java 2D, Cutscenes Interativas e Stream de Áudio

Na camada `codequest.interfacegrafica`, construiu-se um conjunto modular de componentes Swing customizados: `JanelaJogo`, `PainelCenaHeroi` (cenário responsivo em `16:9` do *Grande Salão da Academia* e da *Ascensão Suprema*), `PainelArenaMasmorra` (combate lateral em pixel-art com quatro estados animados, barra de HP do chefe e tremor de câmera), `PainelCutsceneGolpeFinal` (18 cenas estilo anime do golpe clássico ao derrotar cada chefe), `PainelCutsceneFogueira` (acampamento noturno na floresta onde o jogador atiça as brasas para restaurar energia) e `PainelCutscenePanteao` (final secreto com créditos rolantes ao consagrar todas as seis ordens). Na classe `SomJogo`, implementou-se reprodução de trilhas sonoras contínuas em loop com *audio ducking* em tempo real (reduzindo suavemente o volume da música durante as locuções narradas sem interromper a faixa), somada a impactos físicos sintetizados por classe. Para assegurar repetibilidade, implementaram-se quatro suítes automatizadas (`PersonagemTeste`, `DesafioTeste`, `MasmorraTeste` e `JanelaJogoTeste`).

---

## 4 RESULTADOS E DISCUSSÃO

O software resultou em uma aplicação desktop completa composta por painel lateral fixo de perfil do personagem, controles superiores de áudio e área central alternável entre o *Salão do Herói* e o painel *Masmorras & Desafios*. Na criação da partida, o estudante escolhe entre seis ordens (*Aventureiro*, *Bardo*, *Paladino*, *Guerreiro*, *Bruxo* e *Feiticeiro*), visualizando o aprendiz sobre o estrado do *Grande Salão da Academia* ao som da trilha medieval contínua e recebendo a locução introdutória ao confirmar o personagem (Figura 1).

![Figura 1 — Tela inicial do Salão do Herói no Grande Salão da Academia após criação do personagem](../out/janela-desktop.png)

Na aba *Masmorras & Desafios* (Figura 2), o jogador percorre três masmorras progressivas (*Cripta dos Iniciados* no nível 1 contra o *Guardião Esqueleto*, *Torre das Trilhas* no nível 3 contra o *Golem Arcano* e *Cidadela Fullstack* no nível 4 contra o *Soberano Abissal*), totalizando dez desafios e 400 XP equilibrados entre *Backend* e *Frontend*. Acertos acionam a investida física e sonora do herói reduzindo o HP do chefe, erros disparam o contra-ataque do monstro descontando energia, e o botão *Descansar* abre o acampamento noturno na floresta para atiçar a fogueira e restaurar `100/100` de energia.

![Figura 2 — Arena de batalha na masmorra com barra de HP do chefe e ataque certeiro em Quiz polimórfico](../out/arena-3-heroi-hitando.png)

Ao concluir o último desafio de cada masmorra, uma *cutscene* em tela cheia apresenta o golpe clássico exclusivo da Ordem aniquilando o chefe (Figura 3). Somente ao vencer integralmente os dez desafios (`10/10`), o herói alcança o **Nível Máximo (Nível 5 — 400 XP)** como *Arquimago Fullstack*, evoluindo o retrato lateral em moldura dourada, revelando a cena panorâmica `16:9` de *Ascensão Suprema* e desbloqueando o botão **Trocar Classe (`1/6 MAX`)** para iniciar sucessivamente uma nova Ordem do Nível 1 ao Máximo — culminando no final secreto d'*O Panteão das Seis Ordens* ao dominar todas as seis classes (Figura 4).

![Figura 3 — Cutscene estilo anime de Golpe Final Supremo ao derrotar o chefe da Cidadela Fullstack](../out/cutscene-golpefinal-boss3.png)

![Figura 4 — Ascensão Suprema no Nível Máximo (10/10) com ícone evoluído e troca sucessiva de classe desbloqueada](../out/salao-supremo-1080p.png)

A execução das quatro suítes automatizadas (`PersonagemTeste`, `DesafioTeste`, `MasmorraTeste` e `JanelaJogoTeste`) comprovou objetivamente todos os cenários planejados: (a) cliques em masmorras acima do nível atual lançam `PreRequisitoNaoAtendidoException`; (b) tentativas sem seleção de alternativa lançam `RespostaInvalidaException` preservando 100% da energia; (c) respostas incorretas acionam o golpe do monstro e descontam energia sem conceder XP; (d) falta de energia lança `EnergiaEsgotadaException` até a recuperação na fogueira; (e) o Nível Máximo e a *Ascensão Suprema* ocorrem exclusivamente na conclusão total (`10/10`); e (f) a troca sucessiva de classe permanece bloqueada durante a evolução e reinicia polimorficamente as masmorras até a conquista das `6/6` Ordens.

---

## 5 CONSIDERAÇÕES FINAIS

O desenvolvimento do *CodeQuest* atingiu integralmente os objetivos geral e específicos propostos para o Trabalho de Grau B. Construiu-se um RPG educativo funcional e imersivo em Java 21, *Java Swing*, *Java 2D* e *Java Sound* que demonstra, de forma prática e verificável por testes automatizados, a eficácia do encapsulamento, da composição, da herança, das classes abstratas, do polimorfismo e do tratamento de exceções customizadas na proteção das regras de negócio de um software.

Como recomendações para trabalhos futuros, sugerem-se a adição de persistência local do progresso em arquivos JSON ou SQLite, o carregamento externo de novos pacotes de masmorras e questões e a expansão para novas trilhas temáticas, como Banco de Dados e Arquitetura de Software.

---

## REFERÊNCIAS

DEITEL, Paul; DEITEL, Harvey. **Java: como programar**. 10. ed. São Paulo: Pearson Prentice Hall, 2016.

GAMMA, Erich; HELM, Richard; JOHNSON, Ralph; VLISSIDES, John. **Padrões de projetos: soluções reutilizáveis de software orientado a objetos**. Porto Alegre: Bookman, 2000.

ORACLE. **JDK 21 Documentation: Java Platform, Standard Edition & Java Development Kit Version 21 API Specification**. Redwood Shores: Oracle Corporation, 2023. Disponível em: <https://docs.oracle.com/en/java/javase/21/>. Acesso em: 27 nov. 2026.

SCHILDT, Herbert. **Java: a referência completa**. 11. ed. Porto Alegre: Bookman, 2020.
