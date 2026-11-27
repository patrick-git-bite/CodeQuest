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

public final class PainelCutsceneFogueira extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final Color OURO = new Color(218, 182, 98);
    private static final Color TEXTO = new Color(246, 238, 218);
    private static final Color VERDE_FUNDO = new Color(34, 76, 54);
    private static final Color VERDE_BORDA = new Color(102, 208, 144);
    private static final Color LARANJA_BRASA = new Color(235, 118, 46);
    private static final Color BOTAO_BRASA = new Color(128, 56, 36);

    private transient final Map<String, BufferedImage> cacheCenas = new HashMap<>();
    private final JButton botaoAcao = new JButton("Aticar a Fogueira [Segure Espaco / Clique 3x]");
    private final JButton botaoSair = new JButton("Voltar");

    private String retratoArquivo = "aprendiz";
    private String nomeHeroi = "Aventureiro";
    private String nomeOrdem = "Aventureiro";
    private int energiaInicial = 40;
    private float progressoCalor; // 0.0 .. 100.0
    private boolean recuperacaoConcluida;
    private boolean segurandoBotao;
    private boolean segurandoEspaco;
    private int tickChama;
    private long ultimoSomBrasaMs;

    private transient Runnable aoAticarSom;
    private transient Runnable aoAtingirCemPorCento;
    private transient Runnable aoFechar;
    private transient Timer timerFogueira;

    public PainelCutsceneFogueira() {
        super(new BorderLayout());
        setName("cutsceneFogueira");
        setOpaque(false);
        setVisible(false);

        JPanel barraInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        barraInferior.setOpaque(false);

        botaoAcao.setName("aticarFogueira");
        botaoAcao.setFont(new Font(Font.SERIF, Font.BOLD, 16));
        botaoAcao.setFocusPainted(false);
        botaoAcao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botaoAcao.addActionListener(event -> {
            if (recuperacaoConcluida) {
                fecharFogueira();
            } else {
                impulsionarBrasa(35.0f);
            }
        });
        botaoAcao.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (!recuperacaoConcluida) {
                    segurandoBotao = true;
                }
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                segurandoBotao = false;
            }
        });

        botaoSair.setName("fecharFogueira");
        botaoSair.setFont(new Font(Font.SERIF, Font.BOLD, 14));
        botaoSair.setBackground(new Color(34, 31, 28));
        botaoSair.setForeground(OURO);
        botaoSair.setFocusPainted(false);
        botaoSair.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botaoSair.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        botaoSair.addActionListener(event -> fecharFogueira());

        barraInferior.add(botaoAcao);
        barraInferior.add(botaoSair);
        add(barraInferior, BorderLayout.SOUTH);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (!recuperacaoConcluida) {
                    segurandoBotao = true;
                    impulsionarBrasa(35.0f);
                } else {
                    fecharFogueira();
                }
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                segurandoBotao = false;
            }
        });

        configurarTeclas();
    }

    private void configurarTeclas() {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, false), "pressionarEspacoBrasa");
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, true), "soltarEspacoBrasa");
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "confirmarFogueira");
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "escaparFogueira");

        getActionMap().put("pressionarEspacoBrasa", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent event) {
                if (!isVisible()) {
                    return;
                }
                if (recuperacaoConcluida) {
                    fecharFogueira();
                } else if (!segurandoEspaco) {
                    segurandoEspaco = true;
                    impulsionarBrasa(22.0f);
                }
            }
        });
        getActionMap().put("soltarEspacoBrasa", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent event) {
                segurandoEspaco = false;
            }
        });
        getActionMap().put("confirmarFogueira", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent event) {
                if (!isVisible()) {
                    return;
                }
                if (recuperacaoConcluida) {
                    fecharFogueira();
                } else {
                    impulsionarBrasa(35.0f);
                }
            }
        });
        getActionMap().put("escaparFogueira", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent event) {
                if (isVisible()) {
                    fecharFogueira();
                }
            }
        });
    }

    public void exibir(
            String retratoArquivo,
            String nomeHeroi,
            String nomeOrdem,
            int energiaAtual,
            Runnable aoAticarSom,
            Runnable aoAtingirCemPorCento,
            Runnable aoFechar) {
        pararTimer();
        this.retratoArquivo = retratoArquivo == null ? "aprendiz" : retratoArquivo;
        this.nomeHeroi = (nomeHeroi == null || nomeHeroi.isBlank()) ? "Aventureiro" : nomeHeroi;
        this.nomeOrdem = (nomeOrdem == null || nomeOrdem.isBlank()) ? "Aventureiro" : nomeOrdem;
        this.energiaInicial = Math.max(0, Math.min(99, energiaAtual));
        this.progressoCalor = 0.0f;
        this.recuperacaoConcluida = false;
        this.segurandoBotao = false;
        this.segurandoEspaco = false;
        this.tickChama = 0;
        this.aoAticarSom = aoAticarSom;
        this.aoAtingirCemPorCento = aoAtingirCemPorCento;
        this.aoFechar = aoFechar;

        atualizarVisualBotoes();
        setVisible(true);
        revalidate();
        repaint();

        timerFogueira = new Timer(35, event -> {
            tickChama++;
            if (!recuperacaoConcluida && (segurandoBotao || segurandoEspaco)) {
                avancarProgresso(2.1f, true);
            }
            repaint();
        });
        timerFogueira.start();
    }

    private void impulsionarBrasa(float incremento) {
        if (recuperacaoConcluida) {
            return;
        }
        dispararSomBrasaComCooldown(160);
        avancarProgresso(incremento, false);
        repaint();
    }

    private void avancarProgresso(float delta, boolean continuo) {
        if (recuperacaoConcluida) {
            return;
        }
        if (continuo) {
            dispararSomBrasaComCooldown(420);
        }
        progressoCalor = Math.min(100.0f, progressoCalor + delta);
        if (progressoCalor >= 100.0f) {
            recuperacaoConcluida = true;
            segurandoBotao = false;
            segurandoEspaco = false;
            atualizarVisualBotoes();
            if (aoAtingirCemPorCento != null) {
                aoAtingirCemPorCento.run();
            }
        }
    }

    private void dispararSomBrasaComCooldown(long cooldownMs) {
        long agora = System.currentTimeMillis();
        if (aoAticarSom != null && agora - ultimoSomBrasaMs >= cooldownMs) {
            ultimoSomBrasaMs = agora;
            aoAticarSom.run();
        }
    }

    private void atualizarVisualBotoes() {
        if (recuperacaoConcluida) {
            botaoAcao.setText("★ Levantar Renovado (100/100 Energia) ->");
            botaoAcao.setBackground(VERDE_FUNDO);
            botaoAcao.setForeground(OURO);
            botaoAcao.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(VERDE_BORDA, 2),
                    BorderFactory.createEmptyBorder(8, 22, 8, 22)));
            botaoSair.setVisible(false);
        } else {
            botaoAcao.setText("Aticar a Fogueira  [Segure Espaco ou Clique 3x]");
            botaoAcao.setBackground(BOTAO_BRASA);
            botaoAcao.setForeground(TEXTO);
            botaoAcao.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(OURO, 2),
                    BorderFactory.createEmptyBorder(8, 22, 8, 22)));
            botaoSair.setVisible(true);
        }
        botaoAcao.revalidate();
    }

    public boolean isRecuperacaoConcluida() {
        return recuperacaoConcluida;
    }

    public void fecharFogueira() {
        if (!isVisible()) {
            return;
        }
        pararTimer();
        segurandoBotao = false;
        segurandoEspaco = false;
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
        if (timerFogueira != null && timerFogueira.isRunning()) {
            timerFogueira.stop();
        }
    }

    private BufferedImage obterCenaFogueira() {
        if (cacheCenas.containsKey(retratoArquivo)) {
            return cacheCenas.get(retratoArquivo);
        }
        String nomeArq = retratoArquivo + "_fogueira.png";
        try {
            URL recurso = getClass().getResource("/fogueira/" + nomeArq);
            if (recurso == null) {
                Path local = Path.of("resources", "fogueira", nomeArq);
                if (Files.exists(local)) {
                    recurso = local.toUri().toURL();
                }
            }
            if (recurso != null) {
                BufferedImage img = ImageIO.read(recurso);
                if (img != null) {
                    cacheCenas.put(retratoArquivo, img);
                    return img;
                }
            }
        } catch (IOException ignored) {
        }
        return null;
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

            // Fundo noturno azul-floresta profundo
            g2.setColor(new Color(8, 11, 18, 240));
            g2.fillRect(0, 0, largura, altura);

            int maxW = Math.min(1000, largura - 84);
            int maxH = altura - 210;
            int imgW = maxW;
            int imgH = (imgW * 9) / 16;
            if (imgH > maxH) {
                imgH = maxH;
                imgW = (imgH * 16) / 9;
            }
            int imgX = (largura - imgW) / 2;
            int imgY = Math.max(66, (altura - imgH) / 2 - 22);

            float frac = progressoCalor / 100.0f;

            // Brilho externo quente que cresce conforme voce atica a fogueira!
            int alphaHalo = 35 + Math.round(frac * 95);
            g2.setColor(new Color(245, 138, 48, alphaHalo));
            g2.setStroke(new BasicStroke(6f + frac * 8f));
            g2.drawRect(imgX - 4, imgY - 4, imgW + 8, imgH + 8);

            BufferedImage cena = obterCenaFogueira();
            if (cena != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g2.drawImage(cena, imgX, imgY, imgW, imgH, null);
            }

            // Efeito visual dinamico sobre a cena: no inicio (brasa baixa) a noite e mais escura;
            // conforme atica (frac -> 1.0), o clarão dourado da fogueira ilumina todo o acampamento com fagulhas!
            int escurecerInicial = Math.round((1.0f - frac) * 88);
            if (escurecerInicial > 0) {
                g2.setColor(new Color(6, 10, 22, escurecerInicial));
                g2.fillRect(imgX, imgY, imgW, imgH);
            }

            // Brilho alaranjado quente irradiando da base central da fogueira
            int alphaChama = 18 + Math.round(frac * 72 + (float) (10 * Math.sin(tickChama * 0.25)));
            g2.setPaint(new GradientPaint(
                    0, imgY + imgH, new Color(255, 148, 42, Math.min(140, alphaChama)),
                    0, imgY + imgH / 3, new Color(255, 148, 42, 0)));
            g2.fillRect(imgX, imgY + imgH / 3, imgW, (imgH * 2) / 3);

            // Fagulhas pixeladas subindo da fogueira (quantidade escala com o calor!)
            int qtdFagulhas = 6 + Math.round(frac * 26);
            for (int i = 0; i < qtdFagulhas; i++) {
                int semente = (i + 1) * 131;
                int espalhamento = Math.max(80, (int) (imgW * (0.22 + 0.35 * frac)));
                int fx = imgX + imgW / 2 - espalhamento / 2 + ((semente * 29 + (int) (Math.sin(tickChama * 0.08 + i) * 18)) % espalhamento);
                int alturaSubida = Math.max(60, (int) (imgH * (0.35 + 0.58 * frac)));
                int fy = imgY + imgH - 24 - ((tickChama * (3 + (i % 4)) + semente) % alturaSubida);
                int tam = (i % 3 == 0) ? 5 : 4;
                g2.setColor(i % 2 == 0 ? new Color(255, 228, 120, 215) : new Color(255, 118, 42, 210));
                g2.fillRect(fx, fy, tam, tam);
            }

            // Moldura dourada
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(recuperacaoConcluida ? VERDE_BORDA : LARANJA_BRASA);
            g2.setStroke(new BasicStroke(3f));
            g2.drawRect(imgX - 2, imgY - 2, imgW + 4, imgH + 4);
            g2.setColor(OURO);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(imgX + 2, imgY + 2, imgW - 4, imgH - 4);

            // Titulo superior
            String titulo = recuperacaoConcluida
                    ? "★ FOGUEIRA ACESA • ENERGIA TOTALMENTE RESTAURADA! ★"
                    : "ACAMPAMENTO NA FLORESTA  •  DESCANSO DE " + nomeHeroi.toUpperCase();
            g2.setFont(new Font(Font.SERIF, Font.BOLD, 20));
            FontMetrics fmT = g2.getFontMetrics();
            g2.setColor(recuperacaoConcluida ? VERDE_BORDA : OURO);
            g2.drawString(titulo, (largura - fmT.stringWidth(titulo)) / 2, Math.max(28, imgY - 30));

            String sub = recuperacaoConcluida
                    ? nomeHeroi + " (" + nomeOrdem + ") recuperou o folego sob as estrelas — pronto para voltar as masmorras!"
                    : "Atice as brasas da fogueira (segure Espaco ou clique 3 vezes) para aquecer o acampamento e restaurar 100/100 de Energia!";
            g2.setFont(new Font(Font.SERIF, Font.PLAIN, 14));
            FontMetrics fmS = g2.getFontMetrics();
            g2.setColor(TEXTO);
            g2.drawString(sub, (largura - fmS.stringWidth(sub)) / 2, Math.max(48, imgY - 10));

            // Barra de Energia / Calor da Fogueira logo abaixo da imagem
            int barraW = Math.min(560, imgW - 40);
            int barraH = 26;
            int barraX = (largura - barraW) / 2;
            int barraY = imgY + imgH + 14;
            int energiaExibida = recuperacaoConcluida
                    ? 100
                    : Math.min(100, energiaInicial + Math.round((100 - energiaInicial) * frac));

            g2.setColor(new Color(24, 22, 20, 235));
            g2.fillRect(barraX, barraY, barraW, barraH);
            int preenchido = Math.round(barraW * (energiaExibida / 100.0f));
            if (preenchido > 0) {
                g2.setPaint(new GradientPaint(
                        barraX, barraY, recuperacaoConcluida ? new Color(56, 148, 96) : new Color(198, 82, 36),
                        barraX + barraW, barraY, recuperacaoConcluida ? VERDE_BORDA : new Color(246, 186, 68)));
                g2.fillRect(barraX, barraY, preenchido, barraH);
            }
            g2.setColor(OURO);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(barraX, barraY, barraW, barraH);

            String txtBarra = "ENERGIA: " + energiaExibida + " / 100   •   CALOR DA FOGUEIRA: " + Math.round(progressoCalor) + "%";
            g2.setFont(new Font(Font.SERIF, Font.BOLD, 13));
            FontMetrics fmB = g2.getFontMetrics();
            g2.setColor(TEXTO);
            g2.drawString(txtBarra, barraX + (barraW - fmB.stringWidth(txtBarra)) / 2, barraY + 18);
        } finally {
            g2.dispose();
        }
    }
}
