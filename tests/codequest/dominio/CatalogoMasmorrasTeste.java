package codequest.dominio;

import java.util.List;

public class CatalogoMasmorrasTeste {
    public static void main(String[] args) {
        List<Masmorra> masmorras = CatalogoMasmorras.criarMasmorrasPadrao();
        verificar(masmorras.size() == 3, "Catalogo possui 3 masmorras");

        int totalDesafios = masmorras.stream().mapToInt(m -> m.getDesafios().size()).sum();
        verificar(totalDesafios == 10, "Catalogo possui 10 desafios no total");

        int xpBackend = masmorras.stream()
                .flatMap(m -> m.getDesafios().stream())
                .filter(d -> d.getTrilha() == Trilha.BACKEND)
                .mapToInt(Desafio::getRecompensaXp)
                .sum();
        int xpFrontend = masmorras.stream()
                .flatMap(m -> m.getDesafios().stream())
                .filter(d -> d.getTrilha() == Trilha.FRONTEND)
                .mapToInt(Desafio::getRecompensaXp)
                .sum();
        verificar(xpBackend == 200, "Catalogo soma exatamente 200 XP em Backend");
        verificar(xpFrontend == 200, "Catalogo soma exatamente 200 XP em Frontend");

        // Simula campanha completa garantindo que o Nivel 5 (MAX) so e atingido no 10o desafio
        Personagem heroi = new Personagem("Patrick");
        int concluidos = 0;
        for (Masmorra masmorra : masmorras) {
            heroi.descansar();
            masmorra.validarEntrada(heroi);
            for (Desafio desafio : masmorra.getDesafios()) {
                heroi.descansar();
                boolean concluiu = concluirDesafio(desafio, heroi);
                verificar(concluiu, "Desafio do catalogo deve ser solucionavel: " + desafio.getTituloDesafio());
                concluidos++;
                if (concluidos < totalDesafios) {
                    verificar(heroi.getNivel() < 5, "Nivel maximo nao pode ser atingido antes do ultimo desafio");
                }
            }
            verificar(masmorra.isConcluida(), "Masmorra concluida apos todos os desafios: " + masmorra.getNome());
        }

        verificar(heroi.getExperienciaGeral() == 400, "Campanha completa soma 400 XP");
        verificar(heroi.getNivel() == 5, "Campanha completa alcanca Nivel 5");
        verificar(heroi.getArquetipo() == Arquetipo.ARQUIMAGO_FULLSTACK, "Campanha balanceada consagra Arquimago Fullstack");

        // Garante que cada chamada retorna instancias independentes (sem vazar estado concluido)
        List<Masmorra> novaCampanha = CatalogoMasmorras.criarMasmorrasPadrao();
        verificar(novaCampanha.stream().noneMatch(Masmorra::isConcluida), "Nova chamada gera masmorras limpas");

        System.out.println("Todos os testes de CatalogoMasmorras passaram.");
    }

    private static boolean concluirDesafio(Desafio desafio, Personagem heroi) {
        if (desafio instanceof Leitura) {
            return desafio.tentar(heroi, "CONFIRMAR");
        }
        if (desafio instanceof Quiz quiz) {
            for (int alt = 1; alt <= quiz.getAlternativas().size(); alt++) {
                heroi.descansar();
                if (desafio.tentar(heroi, String.valueOf(alt))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void verificar(boolean condicao, String cenario) {
        if (!condicao) {
            throw new AssertionError("Falhou: " + cenario);
        }
    }
}
