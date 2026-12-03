package codequest.dominio;

import java.util.List;

public final class CatalogoMasmorras {
    private CatalogoMasmorras() {}

    // Catalogo oficial balanceado com 3 Masmorras (10 desafios = 400 XP: 200 Backend + 200 Frontend).
    // Garante que o Nivel Maximo (Nivel 5) seja atingido somente ao concluir o 10o desafio.
    public static List<Masmorra> criarMasmorrasPadrao() {
        Masmorra criptaIniciados = new Masmorra(
                "Cripta dos Iniciados",
                "Facil",
                1,
                15,
                List.of(
                        new Leitura(
                                "Encapsulamento em POO",
                                Trilha.BACKEND,
                                50,
                                15,
                                "Em POO, o encapsulamento oculta os atributos internos da classe (private) e permite alteracoes somente por metodos que validam as regras de negocio, impedindo estados invalidos."),
                        new Quiz(
                                "Heranca em Java",
                                Trilha.BACKEND,
                                50,
                                20,
                                "Qual palavra-chave da linguagem Java indica que uma subclasse herda atributos e metodos de uma superclasse?",
                                List.of("implements", "extends", "super", "abstract"),
                                1),
                        new Leitura(
                                "Semantica no HTML5",
                                Trilha.FRONTEND,
                                50,
                                15,
                                "Tags semanticas como <header>, <nav>, <main>, <article> e <footer> comunicam o significado estrutural de cada bloco da pagina para navegadores e leitores de tela."),
                        new Quiz(
                                "Alinhamento Flexbox",
                                Trilha.FRONTEND,
                                50,
                                20,
                                "No CSS, qual declaracao transforma um container em um contexto flexivel para alinhar itens em linha ou coluna?",
                                List.of("position: relative", "display: flex", "float: inline-start", "box-sizing: border-box"),
                                1)));

        Masmorra torreTrilhas = new Masmorra(
                "Torre das Trilhas",
                "Media",
                3,
                20,
                List.of(
                        new Quiz(
                                "Polimorfismo e @Override",
                                Trilha.BACKEND,
                                35,
                                25,
                                "Qual anotacao em Java verifica em tempo de compilacao que um metodo esta sobrescrevendo corretamente um metodo da superclasse?",
                                List.of("@Overload", "@Override", "@Polimorphic", "@Final"),
                                1),
                        new Quiz(
                                "Especificidade no CSS",
                                Trilha.FRONTEND,
                                35,
                                25,
                                "Entre os seletores CSS abaixo, qual possui a MAIOR especificidade ao estilizar um elemento?",
                                List.of("Seletor de tag (div)", "Seletor de classe (.cartao)", "Seletor de ID (#perfil)", "Seletor universal (*)"),
                                2),
                        new Leitura(
                                "Tratamento de Excecoes",
                                Trilha.BACKEND,
                                30,
                                15,
                                "Excecoes separam o fluxo normal do tratamento de falhas (try-catch). Excecoes de dominio como EnergiaEsgotadaException tornam os erros expressivos e preservam o estado do objeto.")));

        Masmorra cidadelaFullstack = new Masmorra(
                "Cidadela Fullstack",
                "Dificil",
                4,
                25,
                List.of(
                        new Quiz(
                                "Eventos no JavaScript",
                                Trilha.FRONTEND,
                                35,
                                25,
                                "Qual metodo padrao do JavaScript registra uma funcao para reagir ao clique de um botao sem sobrescrever outros ouvintes?",
                                List.of("elemento.onClickNow()", "elemento.addEventListener('click', fn)", "document.listenClick(fn)", "window.trigger('click')"),
                                1),
                        new Quiz(
                                "Colecoes Imutaveis Java",
                                Trilha.BACKEND,
                                35,
                                25,
                                "Qual chamada cria uma copia imutavel de uma lista em Java moderno, lancando excecao caso alguem tente adicionar ou remover itens?",
                                List.of("new ArrayList<>(lista)", "List.copyOf(lista)", "Arrays.sort(lista)", "lista.clone()"),
                                1),
                        new Quiz(
                                "Media Queries CSS",
                                Trilha.FRONTEND,
                                30,
                                20,
                                "Qual recurso do CSS permite aplicar estilos diferentes conforme a largura da tela do dispositivo (mobile, tablet ou desktop)?",
                                List.of("@media (max-width: 768px)", "@keyframes resize", "@import screen", "display: responsive"),
                                0)));

        return List.of(criptaIniciados, torreTrilhas, cidadelaFullstack);
    }
}
