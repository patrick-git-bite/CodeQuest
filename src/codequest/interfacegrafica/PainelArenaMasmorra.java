package codequest.interfacegrafica;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.Timer;

public final class PainelArenaMasmorra extends JPanel {
    private static final long serialVersionUID = 1L;

    public enum EstadoCombate {
        EXPLORANDO,
        HEROI_ATACANDO,
        MONSTRO_ATACANDO,
        BOSS_DERROTADO
    }

    private static final Color OURO = new Color(206, 171, 91);
    private static final Color TEXTO = new Color(242, 232, 208);
    private static final Color FUNDO_HUD = new Color(20, 18, 16, 212);
    private static final Color VERDE_BORDA = new Color(98, 196, 138);
    private static final Color VERMELHO_HP = new Color(188, 44, 42);
    private static final Color VERMELHO_CLARO = new Color(245, 96, 82);

    private static final String[] NOMES_BOSS = {
        "Guardiao Esqueleto",
        "Golem Arcano",
        "Soberano Abissal"
    };

    private transient final BufferedImage[] cenariosMasmorra = new BufferedImage[3];
    private transient final BufferedImage[] spritesBoss = new BufferedImage[3];
    private transient final Map<String, BufferedImage> spritesHeroi = new HashMap<>();

    private EstadoCombate estado = EstadoCombate.EXPLORANDO;
    private int indiceMasmorra;
    private String nomeMasmorra = "Cripta dos Iniciados";
    private String classeArquivo = "aprendiz";
    private String retratoHeroi = "aprendiz";
    private String nomeHeroi = "Aventureiro";
    private String nomeOrdem = "Aventureiro";
    private int nivelHeroi = 1;
    private int hpRestante = 4;
    private int hpTotal = 4;
    private String textoImpacto = "";
    private int quadroAnimacao;
    private transient Timer timerAnimacao;
    private transient Runnable aoClicarReplayFinalizador;

    public PainelArenaMasmorra() {
        setName("arenaMasmorra");
        setPreferredSize(new Dimension(620, 166));
        setMinimumSize(new Dimension(480, 154));
        setBackground(new Color(22, 20, 18));
        setBorder(BorderFactory.createLineBorder(OURO, 2));
        carregarRecursos();
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (estado == EstadoCombate.BOSS_DERROTADO && aoClicarReplayFinalizador != null) {
                    aoClicarReplayFinalizador.run();
                }
            }
        });
    }

    public void setAoClicarReplayFinalizador(Runnable acao) {
        this.aoClicarReplayFinalizador = acao;
    }

    public EstadoCombate getEstado() {
        return estado;
    }

    public void atualizarCena(
            int indiceMasmorra,
            String nomeMasmorra,
            String classeArquivo,
            String retratoHeroi,
            String nomeHeroi,
            String nomeOrdem,
            int nivelHeroi,
            int desafiosRestantes,
            int totalDesafios,
            boolean manterEstadoCombateRecente) {
        this.indiceMasmorra = Math.max(0, indiceMasmorra);
        this.nomeMasmorra = nomeMasmorra == null ? "Masmorra" : nomeMasmorra;
        this.classeArquivo = classeArquivo == null ? "aprendiz" : classeArquivo;
        this.retratoHeroi = retratoHeroi == null ? "aprendiz" : retratoHeroi;
        this.nomeHeroi = (nomeHeroi == null || nomeHeroi.isBlank()) ? "Aventureiro" : nomeHeroi;
        this.nomeOrdem = (nomeOrdem == null || nomeOrdem.isBlank()) ? "Aventureiro" : nomeOrdem;
        this.nivelHeroi = Math.max(1, nivelHeroi);
        this.hpRestante = Math.max(0, desafiosRestantes);
        this.hpTotal = Math.max(1, totalDesafios);

        if (totalDesafios > 0 && desafiosRestantes <= 0) {
            if (this.estado != EstadoCombate.BOSS_DERROTADO) {
                pararAnimacao();
                this.estado = EstadoCombate.BOSS_DERROTADO;
                this.quadroAnimacao = 12;
                this.textoImpacto = "DERROTADO!";
            }
        } else if (!manterEstadoCombateRecente || this.estado == EstadoCombate.BOSS_DERROTADO) {
            pararAnimacao();
            this.estado = EstadoCombate.EXPLORANDO;
            this.quadroAnimacao = 0;
            this.textoImpacto = "";
        }
        setCursor(Cursor.getPredefinedCursor(
                estado == EstadoCombate.BOSS_DERROTADO ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        repaint();
    }

    public void registrarGolpeHeroi(int xpGanho, boolean derrotouBoss) {
        pararAnimacao();
        this.hpRestante = Math.max(0, this.hpRestante);
        if (derrotouBoss) {
            this.estado = EstadoCombate.BOSS_DERROTADO;
            this.textoImpacto = "GOLPE FINAL! +" + xpGanho + " XP";
        } else {
            this.estado = EstadoCombate.HEROI_ATACANDO;
            this.textoImpacto = "-1 HP!  +" + xpGanho + " XP";
        }
        iniciarAnimacao(12);
    }

    public void registrarGolpeMonstro(int energiaPerdida) {
        pararAnimacao();
        this.estado = EstadoCombate.MONSTRO_ATACANDO;
        this.textoImpacto = "-" + energiaPerdida + " ENERGIA!";
        iniciarAnimacao(12);
    }

    public void encerrar() {
        pararAnimacao();
    }

    void concluirAnimacao() {
        pararAnimacao();
        this.quadroAnimacao = 12;
        setCursor(Cursor.getPredefinedCursor(
                estado == EstadoCombate.BOSS_DERROTADO ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        repaint();
    }

    private void iniciarAnimacao(int totalQuadros) {
        this.quadroAnimacao = 4;
        repaint();
        timerAnimacao = new Timer(45, event -> {
            quadroAnimacao++;
            if (quadroAnimacao >= totalQuadros) {
                quadroAnimacao = totalQuadros;
                ((Timer) event.getSource()).stop();
            }
            repaint();
        });
        timerAnimacao.start();
    }

    private void pararAnimacao() {
        if (timerAnimacao != null && timerAnimacao.isRunning()) {
            timerAnimacao.stop();
        }
    }

    private void carregarRecursos() {
        for (int i = 0; i < 3; i++) {
            cenariosMasmorra[i] = lerImagem("masmorras", "masmorra_" + (i + 1) + ".png");
            spritesBoss[i] = lerImagem("masmorras", "boss_" + (i + 1) + ".png");
        }
        String[] herois = {"aprendiz", "bardo", "paladino", "guerreiro", "warlock", "sorcerer"};
        for (String h : herois) {
            spritesHeroi.put(h, lerImagem("avatares", h + ".png"));
        }
    }

    private BufferedImage lerImagem(String pasta, String arquivo) {
        try {
            URL recurso = getClass().getResource("/" + pasta + "/" + arquivo);
            if (recurso == null) {
                Path caminhoLocal = Path.of("resources", pasta, arquivo);
                if (Files.exists(caminhoLocal)) {
                    recurso = caminhoLocal.toUri().toURL();
                }
            }
            if (recurso == null) {
                throw new IllegalStateException("Imagem nao encontrada: " + pasta + "/" + arquivo);
            }
            BufferedImage img = ImageIO.read(recurso);
            if (img == null) {
                throw new IOException("Imagem invalida: " + arquivo);
            }
            return img;
        } catch (IOException exception) {
            throw new IllegalStateException("Falha ao carregar " + pasta + "/" + arquivo, exception);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            int largura = getWidth();
            int altura = getHeight();
            if (largura <= 10 || altura <= 10) {
                return;
            }

            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Screen micro-shake sincronizado nos quadros de impacto fisico (quadros 4..8)
            int shakeX = 0;
            int shakeY = 0;
            if (estado != EstadoCombate.EXPLORANDO && quadroAnimacao >= 4 && quadroAnimacao <= 8) {
                shakeX = (quadroAnimacao % 2 == 0) ? 5 : -5;
                shakeY = (quadroAnimacao % 2 == 0) ? -2 : 2;
                g2.translate(shakeX, shakeY);
            }

            desenharCenarioFundo(g2, largura, altura);

            int chaoY = altura - 24;
            int tamHeroi = Math.min(118, Math.max(92, altura - 48));
            int tamBoss = Math.min(134, Math.max(104, altura - 34));

            int baseHeroiX = Math.max(38, (int) (largura * 0.14));
            int baseBossX = largura - tamBoss - Math.max(40, (int) (largura * 0.13));

            int heroiX = baseHeroiX;
            int heroiY = chaoY - tamHeroi + 6;
            int bossX = baseBossX;
            int bossY = chaoY - tamBoss + 6;

            float prog = Math.min(1.0f, quadroAnimacao / 12.0f);
            boolean impactoAtivo = quadroAnimacao >= 3;

            if (estado == EstadoCombate.HEROI_ATACANDO) {
                int alvoAtaqueX = baseBossX - tamHeroi + 24;
                float fatorInvestida = quadroAnimacao < 5 ? (quadroAnimacao / 5.0f) : 0.92f;
                heroiX = baseHeroiX + Math.round((alvoAtaqueX - baseHeroiX) * fatorInvestida);
                heroiY -= (quadroAnimacao < 6 ? 6 : 2);
                if (impactoAtivo) {
                    int sacudida = (quadroAnimacao < 10 && quadroAnimacao % 2 == 1) ? 10 : 18;
                    bossX += sacudida;
                }
            } else if (estado == EstadoCombate.MONSTRO_ATACANDO) {
                int alvoMonstroX = baseHeroiX + tamHeroi - 22;
                float fatorInvestida = quadroAnimacao < 5 ? (quadroAnimacao / 5.0f) : 0.92f;
                bossX = baseBossX - Math.round((baseBossX - alvoMonstroX) * fatorInvestida);
                if (impactoAtivo) {
                    int recuo = (quadroAnimacao < 10 && quadroAnimacao % 2 == 1) ? 10 : 16;
                    heroiX -= recuo;
                }
            } else if (estado == EstadoCombate.BOSS_DERROTADO) {
                if (quadroAnimacao < 8) {
                    heroiX = baseBossX - tamHeroi + 22;
                    bossX += (quadroAnimacao % 2 == 0 ? 14 : -6);
                } else {
                    heroiX = Math.max(baseHeroiX + 40, baseBossX - tamHeroi - 28);
                }
            }

            // Sombras pixeladas no chao da masmorra
            g2.setColor(new Color(0, 0, 0, 130));
            g2.fillOval(heroiX + tamHeroi / 6, chaoY - 8, (tamHeroi * 2) / 3, 13);
            if (estado == EstadoCombate.BOSS_DERROTADO && quadroAnimacao >= 8) {
                g2.fillOval(bossX - 6, chaoY - 12, tamBoss + 14, 15);
                // Aura dourada da vitoria sob o heroi
                g2.setColor(new Color(238, 198, 92, 105));
                g2.fillOval(heroiX + 4, chaoY - 12, tamHeroi - 8, 18);
                g2.setColor(OURO);
                g2.drawOval(heroiX + 4, chaoY - 12, tamHeroi - 8, 18);
            } else {
                g2.fillOval(bossX + tamBoss / 6, chaoY - 9, (tamBoss * 2) / 3, 14);
            }

            BufferedImage imgBoss = spritesBoss[indiceMasmorra % 3];
            BufferedImage imgHeroi = spritesHeroi.getOrDefault(retratoHeroi, spritesHeroi.get("aprendiz"));

            // Desenha o Boss conforme o estado
            if (estado == EstadoCombate.BOSS_DERROTADO && quadroAnimacao >= 8) {
                desenharBossDerrotado(g2, imgBoss, bossX, chaoY, tamBoss);
            } else {
                BufferedImage bossRender = imgBoss;
                if ((estado == EstadoCombate.HEROI_ATACANDO && impactoAtivo)
                        || (estado == EstadoCombate.BOSS_DERROTADO && quadroAnimacao < 8)) {
                    float forca = quadroAnimacao < 8 ? 0.56f : 0.34f;
                    bossRender = criarSpriteTingido(imgBoss, new Color(255, 76, 62), forca);
                }
                g2.drawImage(bossRender, bossX, bossY, tamBoss, tamBoss, null);
            }

            // Desenha o Heroi (olhando sempre para a direita rumo ao monstro!)
            BufferedImage heroiRender = imgHeroi;
            if (estado == EstadoCombate.MONSTRO_ATACANDO && impactoAtivo) {
                float forca = quadroAnimacao < 8 ? 0.56f : 0.34f;
                heroiRender = criarSpriteTingido(imgHeroi, new Color(255, 65, 65), forca);
            }
            boolean espelharParaDireita = !"aprendiz".equals(retratoHeroi) && !"bardo".equals(retratoHeroi);
            if (espelharParaDireita) {
                g2.drawImage(heroiRender, heroiX + tamHeroi, heroiY, -tamHeroi, tamHeroi, null);
            } else {
                g2.drawImage(heroiRender, heroiX, heroiY, tamHeroi, tamHeroi, null);
            }

            // Efeitos visuais pixel-art corpo-a-corpo / magia de impacto / vitoria
            if (estado == EstadoCombate.HEROI_ATACANDO && quadroAnimacao >= 2) {
                desenharGolpeClasse(g2, heroiX + tamHeroi - 10, heroiY + tamHeroi / 2,
                        bossX + tamBoss / 2, bossY + tamBoss / 2, prog);
                desenharTextoFlutuante(g2, textoImpacto, bossX + tamBoss / 2, bossY + 12, new Color(255, 222, 98));
            } else if (estado == EstadoCombate.MONSTRO_ATACANDO && quadroAnimacao >= 2) {
                desenharGolpeMonstro(g2, bossX + 10, bossY + tamBoss / 2,
                        heroiX + tamHeroi / 2, heroiY + tamHeroi / 2);
                desenharTextoFlutuante(g2, textoImpacto, heroiX + tamHeroi / 2, heroiY + 12, VERMELHO_CLARO);
            } else if (estado == EstadoCombate.BOSS_DERROTADO) {
                if (quadroAnimacao < 8) {
                    desenharGolpeClasse(g2, heroiX + tamHeroi - 10, heroiY + tamHeroi / 2,
                            bossX + tamBoss / 2, bossY + tamBoss / 2, 1.0f);
                } else {
                    desenharParticulasVitoria(g2, heroiX, heroiY, tamHeroi);
                }
            }

            desenharHudTopo(g2, largura);
            desenharFaixaRodape(g2, largura, altura);
        } finally {
            g2.dispose();
        }
    }

    private void desenharCenarioFundo(Graphics2D g2, int largura, int altura) {
        BufferedImage cenario = cenariosMasmorra[indiceMasmorra % 3];
        if (cenario != null) {
            int imgW = cenario.getWidth();
            int imgH = cenario.getHeight();
            // Enquadra os ~72% inferiores do cenario 16:9 para preservar os arcos/tochas/trono e o piso de batalha
            int recorteH = Math.min(imgH, Math.max(1, (int) (imgW * ((double) altura / largura) * 1.18)));
            int srcY = Math.max(0, imgH - recorteH);
            g2.drawImage(cenario, 0, 0, largura, altura, 0, srcY, imgW, imgH, null);
        }
        // Vinheta sutil no topo e na base para legibilidade cristalina do HUD
        g2.setPaint(new GradientPaint(0, 0, new Color(10, 9, 8, 155), 0, 42, new Color(10, 9, 8, 0)));
        g2.fillRect(0, 0, largura, 42);
        g2.setPaint(new GradientPaint(0, altura - 34, new Color(10, 9, 8, 0), 0, altura, new Color(10, 9, 8, 175)));
        g2.fillRect(0, altura - 34, largura, 34);
    }

    private void desenharBossDerrotado(Graphics2D g2, BufferedImage imgBoss, int bossX, int chaoY, int tamBoss) {
        BufferedImage bossCaido = criarSpriteTingido(imgBoss, new Color(75, 52, 58), 0.36f);
        Graphics2D gRot = (Graphics2D) g2.create();
        try {
            gRot.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.90f));
            int cx = bossX + tamBoss / 2 + 6;
            int cy = chaoY - tamBoss / 3 - 4;
            AffineTransform old = gRot.getTransform();
            gRot.translate(cx, cy);
            gRot.rotate(Math.toRadians(80));
            gRot.drawImage(bossCaido, -tamBoss / 2, -tamBoss / 2, tamBoss, tamBoss, null);
            gRot.setTransform(old);
        } finally {
            gRot.dispose();
        }
        // Fumaca/brasas pixeladas subindo do boss caido
        g2.setColor(new Color(210, 195, 175, 155));
        g2.fillRect(bossX + tamBoss / 3, chaoY - 40, 6, 6);
        g2.fillRect(bossX + tamBoss / 2 + 10, chaoY - 48, 5, 5);
        g2.fillRect(bossX + tamBoss / 2 - 12, chaoY - 54, 5, 5);
        desenharTextoFlutuante(g2, "DERROTADO!", bossX + tamBoss / 2, chaoY - 66, VERDE_BORDA);
    }

    private void desenharGolpeClasse(Graphics2D g2, int x1, int y1, int x2, int y2, float prog) {
        Color corPrincipal;
        Color corBrilho;
        switch (classeArquivo) {
            case "bardo" -> {
                corPrincipal = new Color(82, 228, 152);
                corBrilho = new Color(255, 232, 132);
            }
            case "paladino" -> {
                corPrincipal = new Color(255, 214, 92);
                corBrilho = new Color(255, 250, 210);
            }
            case "guerreiro" -> {
                corPrincipal = new Color(255, 112, 52);
                corBrilho = new Color(255, 230, 140);
            }
            case "warlock" -> {
                corPrincipal = new Color(186, 85, 255);
                corBrilho = new Color(242, 190, 255);
            }
            case "sorcerer" -> {
                corPrincipal = new Color(64, 220, 255);
                corBrilho = new Color(220, 252, 255);
            }
            default -> {
                corPrincipal = new Color(235, 182, 78);
                corBrilho = new Color(255, 244, 196);
            }
        }

        Graphics2D fx = (Graphics2D) g2.create();
        try {
            // Arco curvo de golpe corpo-a-corpo / explosao arcana diretamente no Boss
            fx.setColor(new Color(corPrincipal.getRed(), corPrincipal.getGreen(), corPrincipal.getBlue(), 185));
            fx.setStroke(new BasicStroke(7f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
            fx.drawArc(x2 - 44, y2 - 38, 72, 76, -55, 125);

            fx.setColor(corPrincipal);
            fx.setStroke(new BasicStroke(6f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
            fx.drawLine(x2 - 28, y2 - 26, x2 + 26, y2 + 24);
            fx.drawLine(x2 - 22, y2 + 24, x2 + 26, y2 - 24);

            fx.setColor(corBrilho);
            fx.setStroke(new BasicStroke(2.5f));
            fx.drawArc(x2 - 42, y2 - 36, 68, 72, -50, 115);
            fx.drawLine(x2 - 24, y2 - 22, x2 + 22, y2 + 20);
            fx.drawLine(x2 - 18, y2 + 20, x2 + 22, y2 - 20);

            int raio = (int) (18 + prog * 14);
            int[][] offsets = {{-raio, -14}, {raio, -18}, {-16, raio}, {raio - 4, 16}, {0, -raio - 4}, {12, -8}};
            for (int i = 0; i < offsets.length; i++) {
                fx.setColor(i % 2 == 0 ? corBrilho : corPrincipal);
                fx.fillRect(x2 + offsets[i][0], y2 + offsets[i][1], 6, 6);
            }
        } finally {
            fx.dispose();
        }
    }

    private void desenharGolpeMonstro(Graphics2D g2, int xBoss, int yBoss, int xHeroi, int yHeroi) {
        Graphics2D fx = (Graphics2D) g2.create();
        try {
            Color garra = new Color(255, 165, 130);

            // Tres rasgos de garra sombria corpo-a-corpo sobre o heroi
            for (int d = -12; d <= 12; d += 12) {
                fx.setColor(new Color(198, 26, 36));
                fx.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
                fx.drawLine(xHeroi + 26, yHeroi - 26 + d, xHeroi - 24, yHeroi + 22 + d);

                fx.setColor(garra);
                fx.setStroke(new BasicStroke(2f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
                fx.drawLine(xHeroi + 24, yHeroi - 24 + d, xHeroi - 22, yHeroi + 20 + d);
            }

            int[][] sparks = {{-22, -16}, {18, -22}, {-26, 12}, {16, 18}};
            for (int[] sp : sparks) {
                fx.setColor(VERMELHO_CLARO);
                fx.fillRect(xHeroi + sp[0], yHeroi + sp[1], 6, 6);
            }
        } finally {
            fx.dispose();
        }
    }

    private void desenharParticulasVitoria(Graphics2D g2, int heroiX, int heroiY, int tamHeroi) {
        int[][] brilhos = {{-8, 18}, {tamHeroi + 2, 24}, {10, -4}, {tamHeroi - 14, 6}, {-4, tamHeroi / 2}};
        for (int i = 0; i < brilhos.length; i++) {
            g2.setColor(i % 2 == 0 ? new Color(255, 238, 152) : OURO);
            g2.fillRect(heroiX + brilhos[i][0], heroiY + brilhos[i][1], 5, 5);
        }
    }

    private void desenharTextoFlutuante(Graphics2D g2, String texto, int centroX, int y, Color cor) {
        if (texto == null || texto.isBlank()) {
            return;
        }
        g2.setFont(new Font(Font.SERIF, Font.BOLD, 14));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(texto) + 14;
        int h = fm.getHeight() + 4;
        int x = Math.max(8, Math.min(getWidth() - w - 8, centroX - w / 2));
        int boxY = Math.max(34, y - h / 2);

        g2.setColor(new Color(18, 15, 14, 220));
        g2.fillRect(x, boxY, w, h);
        g2.setColor(cor);
        g2.drawRect(x, boxY, w, h);
        g2.drawString(texto, x + 7, boxY + fm.getAscent() + 2);
    }

    private void desenharHudTopo(Graphics2D g2, int largura) {
        // Placa do Heroi (esquerda)
        String rotuloHeroi = nomeHeroi + "  •  " + nomeOrdem + " (Niv. " + nivelHeroi + ")";
        g2.setFont(new Font(Font.SERIF, Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int wHeroi = fm.stringWidth(rotuloHeroi) + 18;
        g2.setColor(FUNDO_HUD);
        g2.fillRect(10, 8, wHeroi, 24);
        g2.setColor(OURO);
        g2.drawRect(10, 8, wHeroi, 24);
        g2.setColor(TEXTO);
        g2.drawString(rotuloHeroi, 19, 24);

        // Placa + Barra de HP do Boss (direita)
        String nomeBoss = NOMES_BOSS[indiceMasmorra % NOMES_BOSS.length];
        String txtHp = hpRestante == 0 ? "DERROTADO (0/" + hpTotal + ")" : "HP " + hpRestante + "/" + hpTotal;
        String rotuloBoss = nomeBoss + "  [" + txtHp + "]";
        int wTextoBoss = fm.stringWidth(rotuloBoss);
        int wCaixaBoss = Math.max(190, wTextoBoss + 20);
        int xBossHud = largura - wCaixaBoss - 10;

        g2.setColor(FUNDO_HUD);
        g2.fillRect(xBossHud, 8, wCaixaBoss, 32);
        g2.setColor(hpRestante == 0 ? VERDE_BORDA : VERMELHO_CLARO);
        g2.drawRect(xBossHud, 8, wCaixaBoss, 32);

        g2.setColor(hpRestante == 0 ? VERDE_BORDA : TEXTO);
        g2.drawString(rotuloBoss, xBossHud + 10, 22);

        // Barra de vida do Boss
        int barraX = xBossHud + 10;
        int barraY = 27;
        int barraW = wCaixaBoss - 20;
        int barraH = 8;
        g2.setColor(new Color(45, 22, 22));
        g2.fillRect(barraX, barraY, barraW, barraH);
        int preenchido = (int) Math.round(barraW * (hpRestante / (double) hpTotal));
        if (preenchido > 0) {
            g2.setColor(VERMELHO_HP);
            g2.fillRect(barraX, barraY, preenchido, barraH);
        }
        g2.setColor(OURO);
        g2.drawRect(barraX, barraY, barraW, barraH);
    }

    private void desenharFaixaRodape(Graphics2D g2, int largura, int altura) {
        String legenda;
        Color corBorda;
        Color corTexto;
        switch (estado) {
            case HEROI_ATACANDO -> {
                legenda = "ATAQUE CERTEIRO! " + nomeHeroi + " atingiu " + NOMES_BOSS[indiceMasmorra % 3] + "!";
                corBorda = VERDE_BORDA;
                corTexto = VERDE_BORDA;
            }
            case MONSTRO_ATACANDO -> {
                legenda = "CONTRA-ATAQUE! " + NOMES_BOSS[indiceMasmorra % 3] + " golpeou " + nomeHeroi + "!";
                corBorda = VERMELHO_CLARO;
                corTexto = VERMELHO_CLARO;
            }
            case BOSS_DERROTADO -> {
                legenda = "★ CHEFE DERROTADO! " + nomeMasmorra.toUpperCase() + " CONCLUIDA! (Clique para rever o Golpe Final) ★";
                corBorda = VERDE_BORDA;
                corTexto = OURO;
            }
            default -> {
                legenda = nomeMasmorra + "  •  Acerte o desafio abaixo para golpear " + NOMES_BOSS[indiceMasmorra % 3] + "!";
                corBorda = new Color(135, 112, 66);
                corTexto = TEXTO;
            }
        }

        g2.setFont(new Font(Font.SERIF, Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int w = Math.min(largura - 24, fm.stringWidth(legenda) + 24);
        int x = (largura - w) / 2;
        int y = altura - 25;

        g2.setColor(new Color(22, 19, 17, 222));
        g2.fillRect(x, y, w, 20);
        g2.setColor(corBorda);
        g2.drawRect(x, y, w, 20);
        g2.setColor(corTexto);
        int tx = x + Math.max(8, (w - fm.stringWidth(legenda)) / 2);
        g2.drawString(legenda, tx, y + 14);
    }

    private static BufferedImage criarSpriteTingido(BufferedImage origem, Color cor, float intensidade) {
        if (origem == null) {
            return null;
        }
        int w = origem.getWidth();
        int h = origem.getHeight();
        BufferedImage copia = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int tr = cor.getRed();
        int tg = cor.getGreen();
        int tb = cor.getBlue();
        float inv = 1.0f - intensidade;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = origem.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) {
                    continue;
                }
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;
                int nr = Math.min(255, Math.round(r * inv + tr * intensidade));
                int ng = Math.min(255, Math.round(g * inv + tg * intensidade));
                int nb = Math.min(255, Math.round(b * inv + tb * intensidade));
                copia.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
        return copia;
    }
}
