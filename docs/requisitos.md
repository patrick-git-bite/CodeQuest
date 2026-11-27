# Requisitos e regras de negocio

## Ator

**Estudante:** utiliza o programa desktop local para estudar conteudos de Backend e Frontend, explorar masmorras tematicas e evoluir seu personagem em estilo RPG. Nao existem contas remotas ou administrador.

## Requisitos funcionais

- **RF01:** criar um personagem escolhendo nome e uma entre seis ordens visuais de RPG.
- **RF02:** mostrar nivel, arquetipo de estudos, XP geral, XP por trilha e barra de energia.
- **RF03:** listar tres masmorras com desafios fixos de Backend e Frontend (*Cripta dos Iniciados*, *Torre das Trilhas* e *Cidadela Fullstack*).
- **RF04:** verificar nivel minimo e energia minima antes de permitir o acesso a uma masmorra (`Masmorra.validarEntrada`), bloqueando entradas sem pre-requisito.
- **RF05:** apresentar polimorficamente desafios de `Quiz` (multipla escolha) e `Leitura` (estudo guiado) e informar o resultado visual e sonoro.
- **RF06:** conceder XP uma unica vez por desafio concluido, bloqueando recompensas repetidas.
- **RF07:** atualizar nivel, arquetipo tecnico e evolucao visual/narrativa/sonora da ordem conforme a experiencia adquirida.
- **RF08:** recuperar energia ao descansar, restaurando o limite maximo de 100 pontos.
- **RF09:** exibir alertas claros de validacao e das tres excecoes de negocio na janela Swing.

## Regras de negocio implementadas

- O personagem inicia como `Aprendiz`, nivel 1, XP zero e energia 100.
- O progresso e mantido em memoria durante a execucao do programa.
- As tres masmorras possuem requisitos graduais:
  - *Cripta dos Iniciados* (Facil): nivel minimo 1, energia minima 15 (4 desafios = 200 XP);
  - *Torre das Trilhas* (Media): nivel minimo 3, energia minima 20 (3 desafios = 200 XP);
  - *Cidadela Fullstack* (Dificil): nivel minimo 5, energia minima 25 (3 desafios = 200 XP).
- Tentar entrar em uma masmorra sem nivel ou energia minima lanca `PreRequisitoNaoAtendidoException`.
- Tentativa de desafio com formato invalido (ex.: nenhuma alternativa selecionada) lanca `RespostaInvalidaException` antes de consumir energia.
- Resposta incorreta em `Quiz` consome a energia da tentativa, destaca a opcao incorreta e nao concede XP; resposta correta conclui o desafio e concede sua recompensa uma unica vez.
- `Leitura` e concluida mediante confirmacao explicita (`"CONFIRMAR"`), consumindo a energia configurada e concedendo XP uma unica vez.
- O nivel geral e calculado por `1 + XP geral / 100` (divisao inteira): 0 a 99 XP = nivel 1; 100 a 199 XP = nivel 2; 200 XP = nivel 3; 400 XP = nivel 5.
- `Backend > Frontend` define `Mago do Backend`; `Frontend > Backend` define `Ladino do Frontend`; empate com pelo menos 100 XP em cada trilha define `Arquimago Fullstack`; empate abaixo desse limite define `Aprendiz`.
- A ordem de RPG escolhida evolui em 3 fases visuais e sonoras (com locucao e trilha orquestral propria):
  - Niveis 1 e 2: *Aprendiz da Ordem* com retrato inicial;
  - Niveis 3 e 4: retrato proprio da Ordem escolhida;
  - Nivel 5 em diante: *Ascensao Veterana* com cena completa de acao (`_action.png`) e historia lendaria personalizada.
- Descanso recupera a energia para 100. Consumo maior que a energia disponivel lanca `EnergiaEsgotadaException` e preserva o saldo anterior.

## Excecoes customizadas do dominio

- `PreRequisitoNaoAtendidoException`
- `EnergiaEsgotadaException`
- `RespostaInvalidaException`

## Fora do escopo

Login, banco de dados, servidor web, administracao externa de conteudo, moedas, loja, multiplayer e execucao dinamica de codigo enviado pelo estudante.
