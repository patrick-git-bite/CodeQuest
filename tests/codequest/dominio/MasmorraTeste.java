package codequest.dominio;

import java.util.Arrays;
import java.util.List;

public class MasmorraTeste {
    public static void main(String[] args) {
        Desafio leitura = new Leitura(
                "Pergaminho Inicial",
                Trilha.BACKEND,
                100,
                20,
                "Classes modelam conceitos do dominio.");
        Desafio quiz = new Quiz(
                "Quiz de Composicao",
                Trilha.FRONTEND,
                100,
                20,
                "Qual colecao preserva ordem de insercao em Java?",
                List.of("List", "Set"),
                0);

        Masmorra cripta = new Masmorra(" Cripta Inicial ", " Facil ", 1, 15, List.of(leitura));
        cripta.adicionarDesafio(quiz);

        verificar("Cripta Inicial".equals(cripta.getNome()), "Nome sem espacos externos");
        verificar("Facil".equals(cripta.getDificuldade()), "Dificuldade sem espacos externos");
        verificar(cripta.getNivelMinimo() == 1, "Nivel minimo configurado");
        verificar(cripta.getEnergiaMinima() == 15, "Energia minima configurada");
        verificar(cripta.getDesafios().size() == 2, "Construtor + adicionarDesafio populam lista");
        verificar(!cripta.isConcluida(), "Masmorra inicia nao concluida");
        verificar(cripta.getQtdDesafiosConcluidos() == 0, "Zero concluidos no inicio");
        esperarExcecao(UnsupportedOperationException.class, () -> cripta.getDesafios().clear());
        esperarExcecao(IllegalArgumentException.class, () -> cripta.adicionarDesafio(quiz));
        esperarExcecao(IllegalArgumentException.class, () -> cripta.adicionarDesafio(null));

        Masmorra cidadela = new Masmorra("Cidadela Avancada", "Dificil", 3, 50, List.of(
                new Leitura("Arquitetura", Trilha.BACKEND, 100, 20, "Camadas desacopladas.")));

        Personagem heroi = new Personagem("Patrick");
        verificar(cripta.permissaoEntrada(heroi), "Nivel 1 entra na cripta");
        cripta.validarEntrada(heroi);

        verificar(!cidadela.permissaoEntrada(heroi), "Nivel 1 bloqueado na cidadela nivel 3");
        esperarExcecao(PreRequisitoNaoAtendidoException.class, () -> cidadela.validarEntrada(heroi));

        verificar(leitura.tentar(heroi, "CONFIRMAR"), "Conclui 1o desafio da cripta");
        verificar(cripta.getQtdDesafiosConcluidos() == 1, "Contabiliza 1 desafio concluido");
        verificar(!cripta.isConcluida(), "Parcialmente concluida ainda retorna false");

        verificar(quiz.tentar(heroi, "1"), "Conclui 2o desafio da cripta");
        verificar(cripta.getQtdDesafiosConcluidos() == 2, "Contabiliza 2 desafios concluidos");
        verificar(cripta.isConcluida(), "Todos os desafios vencidos concluem a masmorra");
        verificar(heroi.getNivel() == 3, "Heroi alcanca nivel 3 com 200 XP");

        Masmorra copiaReiniciada = cripta.criarCopiaReiniciada();
        verificar(!copiaReiniciada.isConcluida(), "Copia reiniciada comeca nao concluida");
        verificar(copiaReiniciada.getQtdDesafiosConcluidos() == 0, "Copia reiniciada zera desafios concluidos");
        verificar(copiaReiniciada.getDesafios().size() == 2, "Copia reiniciada preserva desafios");

        heroi.consumirEnergia(20); // 100 - 20 - 20 - 20 = 40 de energia (< 50 exigidos pela cidadela)
        verificar(heroi.getEnergia() == 40, "Saldo de energia em 40");
        verificar(!cidadela.permissaoEntrada(heroi), "Energia abaixo do minimo bloqueia entrada");
        esperarExcecao(PreRequisitoNaoAtendidoException.class, () -> cidadela.validarEntrada(heroi));

        heroi.descansar();
        verificar(cidadela.permissaoEntrada(heroi), "Apos descansar atende nivel e energia da cidadela");
        cidadela.validarEntrada(heroi);

        Masmorra vazia = new Masmorra("Sala Vazia", "Media", 1, 0);
        verificar(!vazia.isConcluida(), "Masmorra sem desafios nao consta como concluida");

        esperarExcecao(IllegalArgumentException.class, () -> cripta.permissaoEntrada(null));
        esperarExcecao(IllegalArgumentException.class, () -> cripta.validarEntrada(null));
        esperarExcecao(IllegalArgumentException.class, () -> new Masmorra(" ", "Facil", 1, 10));
        esperarExcecao(IllegalArgumentException.class, () -> new Masmorra("Nome", " ", 1, 10));
        esperarExcecao(IllegalArgumentException.class, () -> new Masmorra("Nome", "Facil", 0, 10));
        esperarExcecao(IllegalArgumentException.class, () -> new Masmorra("Nome", "Facil", 1, -1));
        esperarExcecao(IllegalArgumentException.class, () -> new Masmorra("Nome", "Facil", 1, 101));
        esperarExcecao(IllegalArgumentException.class, () -> new Masmorra("Nome", "Facil", 1, 10, null));
        esperarExcecao(IllegalArgumentException.class,
                () -> new Masmorra("Nome", "Facil", 1, 10, Arrays.asList(leitura, null)));

        System.out.println("Todos os testes de Masmorra passaram.");
    }

    private static void verificar(boolean condicao, String cenario) {
        if (!condicao) {
            throw new AssertionError("Falhou: " + cenario);
        }
    }

    private static void esperarExcecao(Class<? extends RuntimeException> tipo, Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException exception) {
            verificar(tipo.isInstance(exception), "Tipo da excecao: " + tipo.getSimpleName());
            return;
        }
        throw new AssertionError("Esperava " + tipo.getSimpleName());
    }
}
