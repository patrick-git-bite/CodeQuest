package codequest.interfacegrafica;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

final class RecursosUi {
    private static final String[] NOMES_BOSS = {
        "Guardiao Esqueleto",
        "Golem Arcano",
        "Soberano Abissal"
    };

    private static final Map<String, BufferedImage> CACHE_IMAGENS = new HashMap<>();

    private RecursosUi() {}

    static String nomeBoss(int indiceMasmorra) {
        return NOMES_BOSS[Math.max(0, indiceMasmorra) % NOMES_BOSS.length];
    }

    static synchronized BufferedImage carregarImagem(String pasta, String arquivo) {
        String chave = pasta + "/" + arquivo;
        if (CACHE_IMAGENS.containsKey(chave)) {
            return CACHE_IMAGENS.get(chave);
        }
        try {
            URL recurso = RecursosUi.class.getResource("/" + pasta + "/" + arquivo);
            if (recurso == null) {
                Path local = Path.of("resources", pasta, arquivo);
                if (Files.exists(local)) {
                    recurso = local.toUri().toURL();
                }
            }
            if (recurso != null) {
                BufferedImage img = ImageIO.read(recurso);
                if (img != null) {
                    CACHE_IMAGENS.put(chave, img);
                    return img;
                }
            }
        } catch (IOException ignored) {
            // Retorna null quando a imagem opcional nao esta disponivel
        }
        return null;
    }

    static BufferedImage carregarImagemObrigatoria(String pasta, String arquivo) {
        BufferedImage img = carregarImagem(pasta, arquivo);
        if (img == null) {
            throw new IllegalStateException("Imagem nao encontrada: " + pasta + "/" + arquivo);
        }
        return img;
    }

    static Dimension calcularArea16Por9(int larguraMax, int alturaMax) {
        int w = Math.max(1, larguraMax);
        int h = (w * 9) / 16;
        if (h > alturaMax) {
            h = Math.max(1, alturaMax);
            w = (h * 16) / 9;
        }
        return new Dimension(w, h);
    }
}
