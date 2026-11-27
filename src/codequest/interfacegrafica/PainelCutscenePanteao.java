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
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

public final class PainelCutscenePanteao extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final Color OURO_CLARO = new Color(255, 226, 132);
    private static final Color OURO = new Color(218, 182, 98);
    private static final Color TEXTO = new Color(246, 238, 218);
    private static final Color VERDE_BORDA = new Color(104, 214, 150);
    private static final Color BOTAO_REAL = new Color(98, 42, 42);

    private transient BufferedImage imagemPanteao;
    private final JButton botaoFechar = new JButton("Voltar ao Salao Lendario ->");

    private String nomeHeroi = "Aventureiro";
    private int tick;
    private transient Runnable aoFechar;
    private transient Timer timerPanteao;

    public PainelCutscenePanteao() {
        super(new BorderLayout());
        setName("cutscenePanteao");
        setOpaque(false);
        setVisible(false);

        JPanel barraSul = new JPanel(new FlowLayout(FlowLayout.RIGHT, 28, 10));
        barraSul.setOpaque(false);

        botaoFechar.setName("fecharPanteao");
        botaoFechar.setFont(new Font(Font.SERIF, Font.BOLD, 15));
        botaoFechar.setBackground(BOTAO_REAL);
        botaoFechar.setForeground(OURO_CLARO);
        botaoFechar.setFocusPainted(false);
        botaoFechar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botaoFechar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO_CLARO, 2),
                BorderFactory.createEmptyBorder(7, 20, 7, 20)));
        botaoFechar.addActionListener(event -> fechar());
        barraSul.add(botaoFechar);
        add(barraSul, BorderLayout.SOUTH);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fecharPanteaoKey");
        getActionMap().put("fecharPanteaoKey", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent event) {
                if (isVisible()) {
                    fechar();
                }
            }
        });
    }

    public void exibir(String nomeHeroi, Runnable aoFechar) {
        pararTimer();
        this.nomeHeroi = (nomeHeroi == null || nomeHeroi.isBlank()) ? "Grande Mestre" : nomeHeroi;
        this.aoFechar = aoFechar;
        this.tick = 0;

        setVisible(true);
        revalidate();
        repaint();

        timerPanteao = new Timer(35, event -> {
            tick++;
            repaint();
        });
        timerPanteao.start();
    }

    void avancarCreditosParaCaptura() {
        this.tick = 45;
        repaint();
    }

    public void fechar() {
        if (!isVisible()) {
            return;
        }
        pararTimer();
        setVisible(false);
        Runnable cb = this.aoFechar;
        this.aoFechar = null;
        if (cb != null) {
            cb.run();
        }
    }

    public void encerrar() {
        pararTimer();
        this.aoFechar = null;
        setVisible(false);
    }

    private void pararTimer() {
        if (timerPanteao != null && timerPanteao.isRunning()) {
            timerPanteao.stop();
        }
    }

    private BufferedImage carregarImagemPanteao() {
        if (imagemPanteao != null) {
            return imagemPanteao;
        }
        try {
            URL recurso = getClass().getResource("/ascensao/panteao_seis_ordens.png");
            if (recurso == null) {
                Path local = Path.of("resources", "ascensao", "panteao_seis_ordens.png");
                if (Files.exists(local)) {
                    recurso = local.toUri().toURL();
                }
            }
            if (recurso != null) {
                imagemPanteao = ImageIO.read(recurso);
            }
        } catch (IOException ignored) {
        }
        return imagemPanteao;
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

            // Fundo real dourado-obsidiana
            g2.setPaint(new GradientPaint(0, 0, new Color(14, 11, 18, 246), 0, altura, new Color(22, 16, 12, 248)));
            g2.fillRect(0, 0, largura, altura);

            // Raios solares imperiais girando suavemente ao fundo
            int cx = largura / 2;
            int cy = altura / 3;
            double rMax = Math.hypot(largura, altura);
            for (int i = 0; i < 32; i++) {
                double ang = (i * Math.PI * 2.0 / 32.0) + tick * 0.005;
                double ab = 0.026;
                int x1 = cx + (int) (Math.cos(ang - ab) * rMax);
                int y1 = cy + (int) (Math.sin(ang - ab) * rMax);
                int x2 = cx + (int) (Math.cos(ang + ab) * rMax);
                int y2 = cy + (int) (Math.sin(ang + ab) * rMax);
                g2.setColor(new Color(235, 195, 92, (i % 2 == 0) ? 26 : 14));
                g2.fillPolygon(new Polygon(new int[] {cx, x1, x2}, new int[] {cy, y1, y2}, 3));
            }

            // Cabecalho da Surpresa Secreta 6/6
            String coroa = "★ FINAL SECRETO VERDADEIRO (6/6 ORDENS)  •  O PANTEAO DA ACADEMIA ★";
            g2.setFont(new Font(Font.SERIF, Font.BOLD, 22));
            FontMetrics fmT = g2.getFontMetrics();
            g2.setColor(OURO_CLARO);
            g2.drawString(coroa, (largura - fmT.stringWidth(coroa)) / 2, 32);

            String sub = "Honra Eterna a " + nomeHeroi + " — Grao-Mestre Supremo de Todas as Seis Ordens do CodeQuest!";
            g2.setFont(new Font(Font.SERIF, Font.ITALIC, 15));
            FontMetrics fmS = g2.getFontMetrics();
            g2.setColor(VERDE_BORDA);
            g2.drawString(sub, (largura - fmS.stringWidth(sub)) / 2, 53);

            // Cena 16:9 dos 6 Herois Unidos na metade superior/central
            int creditosH = Math.max(155, Math.min(205, altura / 4));
            int maxImgH = altura - creditosH - 135;
            int maxImgW = Math.min(980, largura - 84);
            int imgW = maxImgW;
            int imgH = (imgW * 9) / 16;
            if (imgH > maxImgH) {
                imgH = Math.max(180, maxImgH);
                imgW = (imgH * 16) / 9;
            }
            int imgX = (largura - imgW) / 2;
            int imgY = 64;

            // Aura dourada pulsante
            int pulso = 70 + (int) (45 * Math.sin(tick * 0.10));
            g2.setColor(new Color(255, 215, 96, pulso));
            g2.setStroke(new BasicStroke(9f));
            g2.drawRect(imgX - 4, imgY - 4, imgW + 8, imgH + 8);

            BufferedImage arte = carregarImagemPanteao();
            if (arte != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g2.drawImage(arte, imgX, imgY, imgW, imgH, null);
            }

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(OURO_CLARO);
            g2.setStroke(new BasicStroke(3f));
            g2.drawRect(imgX - 2, imgY - 2, imgW + 4, imgH + 4);
            g2.setColor(VERDE_BORDA);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRect(imgX + 2, imgY + 2, imgW - 4, imgH - 4);

            // Faixa com os 6 selos dourados das Ordens Dominadas
            String selos = "[★ Aventureiro]   [★ Bardo]   [★ Paladino]   [★ Guerreiro]   [★ Bruxo]   [★ Feiticeiro]";
            g2.setFont(new Font(Font.SERIF, Font.BOLD, 13));
            FontMetrics fmSelos = g2.getFontMetrics();
            int seloY = imgY + imgH + 20;
            g2.setColor(OURO_CLARO);
            g2.drawString(selos, (largura - fmSelos.stringWidth(selos)) / 2, seloY);

            // Caixa de Creditos Finais estilo RPG Classico com rolagem suave continua!
            int credW = Math.min(860, largura - 96);
            int credX = (largura - credW) / 2;
            int credY = seloY + 10;
            desenharPergaminhoCreditos(g2, credX, credY, credW, creditosH);

            // Chuva festiva de particulas de luz dourada pela tela inteira
            for (int p = 0; p < 34; p++) {
                int semente = (p + 1) * 149;
                int px = (semente * 43 + (int) (Math.sin(tick * 0.05 + p) * 24)) % Math.max(1, largura);
                if (px < 0) {
                    px += largura;
                }
                int py = (tick * (2 + (p % 3)) + semente * 17) % Math.max(1, altura);
                int tam = (p % 3 == 0) ? 5 : 4;
                g2.setColor(p % 2 == 0 ? new Color(255, 236, 145, 200) : new Color(115, 232, 175, 185));
                g2.fillRect(px, py, tam, tam);
            }

            // Flash real dourado nos primeiros 5 quadros
            if (tick < 5) {
                g2.setColor(new Color(255, 246, 205, Math.max(0, 175 - tick * 38)));
                g2.fillRect(0, 0, largura, altura);
            }
        } finally {
            g2.dispose();
        }
    }

    private void desenharPergaminhoCreditos(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(new Color(22, 19, 17, 232));
        g2.fillRect(x, y, w, h);
        g2.setColor(OURO);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(x, y, w, h);

        String[][] linhas = {
            {"OURO", "CODEQUEST — CRONICAS DA ACADEMIA"},
            {"TEXTO", "Grao-Mestre Consagrado: " + nomeHeroi + " (6/6 Ordens no Nivel Maximo)"},
            {"VAZIO", ""},
            {"OURO", "CRIACAO, ARQUITETURA E DESENVOLVIMENTO"},
            {"VERDE", "Patrick Brando  •  Michael S. Boff"},
            {"VAZIO", ""},
            {"OURO", "ORIENTACAO ACADEMICA"},
            {"VERDE", "Prof. Jason Santos"},
            {"TEXTO", "Centro Universitario FTEC — Caxias do Sul / RS  •  Programacao Orientada a Objetos (Grau B)"},
            {"VAZIO", ""},
            {"OURO", "PILARES DE POO CONSAGRADOS NESTA JORNADA"},
            {"TEXTO", "Encapsulamento  •  Heranca  •  Polimorfismo  •  Composicao  •  Excecoes de Dominio"},
            {"VAZIO", ""},
            {"OURO", "★ OBRIGADO POR JOGAR CODEQUEST! ★"}
        };

        Shape clipAntigo = g2.getClip();
        g2.setClip(x + 4, y + 4, w - 8, h - 8);
        try {
            int espacoLinha = 22;
            int alturaBloco = linhas.length * espacoLinha + 44;
            int deslocamento = tick % alturaBloco;
            int baseY = y + 28 - deslocamento;

            // Desenha duas vezes em sequencia para rolagem infinita suave sem buracos
            for (int ciclo = 0; ciclo < 2; ciclo++) {
                int inicioCicloY = baseY + ciclo * alturaBloco;
                for (int i = 0; i < linhas.length; i++) {
                    String estilo = linhas[i][0];
                    String texto = linhas[i][1];
                    if (texto.isEmpty()) {
                        continue;
                    }
                    int ly = inicioCicloY + i * espacoLinha;
                    if (ly < y - 10 || ly > y + h + 20) {
                        continue;
                    }
                    if ("OURO".equals(estilo)) {
                        g2.setFont(new Font(Font.SERIF, Font.BOLD, 14));
                        g2.setColor(OURO_CLARO);
                    } else if ("VERDE".equals(estilo)) {
                        g2.setFont(new Font(Font.SERIF, Font.BOLD, 15));
                        g2.setColor(VERDE_BORDA);
                    } else {
                        g2.setFont(new Font(Font.SERIF, Font.PLAIN, 13));
                        g2.setColor(TEXTO);
                    }
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(texto, x + (w - fm.stringWidth(texto)) / 2, ly);
                }
            }
        } finally {
            g2.setClip(clipAntigo);
        }
    }
}
