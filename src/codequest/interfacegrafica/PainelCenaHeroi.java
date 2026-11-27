package codequest.interfacegrafica;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.Timer;

public final class PainelCenaHeroi extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final Color FUNDO = new Color(25, 29, 27);
    private static final Color OURO = new Color(214, 178, 96);

    private transient final Map<String, BufferedImage> cacheImagens = new HashMap<>();
    private String classeArquivo = "aprendiz";
    private String retratoArquivo = "aprendiz";
    private boolean modoSupremo;
    private int tickAnimacao;
    private transient Timer timerBrilho;

    public PainelCenaHeroi() {
        setName("cena");
        setBackground(FUNDO);
        setPreferredSize(new Dimension(640, 380));
        setMinimumSize(new Dimension(360, 260));
    }

    public void definirEstado(String classeArquivo, String retratoArquivo, boolean modoSupremo) {
        this.classeArquivo = classeArquivo == null ? "aprendiz" : classeArquivo;
        this.retratoArquivo = retratoArquivo == null ? "aprendiz" : retratoArquivo;
        this.modoSupremo = modoSupremo;

        if (modoSupremo) {
            iniciarAnimacao();
        } else {
            iniciarAnimacao(); // Mantem poeira dourada/tochas suaves tambem no Grande Salao!
        }
        repaint();
    }

    public boolean isModoSupremo() {
        return modoSupremo;
    }

    public boolean temImagemCarregada() {
        return modoSupremo ? carregarSupremo(classeArquivo) != null : carregarAvatar(retratoArquivo) != null;
    }

    public void encerrar() {
        pararAnimacao();
    }

    private void iniciarAnimacao() {
        if (timerBrilho != null && timerBrilho.isRunning()) {
            return;
        }
        timerBrilho = new Timer(45, event -> {
            if (!isShowing()) {
                return;
            }
            tickAnimacao++;
            repaint();
        });
        timerBrilho.start();
    }

    private void pararAnimacao() {
        if (timerBrilho != null && timerBrilho.isRunning()) {
            timerBrilho.stop();
        }
    }

    private BufferedImage carregarAvatar(String nomeBase) {
        String chave = "av:" + nomeBase;
        if (cacheImagens.containsKey(chave)) {
            return cacheImagens.get(chave);
        }
        BufferedImage img = lerArquivo("avatares", nomeBase + ".png");
        if (img != null) {
            cacheImagens.put(chave, img);
        }
        return img;
    }

    private BufferedImage carregarSupremo(String nomeClasse) {
        String chave = "sup:" + nomeClasse;
        if (cacheImagens.containsKey(chave)) {
            return cacheImagens.get(chave);
        }
        BufferedImage img = lerArquivo("ascensao", nomeClasse + "_supremo.png");
        if (img == null) {
            img = lerArquivo("avatares", nomeClasse + "_action.png");
        }
        if (img != null) {
            cacheImagens.put(chave, img);
        }
        return img;
    }

    private BufferedImage lerArquivo(String pasta, String arquivo) {
        try {
            URL recurso = getClass().getResource("/" + pasta + "/" + arquivo);
            if (recurso == null) {
                Path local = Path.of("resources", pasta, arquivo);
                if (Files.exists(local)) {
                    recurso = local.toUri().toURL();
                }
            }
            if (recurso != null) {
                return ImageIO.read(recurso);
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private Color corTemaClasse() {
        return switch (classeArquivo) {
            case "bardo" -> new Color(82, 228, 152);
            case "paladino" -> new Color(255, 218, 96);
            case "guerreiro" -> new Color(255, 112, 54);
            case "warlock" -> new Color(192, 88, 255);
            case "sorcerer" -> new Color(64, 222, 255);
            default -> new Color(242, 188, 78);
        };
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            int largura = getWidth();
            int altura = getHeight();
            if (largura <= 16 || altura <= 16) {
                return;
            }

            // Textura sutil de linhas como o restante do Salao
            g2.setColor(new Color(255, 255, 255, 5));
            for (int y = 0; y < altura; y += 4) {
                g2.drawLine(0, y, largura, y);
            }

            if (modoSupremo) {
                desenharCenaSupremaWidescreen(g2, largura, altura);
            } else {
                desenharRetratoSalao(g2, largura, altura);
            }
        } finally {
            g2.dispose();
        }
    }

    private BufferedImage carregarCenarioSalao() {
        String chave = "bg:salao_heroi";
        if (cacheImagens.containsKey(chave)) {
            return cacheImagens.get(chave);
        }
        BufferedImage img = lerArquivo("masmorras", "salao_heroi.png");
        if (img == null) {
            img = lerArquivo("masmorras", "masmorra_1.png");
        }
        if (img != null) {
            cacheImagens.put(chave, img);
        }
        return img;
    }

    private void desenharRetratoSalao(Graphics2D g2, int largura, int altura) {
        BufferedImage sprite = carregarAvatar(retratoArquivo);
        if (sprite == null) {
            return;
        }
        Color corClasse = corTemaClasse();

        // Calcula o maior retangulo 16:9 centralizado (igual ao modo Supremo!) para que todos tenham cenario de fundo!
        int dispW = largura - 24;
        int dispH = altura - 14;
        int drawW = dispW;
        int drawH = (drawW * 9) / 16;
        if (drawH > dispH) {
            drawH = dispH;
            drawW = (drawH * 16) / 9;
        }
        int drawX = (largura - drawW) / 2;
        int drawY = (altura - drawH) / 2;

        BufferedImage fundoSalao = carregarCenarioSalao();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        if (fundoSalao != null) {
            g2.drawImage(fundoSalao, drawX, drawY, drawW, drawH, null);
            // Vinheta suave nas bordas para destacar o personagem no centro do Grande Salao
            g2.setColor(new Color(12, 10, 8, 52));
            g2.fillRect(drawX, drawY, drawW, drawH);
        }

        // Personagem posicionado sobre o tapete/pedestal central do Grande Salao da Academia
        int tamSprite = Math.min(Math.max(150, (int) (drawH * 0.62)), 340);
        int sx = drawX + (drawW - tamSprite) / 2;
        int sy = drawY + drawH - tamSprite - Math.max(12, drawH / 16);

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0, 0, 0, 125));
        g2.fillOval(sx + tamSprite / 5, sy + tamSprite - 22, (tamSprite * 3) / 5, 22);
        g2.setColor(new Color(corClasse.getRed(), corClasse.getGreen(), corClasse.getBlue(), 45));
        g2.fillOval(sx + tamSprite / 6, sy + tamSprite - 25, (tamSprite * 2) / 3, 26);

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(sprite, sx, sy, tamSprite, tamSprite, null);

        // Poeira dourada suave das janelas/tochas do Grande Salao
        for (int p = 0; p < 12; p++) {
            int semente = (p + 1) * 83;
            int px = drawX + 24 + ((semente * 37 + p * 41) % Math.max(1, drawW - 48));
            int py = drawY + drawH - 16 - ((tickAnimacao + semente) % Math.max(1, drawH - 32));
            g2.setColor(new Color(255, 232, 165, 125));
            g2.fillRect(px, py, 3, 3);
        }

        // Moldura dourada padronizada
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(OURO);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(drawX, drawY, drawW, drawH);
        g2.setColor(new Color(corClasse.getRed(), corClasse.getGreen(), corClasse.getBlue(), 120));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRect(drawX + 3, drawY + 3, drawW - 6, drawH - 6);
    }

    private void desenharCenaSupremaWidescreen(Graphics2D g2, int largura, int altura) {
        BufferedImage imgSuprema = carregarSupremo(classeArquivo);
        if (imgSuprema == null) {
            return;
        }

        Color corClasse = corTemaClasse();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Raios sutis de resplendor ao fundo do painel ocupando toda a largura
        int cx = largura / 2;
        int cy = altura / 2;
        double raioMax = Math.hypot(largura, altura) * 0.65;
        for (int i = 0; i < 24; i++) {
            double ang = (i * Math.PI * 2.0 / 24.0) + tickAnimacao * 0.006;
            double ab = 0.032;
            int x1 = cx + (int) (Math.cos(ang - ab) * raioMax);
            int y1 = cy + (int) (Math.sin(ang - ab) * raioMax);
            int x2 = cx + (int) (Math.cos(ang + ab) * raioMax);
            int y2 = cy + (int) (Math.sin(ang + ab) * raioMax);
            Color c = (i % 2 == 0) ? OURO : corClasse;
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 18));
            g2.fillPolygon(new Polygon(new int[] {cx, x1, x2}, new int[] {cy, y1, y2}, 3));
        }

        // Calcula o maior retangulo 16:9 possivel dentro do espaco central disponivel!
        int dispW = largura - 24;
        int dispH = altura - 14;
        int drawW = dispW;
        int drawH = (drawW * 9) / 16;
        if (drawH > dispH) {
            drawH = dispH;
            drawW = (drawH * 16) / 9;
        }
        int drawX = (largura - drawW) / 2;
        int drawY = (altura - drawH) / 2;

        // Aura pulsante ao redor da moldura widescreen
        int alphaPulso = 55 + (int) (35 * Math.sin(tickAnimacao * 0.12));
        g2.setColor(new Color(corClasse.getRed(), corClasse.getGreen(), corClasse.getBlue(), alphaPulso));
        g2.setStroke(new BasicStroke(10f));
        g2.drawRect(drawX - 5, drawY - 5, drawW + 10, drawH + 10);

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(imgSuprema, drawX, drawY, drawW, drawH, null);

        // Brilho dourado sutil nas bordas internas superior/inferior
        g2.setPaint(new GradientPaint(0, drawY, new Color(corClasse.getRed(), corClasse.getGreen(), corClasse.getBlue(), 42),
                0, drawY + 36, new Color(0, 0, 0, 0)));
        g2.fillRect(drawX, drawY, drawW, 36);

        // Particulas pixeladas ascendentes sobre a cena suprema
        for (int p = 0; p < 18; p++) {
            int semente = (p + 1) * 97;
            int px = drawX + 18 + ((semente * 31 + p * 53) % Math.max(1, drawW - 36));
            int ciclo = Math.max(1, drawH - 24);
            int py = drawY + drawH - 12 - ((tickAnimacao * (2 + (p % 3)) + semente) % ciclo);
            int tamP = (p % 3 == 0) ? 5 : 4;
            Color corP = (p % 2 == 0) ? new Color(255, 244, 185, 190)
                    : new Color(corClasse.getRed(), corClasse.getGreen(), corClasse.getBlue(), 185);
            g2.setColor(corP);
            g2.fillRect(px, py, tamP, tamP);
        }

        // Moldura dupla epica (Cor da Classe + Ouro) + cantoneiras douradas
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(corClasse);
        g2.setStroke(new BasicStroke(3f));
        g2.drawRect(drawX - 2, drawY - 2, drawW + 4, drawH + 4);

        g2.setColor(OURO);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(drawX + 2, drawY + 2, drawW - 4, drawH - 4);

        // Cantoneiras ornamentais douradas nos 4 cantos
        int cTam = 12;
        g2.fillRect(drawX - 3, drawY - 3, cTam, 4);
        g2.fillRect(drawX - 3, drawY - 3, 4, cTam);
        g2.fillRect(drawX + drawW - cTam + 3, drawY - 3, cTam, 4);
        g2.fillRect(drawX + drawW - 1, drawY - 3, 4, cTam);
        g2.fillRect(drawX - 3, drawY + drawH - 1, cTam, 4);
        g2.fillRect(drawX - 3, drawY + drawH - cTam + 3, 4, cTam);
        g2.fillRect(drawX + drawW - cTam + 3, drawY + drawH - 1, cTam, 4);
        g2.fillRect(drawX + drawW - 1, drawY + drawH - cTam + 3, 4, cTam);
    }
}
