package codequest.interfacegrafica;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.UnsupportedAudioFileException;

public final class SomJogo {
    private static final Path PW_PLAY = Path.of("/usr/bin/pw-play");

    private boolean ativo = true;
    private Clip clipAtual;
    private Process processoAtual;

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
        if (!ativo) {
            parar();
        }
    }

    public boolean alternar() {
        setAtivo(!ativo);
        return ativo;
    }

    public void tocarNivelUp() {
        tocar("nivel_up.wav");
    }

    public void tocarErro() {
        tocar("hit_erro.wav");
    }

    public void tocarMasmorraBloqueada() {
        tocar("masmorra_bloqueada.wav");
    }

    public void tocarEntrarMasmorra() {
        tocar("masmorra_entrar.wav");
    }

    public void tocarAcerto(String prefixoClasse) {
        tocar(prefixoClasse + "_acerto.wav");
    }

    public void tocarPrevia(String prefixoClasse) {
        tocar(prefixoClasse + "_previa.wav");
    }

    public void tocarInicio(String prefixoClasse) {
        tocar(prefixoClasse + "_inicio.wav");
    }

    public void tocarOrdem(String prefixoClasse) {
        tocar(prefixoClasse + "_ordem.wav");
    }

    public void tocarVeterano(String prefixoClasse) {
        tocar(prefixoClasse + "_veterano.wav");
    }

    public synchronized void parar() {
        if (processoAtual != null) {
            processoAtual.destroy();
            processoAtual = null;
        }
        if (clipAtual != null) {
            try {
                clipAtual.stop();
                clipAtual.close();
            } catch (RuntimeException ignored) {
                // Ignora fechamento de linha de audio ja encerrada
            } finally {
                clipAtual = null;
            }
        }
    }

    public synchronized void tocar(String arquivo) {
        if (!ativo || arquivo == null || arquivo.isBlank()) {
            return;
        }
        parar();
        Path caminhoLocal = Path.of("resources", "sons", arquivo);
        if (Files.isExecutable(PW_PLAY) && Files.exists(caminhoLocal)) {
            try {
                processoAtual = new ProcessBuilder(PW_PLAY.toString(), caminhoLocal.toString())
                        .redirectError(ProcessBuilder.Redirect.DISCARD)
                        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                        .start();
                return;
            } catch (IOException ignored) {
                // Continua para o fallback nativo javax.sound.sampled
            }
        }
        try {
            InputStream fluxo = abrirRecursoSom(arquivo, caminhoLocal);
            if (fluxo == null) {
                return;
            }
            try (AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(fluxo))) {
                Clip novoClip = obterClipPreferencial(audio.getFormat());
                novoClip.open(audio);
                novoClip.addLineListener(evento -> {
                    if (evento.getType() == LineEvent.Type.STOP) {
                        novoClip.close();
                    }
                });
                clipAtual = novoClip;
                novoClip.start();
            }
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException | IllegalArgumentException ignored) {
            // Ambiente sem dispositivo de som (headless/CI) continua funcionando normalmente
        }
    }

    private Clip obterClipPreferencial(AudioFormat formato) throws LineUnavailableException {
        DataLine.Info info = new DataLine.Info(Clip.class, formato);
        for (Mixer.Info mixerInfo : AudioSystem.getMixerInfo()) {
            if (mixerInfo.getName().toLowerCase().contains("default")) {
                Mixer mixer = AudioSystem.getMixer(mixerInfo);
                if (mixer.isLineSupported(info)) {
                    return (Clip) mixer.getLine(info);
                }
            }
        }
        return AudioSystem.getClip();
    }

    private InputStream abrirRecursoSom(String arquivo, Path caminhoLocal) throws IOException {
        URL recurso = getClass().getResource("/sons/" + arquivo);
        if (recurso != null) {
            return recurso.openStream();
        }
        if (Files.exists(caminhoLocal)) {
            return Files.newInputStream(caminhoLocal);
        }
        return null;
    }
}
