package codequest.interfacegrafica;

import java.awt.Color;

public enum OrdemHeroi {
    AVENTUREIRO(
            "aprendiz",
            "Aventureiro",
            new Color(242, 188, 78),
            new Color(255, 244, 196),
            "VORTICE ESTELAR DO DESBRAVADOR!",
            "Ordem dos Aventureiros: exploradores versateis e destemidos que desbravam tanto o Backend quanto o Frontend.",
            "Desbravador Lendario dos Reinos"),
    BARDO(
            "bardo",
            "Bardo",
            new Color(82, 228, 152),
            new Color(255, 232, 132),
            "SINFONIA DOURADA DA RUINA!",
            "Ordem dos Bardos: transforma criatividade e logica em cronicas memoraveis capazes de encantar toda a Academia.",
            "Mestre Trovador das Cronicas Arcanas"),
    PALADINO(
            "paladino",
            "Paladino",
            new Color(255, 218, 96),
            new Color(255, 250, 210),
            "JULGAMENTO SAGRADO DA LUZ DOURADA!",
            "Ordem dos Paladinos: defensores da disciplina e do codigo integro, erguem escudos dourados contra qualquer falha.",
            "Campeao Sagrado da Luz Dourada"),
    GUERREIRO(
            "guerreiro",
            "Guerreiro",
            new Color(255, 112, 54),
            new Color(255, 230, 140),
            "FENDA IMORTAL DA LAMINA RUNICA!",
            "Ordem dos Guerreiros: mestres da linha de frente que superam masmorras complexas com determinacao implacavel.",
            "Senhor Imortal da Lamina Runica"),
    BRUXO(
            "warlock",
            "Bruxo",
            new Color(192, 88, 255),
            new Color(242, 190, 255),
            "PACTO ABISSAL DO CAOS ETERNO!",
            "Ordem dos Bruxos: estudiosos de grimorios profundos que dominam pactos arcanos e segredos ocultos da computacao.",
            "Soberano Oculto dos Pactos Abissais"),
    FEITICEIRO(
            "sorcerer",
            "Feiticeiro",
            new Color(64, 222, 255),
            new Color(220, 252, 255),
            "TEMPESTADE ARCANA CELESTIAL!",
            "Ordem dos Feiticeiros: canalizadores natos de tempestades arcanas, moldando arquiteturas inteiras com pura maestria.",
            "Soberano Arcano da Tempestade");

    private final String arquivo;
    private final String nome;
    private final Color corTema;
    private final Color corBrilho;
    private final String golpeClassico;
    private final String descricaoInicial;
    private final String tituloVeterano;

    OrdemHeroi(
            String arquivo,
            String nome,
            Color corTema,
            Color corBrilho,
            String golpeClassico,
            String descricaoInicial,
            String tituloVeterano) {
        this.arquivo = arquivo;
        this.nome = nome;
        this.corTema = corTema;
        this.corBrilho = corBrilho;
        this.golpeClassico = golpeClassico;
        this.descricaoInicial = descricaoInicial;
        this.tituloVeterano = tituloVeterano;
    }

    public String getArquivo() {
        return arquivo;
    }

    public String getNome() {
        return nome;
    }

    public Color getCorTema() {
        return corTema;
    }

    public Color getCorBrilho() {
        return corBrilho;
    }

    public String getGolpeClassico() {
        return golpeClassico;
    }

    public String getDescricaoInicial() {
        return descricaoInicial;
    }

    public String getTituloVeterano() {
        return tituloVeterano;
    }

    public String historiaIntermediaria(String nomeHeroi, String arquetipo) {
        return switch (this) {
            case BARDO -> nomeHeroi + " deixou o manto de aprendiz e assumiu seu alaude encantado de Bardo! Evoluindo como "
                    + arquetipo + ", deve derrotar os chefes restantes para alcancar o Nivel Maximo.";
            case PALADINO -> nomeHeroi + " recebeu a armadura consagrada dos Paladinos! Guiado pelos estudos de "
                    + arquetipo + ", marcha pelas masmorras restantes rumo ao Nivel Maximo.";
            case GUERREIRO -> nomeHeroi + " empunhou o aco oficial dos Guerreiros da Academia! Fortalecido como "
                    + arquetipo + ", avanca contra os chefes das masmorras rumo ao Nivel Maximo.";
            case BRUXO -> nomeHeroi + " selou os primeiros tomos secretos dos Bruxos! Dominando a trilha de "
                    + arquetipo + ", enfrenta as masmorras superiores rumo ao Nivel Maximo.";
            case FEITICEIRO -> nomeHeroi + " despertou as chamas azuis da Ordem dos Feiticeiros! Como "
                    + arquetipo + ", canaliza seu poder nas masmorras finais rumo ao Nivel Maximo.";
            case AVENTUREIRO -> nomeHeroi + " provou seu valor e conquistou o traje oficial de Aventureiro! Atuando como "
                    + arquetipo + ", segue para conquistar todas as masmorras rumo ao Nivel Maximo.";
        };
    }

    public String historiaVeterana(String nomeHeroi, String arquetipo) {
        return switch (this) {
            case BARDO -> "O Bardo " + nomeHeroi + " tornou-se o Mestre Trovador das Cronicas Arcanas! Consagrado como "
                    + arquetipo + ", transforma algoritmos e interfaces em acordes lendarios que ecoam por todo o reino.";
            case PALADINO -> "O Paladino " + nomeHeroi + " tornou-se o Campeao Sagrado da Luz Dourada! Revestido pela honra de "
                    + arquetipo + ", protege sistemas inteiros com perfeicao e coragem inabalavel.";
            case GUERREIRO -> "O Guerreiro " + nomeHeroi + " tornou-se o Senhor Imortal da Lamina Runica! Forjado nas masmorras como "
                    + arquetipo + ", nenhum desafio de codigo resiste a forca do seu golpe.";
            case BRUXO -> "O Bruxo " + nomeHeroi + " tornou-se o Soberano Oculto dos Pactos Abissais! Mestre absoluto como "
                    + arquetipo + ", curva sombras, excecoes e estruturas complexas a sua vontade.";
            case FEITICEIRO -> "Flutuando sobre runas vivas de pura energia, o Feiticeiro " + nomeHeroi
                    + " tornou-se o Soberano Arcano da Tempestade! Consagrado como " + arquetipo
                    + ", comanda relampagos de logica e arquitetura suprema.";
            case AVENTUREIRO -> "De simples iniciado a lenda viva, " + nomeHeroi
                    + " tornou-se o Desbravador Lendario dos Reinos! Com a maestria de " + arquetipo
                    + ", dominou os segredos mais altos da Academia.";
        };
    }

    public static OrdemHeroi porIndice(int indice) {
        OrdemHeroi[] valores = values();
        if (indice < 0 || indice >= valores.length) {
            return AVENTUREIRO;
        }
        return valores[indice];
    }

    public static OrdemHeroi porArquivo(String arquivo) {
        if (arquivo == null) {
            return AVENTUREIRO;
        }
        for (OrdemHeroi ordem : values()) {
            if (ordem.arquivo.equals(arquivo)) {
                return ordem;
            }
        }
        return AVENTUREIRO;
    }

    public static String[] nomes() {
        OrdemHeroi[] valores = values();
        String[] nomes = new String[valores.length];
        for (int i = 0; i < valores.length; i++) {
            nomes[i] = valores[i].nome;
        }
        return nomes;
    }
}
