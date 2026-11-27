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

**Resumo:** O aprendizado inicial de programação frequentemente enfrenta desafios de engajamento durante a fixação de conceitos teóricos de desenvolvimento de software. Este trabalho tem como objetivo desenvolver o *CodeQuest*, um jogo desktop no estilo RPG educativo voltado à revisão prática de conteúdos de *Backend* e *Frontend*, aplicando de forma integrada os pilares da Programação Orientada a Objetos (POO) e o tratamento de exceções em Java. A metodologia adotou a linguagem Java 21 em arquitetura separada entre modelo de domínio e interface gráfica multimídia construída com Java Swing e Java Sound, utilizando controle de versão colaborativo no GitHub e quatro baterias próprias de testes automatizados. No domínio, aplicaram-se encapsulamento estrito na gestão de experiência e energia do personagem, tipos enumerados para trilhas e arquétipos, composição de desafios em masmorras com pré-requisitos, classes abstratas, herança, polimorfismo e três exceções customizadas de negócio. Como resultado, obteve-se uma aplicação funcional com seis ordens visuais e sonoras evolutivas, três masmorras progressivas contendo dez desafios com recompensa única e validação completa das regras de negócio sem acoplamento à camada visual.

**Palavras-chave:** Programação Orientada a Objetos. Java. Swing. Gamificação. Tratamento de Exceções.

---

## 1 INTRODUÇÃO

O ensino e a prática de engenharia de software exigem a assimilação simultânea de fundamentos conceituais — como abstração, modularidade e regras de negócio — e de tecnologias voltadas tanto ao desenvolvimento *Backend* quanto ao *Frontend*. Nesse cenário amplo da educação em computação, estratégias baseadas em elementos de jogos (*gamificação* e jogos de interpretação de papéis, ou RPG) destacam-se por transformar exercícios de revisão em ciclos curtos de desafio, feedback imediato e progressão visível ao estudante.

Apesar da ampla oferta de plataformas online extensas, estudantes iniciantes frequentemente carecem de ferramentas leves, executáveis localmente e cujo próprio código-fonte sirva como objeto de estudo claro de arquitetura orientada a objetos. O foco deste projeto consiste em preencher essa lacuna prática por meio da construção do *CodeQuest*, um software desktop autoral no qual o estudante cria um aventureiro, explora masmorras temáticas respondendo desafios de programação e observa seu personagem evoluir em nível geral, forma visual, trilha sonora narrada e afinidade técnica (*Mago do Backend*, *Ladino do Frontend* ou *Arquimago Fullstack*).

A questão norteadora deste trabalho investiga como estruturar um jogo educativo funcional utilizando exclusivamente recursos nativos da plataforma Java, garantindo que todas as regras de progressão, consumo de energia, pré-requisitos de masmorras, recompensa única e validação de respostas permaneçam protegidas no modelo de domínio e desacopladas da interface gráfica. O valor acadêmico e técnico da solução reside na aplicação concreta dos pilares de Programação Orientada a Objetos estudados no semestre combinada ao uso das bibliotecas *Java Swing* e *Java Sound* como diferencial tecnológico.

Quanto à delimitação do estudo, o escopo abrange uma aplicação desktop monousuário em Java 21, com estado mantido em memória durante a sessão de uso, contemplando criação de personagem, seis ordens com três estágios visuais e narrativos por nível, duas trilhas de conhecimento e três masmorras progressivas reunindo dez desafios polimórficos de *Quiz* e *Leitura* (600 XP totais). Não fazem parte do escopo autenticação em rede, banco de dados relacional, servidor web, loja de itens, modo multijogador ou compilação dinâmica de código arbitrário enviado pelo usuário.

---

## 2 OBJETIVOS

### 2.1 Objetivo Geral

Desenvolver o software desktop *CodeQuest* em Java 21 com interface gráfica e sonora em *Java Swing* e *Java Sound*, aplicando os conceitos fundamentais de Programação Orientada a Objetos e o tratamento de exceções na construção de um RPG educativo de estudos de programação.

### 2.2 Objetivos Específicos

* Modelar um domínio orientado a objetos coeso e encapsulado para representar personagens, trilhas de estudo, arquétipos evolutivos, masmorras e atividades avaliativas;
* Implementar composição, abstração, herança e polimorfismo por meio da classe `Masmorra`, da superclasse abstrata `Desafio` e das subclasses concretas `Quiz` e `Leitura`;
* Realizar o tratamento de exceções com três classes customizadas de domínio (`PreRequisitoNaoAtendidoException`, `EnergiaEsgotadaException` e `RespostaInvalidaException`) para impedir estados inválidos;
* Construir uma interface gráfica temática 2D com efeitos sonoros e locuções por classe utilizando *Java Swing* e *Java Sound* como tecnologias complementares, preservando a separação entre visualização e regras de negócio;
* Validar o comportamento do domínio e dos componentes visuais por meio de quatro suítes de testes automatizados executáveis sem dependências externas.

---

## 3 MATERIAL, MÉTODOS E REFERENCIAL TEÓRICO

O desenvolvimento do *CodeQuest* foi conduzido pelos dois autores utilizando fluxo colaborativo de branches no *Git* e *GitHub* (`main` para entregas integradas e `feat/masmorra-desafio` para implementação incremental de masmorras e desafios). O ambiente técnico baseou-se no *OpenJDK 21 (LTS)*, empregando exclusivamente pacotes nativos da biblioteca padrão do Java (`java.util`, `java.nio.file`, `java.awt`, `javax.swing`, `javax.imageio` e `javax.sound.sampled`), assegurando reprodutibilidade exata em qualquer estação de trabalho com JDK 21 instalado.

### 3.1 Arquitetura e Pilares de Orientação a Objetos

O código-fonte foi dividido nos pacotes `codequest.dominio` e `codequest.interfacegrafica`, além do ponto de entrada `codequest.Main` e da árvore `tests/`. Os conceitos de POO estudados na disciplina foram aplicados nos seguintes componentes:

* **Encapsulamento e Invariantes de Estado (`Personagem` e `Masmorra`):** Os atributos internos de `Personagem` (`nome`, `experienciaBackend`, `experienciaFrontend` e `energia`) possuem visibilidade `private` e não expõem *setters* abertos. O nível geral (`1 + experienciaGeral / 100`) e o arquétipo técnico são calculados dinamicamente a partir do XP acumulado, evitando dessincronização de estado, enquanto `Math.addExact` previne *overflow* aritmético.
* **Tipos Enumerados (`Trilha` e `Arquetipo`):** Restringem em tempo de compilação os eixos de estudo (`BACKEND` e `FRONTEND`) e encapsulam os títulos formatados de especialização (`Aprendiz`, `Mago do Backend`, `Ladino do Frontend` e `Arquimago Fullstack`).
* **Composição e Coleções Imutáveis (`Masmorra` e `Quiz`):** `Masmorra` compõe uma lista interna de `Desafio`, controlando dificuldade, nível mínimo, energia mínima e cálculo de conclusão (`isConcluida`), expondo seus desafios com `List.copyOf(desafios)`. De modo análogo, `Quiz` protege suas alternativas com cópia defensiva imutável.
* **Classe Abstrata, Herança e Polimorfismo (`Desafio`, `Quiz` e `Leitura`):** `Desafio` foi declarada como `abstract class`, reunindo os atributos imutáveis de título, trilha, recompensa de XP, custo de energia e o estado `concluido`. No método `public final boolean tentar(Personagem, String)` — estruturado segundo o padrão comportamental *Template Method* (Gamma et al., 2000) — a superclasse controla a ordem invariável de validação, desconto de energia e recompensa única, delegando `respostaValida` e `avaliarResposta` polimorficamente às subclasses `Quiz` e `Leitura`.
* **Tratamento de Exceções (`PreRequisitoNaoAtendidoException`, `EnergiaEsgotadaException` e `RespostaInvalidaException`):** Argumentos inválidos nos construtores lançam `IllegalArgumentException` (Deitel; Deitel, 2016), enquanto violações de regras de negócio durante a partida lançam exceções específicas: `PreRequisitoNaoAtendidoException` bloqueia o acesso a masmorras sem nível ou energia mínima; `RespostaInvalidaException` rejeita tentativas vazias ou malformadas antes de descontar energia; e `EnergiaEsgotadaException` interrompe tentativas sem saldo suficiente preservando a energia restante.

### 3.2 Diferencial Tecnológico: Java Swing, Áudio Imersivo e Testes Automatizados

Como tecnologias extras além do escopo básico de console, desenvolveram-se as classes `JanelaJogo` e `SomJogo` utilizando *Java Swing*, *AWT* e *Java Sound*. Customizaram-se barras de progresso (`BasicProgressBarUI`), seletores visuais de masmorras, listas laterais (`JList`), alternância de painéis via `CardLayout`, carregamento resiliente de retratos e cenas 2D (`ImageIO`) e reprodução de efeitos sonoros de acerto/erro e locuções narradas exclusivas para cada ordem em três marcos de evolução. Os eventos visuais apenas invocam métodos do domínio em blocos `try-catch`. Para assegurar repetibilidade, implementaram-se quatro suítes automatizadas (`PersonagemTeste`, `DesafioTeste`, `MasmorraTeste` e `JanelaJogoTeste`).

---

## 4 RESULTADOS E DISCUSSÃO

O software resultou em uma aplicação desktop completa composta por painel lateral fixo de perfil do personagem, controles superiores de áudio e área central alternável entre o *Salão do Herói* e o painel *Masmorras & Desafios*. Na criação da partida, o estudante escolhe entre seis ordens (*Aventureiro*, *Bardo*, *Paladino*, *Guerreiro*, *Bruxo* e *Feiticeiro*), recebendo prévia visual, narrativa introdutória e locução temática da classe escolhida (Figura 1).

![Figura 1 — Tela inicial do Salão do Herói após criação do personagem](../out/janela-desktop.png)

Na aba *Masmorras & Desafios* (Figura 2), o jogador percorre três masmorras progressivas (*Cripta dos Iniciados* no nível 1, *Torre das Trilhas* no nível 3 e *Cidadela Fullstack* no nível 5), somando dez atividades e 600 XP totais. A interface identifica polimorficamente cada desafio da masmorra ativa: instâncias de `Quiz` geram cartões de alternativas com retorno visual e sonoro imediato, enquanto instâncias de `Leitura` apresentam o pergaminho conceitual e o botão de conclusão.

![Figura 2 — Exploração de masmorras e resolução polimórfica de Quiz com destaque de acerto](../out/janela-masmorras.png)

Paralelamente ao cálculo do arquétipo técnico (*Mago do Backend*, *Ladino do Frontend* ou *Arquimago Fullstack* quando há empate a partir de 100 XP em cada trilha), o jogo realiza revelações automáticas no *Salão do Herói* acompanhadas de locução e trilha orquestral própria: nos níveis 3 e 4 desperta-se o retrato específico da Ordem e desbloqueia-se a segunda masmorra; a partir do nível 5 (400+ XP), desbloqueiam-se a terceira masmorra e a *Ascensão Veterana* com cena completa de ação e narrativa personalizada (Figura 3).

![Figura 3 — Ascensão Veterana no Nível 5 com cena de ação e narrativa personalizada da classe](../out/janela-nivel-5.png)

A execução das quatro suítes automatizadas (`PersonagemTeste`, `DesafioTeste`, `MasmorraTeste` e `JanelaJogoTeste`) comprovou objetivamente todos os cenários planejados: (a) cliques em masmorras acima do nível atual lançam `PreRequisitoNaoAtendidoException` bloqueando a entrada; (b) tentativas sem seleção de alternativa lançam `RespostaInvalidaException` preservando 100% da energia; (c) respostas incorretas descontam energia sem conceder XP; (d) acertos concedem XP uma única vez e contabilizam a conclusão da masmorra; e (e) falta de energia lança `EnergiaEsgotadaException` até que o botão *Descansar* restaure os 100 pontos de energia.

---

## 5 CONSIDERAÇÕES FINAIS

O desenvolvimento do *CodeQuest* atingiu integralmente os objetivos geral e específicos propostos para o Trabalho de Grau B. Construiu-se um RPG educativo funcional em Java 21, *Java Swing* e *Java Sound* que demonstra, de forma prática e verificável por testes automatizados, a eficácia do encapsulamento, da composição, da herança, das classes abstratas, do polimorfismo e do tratamento de exceções customizadas na proteção das regras de negócio de um software.

Como recomendações para trabalhos futuros, sugerem-se a adição de persistência local do progresso em arquivos JSON ou SQLite, o carregamento externo de novas masmorras e questões e a expansão para novas trilhas temáticas, como Banco de Dados e Arquitetura de Software.

---

## REFERÊNCIAS

DEITEL, Paul; DEITEL, Harvey. **Java: como programar**. 10. ed. São Paulo: Pearson Prentice Hall, 2016.

GAMMA, Erich; HELM, Richard; JOHNSON, Ralph; VLISSIDES, John. **Padrões de projetos: soluções reutilizáveis de software orientado a objetos**. Porto Alegre: Bookman, 2000.

ORACLE. **JDK 21 Documentation: Java Platform, Standard Edition & Java Development Kit Version 21 API Specification**. Redwood Shores: Oracle Corporation, 2023. Disponível em: <https://docs.oracle.com/en/java/javase/21/>. Acesso em: 27 nov. 2026.

SCHILDT, Herbert. **Java: a referência completa**. 11. ed. Porto Alegre: Bookman, 2020.
