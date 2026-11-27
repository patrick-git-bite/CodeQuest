package codequest.interfacegrafica;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.UnsupportedAudioFileException;

public final class SomJogo {
    private static final Path PW_PLAY = Path.of("/usr/bin/pw-play");

    public static final String TRILHA_SALAO = "bgm_salao.wav";
    public static final String TRILHA_SUPREMO = "bgm_supremo.wav";
    public static final String TRILHA_FOGUEIRA = "fogueira_floresta.wav";
    public static final String TRILHA_PANTEAO = "bgm_panteao.wav";

    private final Map<String, byte[]> cachePcmTrilhas = new HashMap<>();

    private boolean ativo = true;
    private Clip clipAtual;
    private Process processoAtual;
    private long tokenDestaque;
    private boolean emDestaqueVoz;

    private String trilhaDesejada;
    private String arquivoAmbienteAtual;
    private long tokenAmbiente;
    private Clip clipAmbiente;
    private Process processoAmbiente;

    public synchronized boolean isAtivo() {
        return ativo;
    }

    public synchronized void setAtivo(boolean ativo) {
        this.ativo = ativo;
        if (!ativo) {
            emDestaqueVoz = false;
            parar();
        } else if (trilhaDesejada != null) {
            iniciarTrilhaFundo(trilhaDesejada);
        }
    }

    public synchronized boolean alternar() {
        setAtivo(!ativo);
        return ativo;
    }

    public void tocarNivelUp() {
        tocar("nivel_up.wav");
    }

    public void tocarErro() {
        tocar("hit_erro.wav");
    }

    public void tocarSemEnergia() {
        tocar("sem_energia.wav");
    }

    public void tocarAticarBrasa() {
        tocar("aticar_brasa.wav");
    }

    public void tocarDescansar() {
        tocar("aticar_brasa.wav");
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

    public void tocarFinalizador(String prefixoClasse) {
        tocar(prefixoClasse + "_finalizador.wav");
    }

    public void tocarPrevia(String prefixoClasse) {
        tocarComDuckingMusical(prefixoClasse + "_previa.wav");
    }

    public void tocarInicio(String prefixoClasse) {
        tocarComDuckingMusical(prefixoClasse + "_inicio.wav");
    }

    public void tocarOrdem(String prefixoClasse) {
        tocarComDuckingMusical(prefixoClasse + "_ordem.wav");
    }

    public void tocarVeterano(String prefixoClasse) {
        tocarComDuckingMusical(prefixoClasse + "_veterano.wav");
    }

    public void tocarFanfarraPanteao() {
        tocarComDuckingMusical("panteao_abertura.wav");
    }

    public synchronized void definirTrilhaDesejada(String arquivoTrilha) {
        this.trilhaDesejada = arquivoTrilha;
    }

    public synchronized void iniciarAmbienteMasmorra(int indiceMasmorra) {
        int numero = (Math.max(0, indiceMasmorra) % 3) + 1;
        iniciarTrilhaFundo("ambiente_masmorra" + numero + ".wav");
    }

    public synchronized void iniciarTrilhaSalao(boolean modoSupremo) {
        iniciarTrilhaFundo(modoSupremo ? TRILHA_SUPREMO : TRILHA_SALAO);
    }

    public synchronized void iniciarAmbienteFogueira() {
        iniciarTrilhaFundo(TRILHA_FOGUEIRA);
    }

    public synchronized void iniciarTrilhaFundo(String arquivo) {
        this.trilhaDesejada = arquivo;
        if (!ativo || arquivo == null || arquivo.isBlank()) {
            pararSomenteLoopAmbiente();
            return;
        }
        if (arquivo.equals(arquivoAmbienteAtual) && ambienteEmExecucao()) {
            return;
        }
        pararSomenteLoopAmbiente();
        arquivoAmbienteAtual = arquivo;
        final long meuToken = ++tokenAmbiente;
        Path caminhoLocal = Path.of("resources", "sons", arquivo);

        if (Files.isExecutable(PW_PLAY)) {
            byte[] pcm = carregarPcmTrilha(arquivo, caminhoLocal);
            if (pcm != null && pcm.length >= 4) {
                Thread threadStream = new Thread(
                        () -> executarStreamContinuoComDucking(meuToken, pcm),
                        "CodeQuest-StreamBGM");
                threadStream.setDaemon(true);
                threadStream.start();
                return;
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
                clipAmbiente = novoClip;
                aplicarGanhoClipAmbiente(emDestaqueVoz);
                novoClip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException | IllegalArgumentException ignored) {
            // Ambiente sem dispositivo de som (headless/CI) continua funcionando normalmente
        }
    }

    private byte[] carregarPcmTrilha(String arquivo, Path caminhoLocal) {
        if (cachePcmTrilhas.containsKey(arquivo)) {
            return cachePcmTrilhas.get(arquivo);
        }
        try {
            byte[] wavCompleto = null;
            URL recurso = getClass().getResource("/sons/" + arquivo);
            if (recurso != null) {
                try (InputStream in = recurso.openStream()) {
                    wavCompleto = in.readAllBytes();
                }
            } else if (Files.exists(caminhoLocal)) {
                wavCompleto = Files.readAllBytes(caminhoLocal);
            }
            if (wavCompleto == null || wavCompleto.length <= 44) {
                return null;
            }
            // Localiza o chunk 'data' no arquivo RIFF WAVE (44.1 kHz 16-bit stereo s16le)
            int inicioDados = 44;
            int tamanhoDados = wavCompleto.length - 44;
            for (int i = 12; i + 8 < Math.min(wavCompleto.length, 512); i++) {
                if (wavCompleto[i] == 'd'
                        && wavCompleto[i + 1] == 'a'
                        && wavCompleto[i + 2] == 't'
                        && wavCompleto[i + 3] == 'a') {
                    int len = (wavCompleto[i + 4] & 0xFF)
                            | ((wavCompleto[i + 5] & 0xFF) << 8)
                            | ((wavCompleto[i + 6] & 0xFF) << 16)
                            | ((wavCompleto[i + 7] & 0xFF) << 24);
                    inicioDados = i + 8;
                    tamanhoDados = Math.min(Math.max(0, len), wavCompleto.length - inicioDados);
                    break;
                }
            }
            tamanhoDados -= (tamanhoDados % 4); // alinha em frames estereo de 4 bytes
            if (tamanhoDados <= 0) {
                return null;
            }
            byte[] pcm = java.util.Arrays.copyOfRange(wavCompleto, inicioDados, inicioDados + tamanhoDados);
            cachePcmTrilhas.put(arquivo, pcm);
            return pcm;
        } catch (IOException ignored) {
            return null;
        }
    }

    private void executarStreamContinuoComDucking(long meuToken, byte[] pcm) {
        Process proc;
        synchronized (this) {
            if (!ativo || meuToken != tokenAmbiente) {
                return;
            }
            try {
                // IMPORTANTE: '--raw' (-a) informa ao pw-play que stdin contem PCM s16le puro sem cabecalho!
                proc = new ProcessBuilder(
                        PW_PLAY.toString(),
                        "--raw",
                        "--rate=44100",
                        "--channels=2",
                        "--format=s16",
                        "--latency=80ms",
                        "-")
                        .redirectError(ProcessBuilder.Redirect.DISCARD)
                        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                        .start();
                processoAmbiente = proc;
            } catch (IOException ignored) {
                return;
            }
        }

        try (OutputStream saida = proc.getOutputStream()) {
            byte[] bloco = new byte[4096];
            int cursor = 0;
            float ganhoAtual;
            synchronized (this) {
                ganhoAtual = emDestaqueVoz ? 0.20f : 1.0f;
            }

            while (true) {
                boolean abaixarVolume;
                synchronized (this) {
                    if (!ativo || meuToken != tokenAmbiente) {
                        break;
                    }
                    abaixarVolume = this.emDestaqueVoz;
                }
                // Quando ha locucao/previa ativa, reduz suavemente para 20% sem parar a musica!
                float ganhoAlvo = abaixarVolume ? 0.20f : 1.0f;
                int escritos = 0;
                while (escritos < bloco.length) {
                    if (cursor + 4 > pcm.length) {
                        cursor = 0;
                    }
                    ganhoAtual += (ganhoAlvo - ganhoAtual) * 0.0012f;

                    int loL = pcm[cursor] & 0xFF;
                    int hiL = pcm[cursor + 1];
                    short sL = (short) ((hiL << 8) | loL);

                    int loR = pcm[cursor + 2] & 0xFF;
                    int hiR = pcm[cursor + 3];
                    short sR = (short) ((hiR << 8) | loR);

                    int outL = Math.max(-32767, Math.min(32767, Math.round(sL * ganhoAtual)));
                    int outR = Math.max(-32767, Math.min(32767, Math.round(sR * ganhoAtual)));

                    bloco[escritos] = (byte) (outL & 0xFF);
                    bloco[escritos + 1] = (byte) ((outL >> 8) & 0xFF);
                    bloco[escritos + 2] = (byte) (outR & 0xFF);
                    bloco[escritos + 3] = (byte) ((outR >> 8) & 0xFF);

                    cursor += 4;
                    escritos += 4;
                }
                saida.write(bloco, 0, escritos);
            }
        } catch (IOException ignored) {
            // Stream encerrado ao alternar faixa ou fechar janela
        } finally {
            proc.destroyForcibly();
        }
    }

    private void aplicarGanhoClipAmbiente(boolean abaixarVolume) {
        if (clipAmbiente != null && clipAmbiente.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clipAmbiente.getControl(FloatControl.Type.MASTER_GAIN);
            float db = abaixarVolume ? Math.max(gain.getMinimum(), -14.0f) : 0.0f;
            gain.setValue(Math.min(gain.getMaximum(), db));
        }
    }

    private synchronized void tocarComDuckingMusical(String arquivo) {
        if (!ativo || arquivo == null || arquivo.isBlank()) {
            return;
        }
        // Garante que a trilha desejada ja esteja rodando ao fundo (com volume reduzido durante a fala!)
        if (trilhaDesejada != null && !trilhaDesejada.equals(arquivoAmbienteAtual)) {
            iniciarTrilhaFundo(trilhaDesejada);
        }
        pararEfeito();
        this.emDestaqueVoz = true;
        aplicarGanhoClipAmbiente(true);
        final long meuTokenDestaque = ++tokenDestaque;
        Path caminhoLocal = Path.of("resources", "sons", arquivo);

        if (Files.isExecutable(PW_PLAY) && Files.exists(caminhoLocal)) {
            try {
                Process proc = new ProcessBuilder(PW_PLAY.toString(), caminhoLocal.toString())
                        .redirectError(ProcessBuilder.Redirect.DISCARD)
                        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                        .start();
                processoAtual = proc;
                Thread vigia = new Thread(
                        () -> aguardarFimLocucaoERestaurarVolume(proc, meuTokenDestaque),
                        "CodeQuest-DuckingVoz");
                vigia.setDaemon(true);
                vigia.start();
                return;
            } catch (IOException ignored) {
                // Fallback abaixo
            }
        }

        try {
            InputStream fluxo = abrirRecursoSom(arquivo, caminhoLocal);
            if (fluxo == null) {
                this.emDestaqueVoz = false;
                aplicarGanhoClipAmbiente(false);
                return;
            }
            try (AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(fluxo))) {
                Clip novoClip = obterClipPreferencial(audio.getFormat());
                novoClip.open(audio);
                novoClip.addLineListener(evento -> {
                    if (evento.getType() == LineEvent.Type.STOP) {
                        novoClip.close();
                        synchronized (SomJogo.this) {
                            if (meuTokenDestaque == tokenDestaque) {
                                emDestaqueVoz = false;
                                aplicarGanhoClipAmbiente(false);
                            }
                        }
                    }
                });
                clipAtual = novoClip;
                novoClip.start();
            }
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException | IllegalArgumentException ignored) {
            this.emDestaqueVoz = false;
            aplicarGanhoClipAmbiente(false);
        }
    }

    private void aguardarFimLocucaoERestaurarVolume(Process proc, long meuTokenDestaque) {
        try {
            proc.waitFor();
            synchronized (this) {
                if (meuTokenDestaque == tokenDestaque) {
                    this.emDestaqueVoz = false;
                    aplicarGanhoClipAmbiente(false);
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    synchronized boolean temAmbienteAtivo() {
        return ambienteEmExecucao();
    }

    boolean carregouPcmValido(String arquivo) {
        byte[] pcm = carregarPcmTrilha(arquivo, Path.of("resources", "sons", arquivo));
        return pcm != null && pcm.length > 44100;
    }

    boolean possuiSaidaAudioDisponivel() {
        if (Files.isExecutable(PW_PLAY)) {
            Path pwCli = Path.of("/usr/bin/pw-cli");
            if (Files.isExecutable(pwCli)) {
                try {
                    Process check = new ProcessBuilder(pwCli.toString(), "info", "0")
                            .redirectError(ProcessBuilder.Redirect.DISCARD)
                            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                            .start();
                    return check.waitFor() == 0;
                } catch (IOException | InterruptedException ignored) {
                    return false;
                }
            }
        }
        AudioFormat formatoPadrao = new AudioFormat(44100f, 16, 2, true, false);
        DataLine.Info info = new DataLine.Info(Clip.class, formatoPadrao);
        return AudioSystem.isLineSupported(info);
    }

    private boolean ambienteEmExecucao() {
        if (processoAmbiente != null && processoAmbiente.isAlive()) {
            return true;
        }
        return clipAmbiente != null && clipAmbiente.isRunning();
    }

    private synchronized void pararSomenteLoopAmbiente() {
        tokenAmbiente++;
        arquivoAmbienteAtual = null;
        if (processoAmbiente != null) {
            processoAmbiente.destroyForcibly();
            processoAmbiente = null;
        }
        if (clipAmbiente != null) {
            try {
                clipAmbiente.stop();
                clipAmbiente.close();
            } catch (RuntimeException ignored) {
                // Ignora fechamento de linha de audio ja encerrada
            } finally {
                clipAmbiente = null;
            }
        }
    }

    public synchronized void pararAmbiente() {
        trilhaDesejada = null;
        pararSomenteLoopAmbiente();
    }

    public synchronized void pararEfeito() {
        tokenDestaque++;
        emDestaqueVoz = false;
        aplicarGanhoClipAmbiente(false);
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

    public synchronized void parar() {
        pararEfeito();
        pararSomenteLoopAmbiente();
    }

    public synchronized void encerrarTudo() {
        trilhaDesejada = null;
        parar();
    }

    public synchronized void tocar(String arquivo) {
        if (!ativo || arquivo == null || arquivo.isBlank()) {
            return;
        }
        // Mantem emDestaqueVoz = false e NAO interrompe a trilha musical de fundo!
        if (processoAtual != null) {
            tokenDestaque++;
            emDestaqueVoz = false;
            processoAtual.destroy();
            processoAtual = null;
        }
        if (clipAtual != null) {
            try {
                clipAtual.stop();
                clipAtual.close();
            } catch (RuntimeException ignored) {
            } finally {
                clipAtual = null;
            }
        }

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
