package codequest.interfacegrafica;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

public final class PainelCutsceneGolpeFinal extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final Color OURO = new Color(218, 182, 98);
    private static final Color TEXTO = new Color(246, 238, 218);
    private static final Color BOTAO_VINHO = new Color(112, 46, 44);

    private static final String[] NOMES_BOSS = {
        "Guardiao Esqueleto",
        "Golem Arcano",
        "Soberano Abissal"
    };

    private transient final Map<String, BufferedImage> cacheCenas = new HashMap<>();
    private final JButton botaoContinuar = new JButton("Continuar Jornada ->");

    private String classeArquivo = "guerreiro";
    private String nomeOrdem = "Guerreiro";
    private String nomeHeroi = "Heroi";
    private String nomeMasmorra = "Cripta dos Iniciados";
    private int indiceBoss;
    private int quadroAnimacao;
    private long instanteAberturaMs;
    private transient Runnable acaoAoFechar;
    private transient Timer timerAnimacao;

    public PainelCutsceneGolpeFinal() {
        super(new BorderLayout());
        setName("cutsceneGolpeFinal");
        setOpaque(false);
        setVisible(false);

        JPanel barraInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 28, 14));
        barraInferior.setOpaque(false);

        botaoContinuar.setName("fecharGolpeFinal");
        botaoContinuar.setFont(new Font(Font.SERIF, Font.BOLD, 16));
        botaoContinuar.setBackground(BOTAO_VINHO);
        botaoContinuar.setForeground(TEXTO);
        botaoContinuar.setFocusPainted(false);
        botaoContinuar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botaoContinuar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO, 2),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        botaoContinuar.addActionListener(event -> fecharCutscene());
        barraInferior.add(botaoContinuar);
        add(barraInferior, BorderLayout.SOUTH);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (System.currentTimeMillis() - instanteAberturaMs >= 450) {
                    fecharCutscene();
                }
            }
        });

        configurarAtalhosTeclado();
    }

    private void configurarAtalhosTeclado() {
        String chaveAcao = "fecharCutsceneGolpeFinal";
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), chaveAcao);
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), chaveAcao);
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), chaveAcao);
        getActionMap().put(chaveAcao, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent event) {
                if (isVisible()) {
                    fecharCutscene();
                }
            }
        });
    }

    public void exibir(
            String classeArquivo,
            String nomeOrdem,
            String nomeHeroi,
            int indiceMasmorra,
            String nomeMasmorra,
            boolean ehCutsceneFinalJogo,
            Runnable aoFechar) {
        pararAnimacao();
        this.classeArquivo = classeArquivo == null ? "aprendiz" : classeArquivo;
        this.nomeOrdem = nomeOrdem == null ? "Aventureiro" : nomeOrdem;
        this.nomeHeroi = (nomeHeroi == null || nomeHeroi.isBlank()) ? "Aventureiro" : nomeHeroi;
        this.indiceBoss = Math.max(0, indiceMasmorra) % 3;
        this.nomeMasmorra = nomeMasmorra == null ? "Masmorra" : nomeMasmorra;
        this.acaoAoFechar = aoFechar;
        this.quadroAnimacao = 0;
        this.instanteAberturaMs = System.currentTimeMillis();

        botaoContinuar.setText(ehCutsceneFinalJogo
                ? "Ver Consagracao Final ->"
                : "Continuar Jornada ->");
        botaoContinuar.revalidate();

        setVisible(true);
        revalidate();
        repaint();

        timerAnimacao = new Timer(32, event -> {
            quadroAnimacao++;
            if (quadroAnimacao >= 20) {
                quadroAnimacao = 20;
                ((Timer) event.getSource()).stop();
            }
            repaint();
        });
        timerAnimacao.start();
    }

    void concluirAnimacao() {
        pararAnimacao();
        this.quadroAnimacao = 20;
        repaint();
    }

    public void fecharCutscene() {
        if (!isVisible()) {
            return;
        }
        pararAnimacao();
        setVisible(false);
        Runnable callback = this.acaoAoFechar;
        this.acaoAoFechar = null;
        if (callback != null) {
            callback.run();
        }
    }

    public void encerrar() {
        pararAnimacao();
        this.acaoAoFechar = null;
        setVisible(false);
    }

    private void pararAnimacao() {
        if (timerAnimacao != null && timerAnimacao.isRunning()) {
            timerAnimacao.stop();
        }
    }

    private BufferedImage obterCenaFinalizacao() {
        String chave = classeArquivo + "_boss" + (indiceBoss + 1);
        if (cacheCenas.containsKey(chave)) {
            return cacheCenas.get(chave);
        }
        String nomeArquivo = chave + ".png";
        try {
            URL recurso = getClass().getResource("/finalizacoes/" + nomeArquivo);
            if (recurso == null) {
                Path caminhoLocal = Path.of("resources", "finalizacoes", nomeArquivo);
                if (Files.exists(caminhoLocal)) {
                    recurso = caminhoLocal.toUri().toURL();
                }
            }
            if (recurso != null) {
                BufferedImage img = ImageIO.read(recurso);
                if (img != null) {
                    cacheCenas.put(chave, img);
                    return img;
                }
            }
        } catch (IOException ignored) {
            // Fallback para a arte _action da classe caso necessario
        }
        try {
            Path fallbackLocal = Path.of("resources", "avatares", classeArquivo + "_action.png");
            URL recursoFallback = getClass().getResource("/avatares/" + classeArquivo + "_action.png");
            if (recursoFallback == null && Files.exists(fallbackLocal)) {
                recursoFallback = fallbackLocal.toUri().toURL();
            }
            if (recursoFallback != null) {
                BufferedImage img = ImageIO.read(recursoFallback);
                cacheCenas.put(chave, img);
                return img;
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private Color corTemaClasse() {
        return switch (classeArquivo) {
            case "bardo" -> new Color(82, 228, 152);
            case "paladino" -> new Color(255, 218, 96);
            case "guerreiro" -> new Color(255, 108, 52);
            case "warlock" -> new Color(192, 88, 255);
            case "sorcerer" -> new Color(64, 222, 255);
            default -> new Color(242, 188, 78);
        };
    }

    public static String nomeGolpeClassico(String classeArquivo) {
        return switch (classeArquivo) {
            case "bardo" -> "SINFONIA DOURADA DA RUINA!";
            case "paladino" -> "JULGAMENTO SAGRADO DA LUZ DOURADA!";
            case "guerreiro" -> "FENDA IMORTAL DA LAMINA RUNICA!";
            case "warlock" -> "PACTO ABISSAL DO CAOS ETERNO!";
            case "sorcerer" -> "TEMPESTADE ARCANA CELESTIAL!";
            default -> "VORTICE ESTELAR DO DESBRAVADOR!";
        };
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            int largura = getWidth();
            int altura = getHeight();
            if (largura <= 20 || altura <= 20) {
                return;
            }

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Fundo escuro cinematografico estilo anime
            g2.setColor(new Color(8, 7, 11, 238));
            g2.fillRect(0, 0, largura, altura);

            Color corClasse = corTemaClasse();
            desenharLinhasVelocidadeAnime(g2, largura, altura, corClasse);

            // Calculo da moldura 16:9 centralizada com leve zoom-punch de impacto nos primeiros quadros
            int maxImgW = Math.min(1020, largura - 84);
            int maxImgH = altura - 185;
            int imgW = maxImgW;
            int imgH = (imgW * 9) / 16;
            if (imgH > maxImgH) {
                imgH = maxImgH;
                imgW = (imgH * 16) / 9;
            }

            float zoom = quadroAnimacao < 6 ? (1.045f - (quadroAnimacao / 6.0f) * 0.045f) : 1.0f;
            int drawW = Math.round(imgW * zoom);
            int drawH = Math.round(imgH * zoom);
            int imgX = (largura - drawW) / 2;
            int imgY = Math.max(66, (altura - drawH) / 2 - 14);

            // Brilho externo da Ordem ao redor da cena anime
            g2.setColor(new Color(corClasse.getRed(), corClasse.getGreen(), corClasse.getBlue(), 85));
            g2.setStroke(new BasicStroke(8f));
            g2.drawRect(imgX - 4, imgY - 4, drawW + 8, drawH + 8);

            BufferedImage cena = obterCenaFinalizacao();
            if (cena != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g2.drawImage(cena, imgX, imgY, drawW, drawH, null);
            }

            // Vinheta inferior dentro da arte para destacar o banner diagonal de golpe estilo anime
            g2.setPaint(new GradientPaint(0, imgY + drawH - 115, new Color(8, 6, 10, 0),
                    0, imgY + drawH, new Color(8, 6, 10, 215)));
            g2.fillRect(imgX, imgY + drawH - 115, drawW, 115);

            // Moldura dupla dourada + cor da classe
            g2.setColor(corClasse);
            g2.setStroke(new BasicStroke(3f));
            g2.drawRect(imgX - 2, imgY - 2, drawW + 4, drawH + 4);
            g2.setColor(OURO);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(imgX + 2, imgY + 2, drawW - 4, drawH - 4);

            desenharCabecalhoTopo(g2, largura, imgY, corClasse);
            desenharBannerDiagonalGolpe(g2, imgX, imgY + drawH, drawW, corClasse);

            // Flash branco-dourado de impacto nos primeiros quadros (efeito anime!)
            if (quadroAnimacao < 5) {
                int alphaFlash = Math.max(0, 175 - quadroAnimacao * 40);
                g2.setColor(new Color(255, 248, 220, alphaFlash));
                g2.fillRect(0, 0, largura, altura);
            }
        } finally {
            g2.dispose();
        }
    }

    private void desenharLinhasVelocidadeAnime(Graphics2D g2, int largura, int altura, Color corClasse) {
        int cx = largura / 2;
        int cy = altura / 2 - 12;
        double raioMax = Math.hypot(largura, altura);
        for (int i = 0; i < 36; i++) {
            double angulo = (i * Math.PI * 2.0 / 36.0) + (quadroAnimacao * 0.008);
            double abertura = (i % 3 == 0) ? 0.028 : 0.014;
            int x1 = cx + (int) (Math.cos(angulo - abertura) * raioMax);
            int y1 = cy + (int) (Math.sin(angulo - abertura) * raioMax);
            int x2 = cx + (int) (Math.cos(angulo + abertura) * raioMax);
            int y2 = cy + (int) (Math.sin(angulo + abertura) * raioMax);

            int alpha = (i % 2 == 0) ? 38 : 20;
            Color c = (i % 3 == 0) ? OURO : corClasse;
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
            Polygon raio = new Polygon(new int[] {cx, x1, x2}, new int[] {cy, y1, y2}, 3);
            g2.fillPolygon(raio);
        }
    }

    private void desenharCabecalhoTopo(Graphics2D g2, int largura, int imgY, Color corClasse) {
        String titulo = "★ GOLPE FINAL SUPREMO  •  CHEFE DERROTADO! ★";
        g2.setFont(new Font(Font.SERIF, Font.BOLD, 20));
        FontMetrics fmT = g2.getFontMetrics();
        int tx = (largura - fmT.stringWidth(titulo)) / 2;
        int ty = Math.max(28, imgY - 30);
        g2.setColor(OURO);
        g2.drawString(titulo, tx, ty);

        String sub = nomeMasmorra.toUpperCase() + "  •  " + NOMES_BOSS[indiceBoss].toUpperCase() + " ANIQUILADO";
        g2.setFont(new Font(Font.SERIF, Font.BOLD, 13));
        FontMetrics fmS = g2.getFontMetrics();
        int sx = (largura - fmS.stringWidth(sub)) / 2;
        g2.setColor(corClasse);
        g2.drawString(sub, sx, ty + 19);
    }

    private void desenharBannerDiagonalGolpe(Graphics2D g2, int imgX, int baseImgY, int drawW, Color corClasse) {
        int bannerW = Math.min(drawW - 24, 680);
        int bannerH = 74;
        int bx = imgX + 14;
        int by = baseImgY - bannerH - 12;

        // Poligono recortado em diagonal estilo cut-in de anime / JRPG
        Polygon placa = new Polygon(
                new int[] {bx, bx + bannerW, bx + bannerW - 26, bx},
                new int[] {by, by, by + bannerH, by + bannerH},
                4);

        g2.setColor(new Color(18, 15, 18, 232));
        g2.fillPolygon(placa);
        g2.setColor(corClasse);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawPolygon(placa);

        // Barra lateral intensa na cor da Ordem
        g2.fillRect(bx, by, 7, bannerH);

        g2.setFont(new Font(Font.SERIF, Font.BOLD, 12));
        g2.setColor(corClasse);
        g2.drawString("GOLPE CLASSICO DA ORDEM DE " + nomeOrdem.toUpperCase(), bx + 18, by + 20);

        String golpe = nomeGolpeClassico(classeArquivo);
        g2.setFont(new Font(Font.SERIF, Font.BOLD, 22));
        g2.setColor(OURO);
        g2.drawString(golpe, bx + 18, by + 46);

        String sub = nomeHeroi + " aplicou o golpe definitivo e derrotou " + NOMES_BOSS[indiceBoss] + "!";
        g2.setFont(new Font(Font.SERIF, Font.ITALIC, 14));
        g2.setColor(TEXTO);
        g2.drawString(sub, bx + 18, by + 65);

        // Dica discreta abaixo da arte
        String dica = "Clique na tela ou pressione [Enter / Espaco] para avancar";
        g2.setFont(new Font(Font.SERIF, Font.PLAIN, 13));
        g2.setColor(new Color(210, 198, 174));
        g2.drawString(dica, imgX + 8, baseImgY + 26);
    }
}
