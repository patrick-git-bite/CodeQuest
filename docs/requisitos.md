# Requisitos e regras de negocio

## Ator

**Estudante:** utiliza o programa desktop local para estudar conteudos de Backend e Frontend, enfrentar chefes em masmorras tematicas, descansar em acampamento e consagrar as seis ordens de RPG. Nao existem contas remotas ou administrador.

## Requisitos funcionais

- **RF01:** criar um personagem escolhendo nome e uma entre seis ordens de RPG (*Aventureiro*, *Bardo*, *Paladino*, *Guerreiro*, *Bruxo* e *Feiticeiro*) no *Grande Salao da Academia*.
- **RF02:** exibir em tempo real retrato, nivel geral, arquetipo de estudos, XP geral, XP por trilha, barra de energia e progresso de classes dominadas (`X/6 MAX`).
- **RF03:** listar tres masmorras com desafios de Backend e Frontend (*Cripta dos Iniciados*, *Torre das Trilhas* e *Cidadela Fullstack*), cada uma com cenario e chefe proprio.
- **RF04:** validar nivel minimo e energia minima antes de permitir o acesso a uma masmorra (`Masmorra.validarEntrada`), lancando `PreRequisitoNaoAtendidoException` e sinal sonoro correspondente.
- **RF05:** apresentar polimorficamente desafios de `Quiz` (multipla escolha) e `Leitura` (pergaminho conceitual), animando na arena o ataque do heroi (acerto), o contra-ataque do monstro (erro) e a derrota do chefe (conclusao da masmorra), incluindo cutscene estilo anime do golpe classico no golpe final de cada chefe.
- **RF06:** conceder XP uma unica vez por desafio concluido, bloqueando recompensas repetidas.
- **RF07:** liberar o Nivel Maximo (Nivel 5) e a consagracao visual/narrativa/sonora Suprema **somente ao concluir 100% dos desafios (`10/10`)**.
- **RF08:** recuperar energia para `100/100` por meio da cena interativa da *Fogueira da Floresta* (segurando `Espaco` ou clicando 3 vezes para aticar as brasas).
- **RF09:** permitir a **Troca Sucessiva de Classe** exclusivamente apos atingir o Nivel Maximo na Ordem atual, iniciando uma nova Ordem no Nivel 1 com masmorras reiniciadas polimorficamente (`criarCopiaReiniciada`) ate dominar todas as `6/6` Ordens e revelar o Final Secreto (*O Panteao das Seis Ordens*).
- **RF10:** reproduzir trilhas sonoras continuas por ambiente com reducao automatica de volume (*audio ducking*) durante as locucoes narradas, respeitando o controle `Som: ON/OFF`.

## Regras de negocio implementadas

- O personagem inicia como `Aprendiz`, nivel 1, XP zero e energia 100.
- O progresso da sessao (incluindo classes ja consagradas no Nivel Maximo) e mantido em memoria durante a execucao do programa.
- As tres masmorras somam **10 desafios e `400 XP` perfeitamente equilibrados (`200 XP Backend + 200 XP Frontend`)**, garantindo que o Nivel Maximo seja atingido exatamente no ultimo desafio:
  - *Cripta dos Iniciados* (Facil — Chefe: *Guardiao Esqueleto*): nivel minimo `1`, energia minima `15` (`4 desafios = 200 XP` → atinge Nivel 3);
  - *Torre das Trilhas* (Media — Chefe: *Golem Arcano*): nivel minimo `3`, energia minima `20` (`3 desafios = 100 XP` → atinge Nivel 4 com `300 XP`);
  - *Cidadela Fullstack* (Dificil — Chefe: *Soberano Abissal*): nivel minimo `4`, energia minima `25` (`3 desafios = 100 XP` → mantem Nivel 4 com `370 XP` ate o penultimo desafio e atinge **Nivel 5 MAX** com `400 XP` ao concluir o 10o desafio).
- Tentar entrar em uma masmorra sem nivel ou energia minima lanca `PreRequisitoNaoAtendidoException` (tocando som de bloqueio por nivel ou som de falta de energia).
- Tentativa de desafio com formato invalido (ex.: nenhuma alternativa selecionada) lanca `RespostaInvalidaException` antes de consumir energia.
- Resposta incorreta em `Quiz` consome a energia da tentativa, aciona o contra-ataque visual/sonoro do chefe, destaca a opcao incorreta e nao concede XP; resposta correta conclui o desafio, golpeia o chefe e concede sua recompensa uma unica vez.
- `Leitura` e concluida mediante confirmacao explicita (`"CONFIRMAR"`), consumindo a energia configurada e concedendo XP uma unica vez.
- O nivel geral e calculado por `1 + XP geral / 100` (divisao inteira).
- `Backend > Frontend` define `Mago do Backend`; `Frontend > Backend` define `Ladino do Frontend`; empate com pelo menos `100 XP` em cada trilha define `Arquimago Fullstack`; empate abaixo desse limite define `Aprendiz`.
- A evolucao visual e sonora da Ordem ocorre em tres marcos:
  - Niveis 1 e 2: *Aprendiz da Ordem* no Grande Salao da Academia;
  - Niveis 3 e 4: despertar do sprite oficial da Ordem escolhida e locucao intermediaria;
  - Conclusao total (`10/10` — Nivel 5 MAX): *Ascensao Suprema* com retrato lateral dourado (`*_action.png`), cena central widescreen `16:9` (`*_supremo.png`), locucao lendaria e desbloqueio da troca sucessiva de classe (`1/6` ate `6/6`, culminando na cutscene secreta do *Panteao das Seis Ordens*).
- Consumo maior que a energia disponivel lanca `EnergiaEsgotadaException`, toca o alerta sonoro `sem_energia.wav` e preserva o saldo anterior ate que o jogador descanse na fogueira.

## Excecoes customizadas do dominio

- `PreRequisitoNaoAtendidoException`
- `EnergiaEsgotadaException`
- `RespostaInvalidaException`

## Fora do escopo

Login, banco de dados remoto, servidor web, administracao externa de conteudo, loja de itens, multiplayer e execucao dinamica de codigo enviado pelo estudante.
