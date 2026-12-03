package codequest.interfacegrafica;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import codequest.dominio.Desafio;
import codequest.dominio.Leitura;
import codequest.dominio.Masmorra;
import codequest.dominio.Personagem;
import codequest.dominio.Quiz;
import codequest.dominio.Trilha;

public class JanelaJogoTeste {
    public static void main(String[] args) throws Exception {
        // Valida a decodificacao PCM das 7 trilhas continuas e, quando ha dispositivo de audio ativo, o stream em tempo real
        SomJogo testeAudio = new SomJogo();
        try {
            String[] trilhas = {
                SomJogo.TRILHA_SALAO,
                SomJogo.TRILHA_SUPREMO,
                SomJogo.TRILHA_FOGUEIRA,
                SomJogo.TRILHA_PANTEAO,
                "ambiente_masmorra1.wav",
                "ambiente_masmorra2.wav",
                "ambiente_masmorra3.wav"
            };
            for (String trilha : trilhas) {
                verificar(testeAudio.carregouPcmValido(trilha), "PCM valido carregado para " + trilha);
            }
            // Regressao: tocar efeito apos locucao com ducking deve limpar o estado de destaque de voz
            testeAudio.simularDestaqueVozParaTeste();
            testeAudio.tocar("hit_erro.wav");
            verificar(!testeAudio.isEmDestaqueVoz(), "Efeito sonoro limpa audio ducking mesmo sem processo pw-play");

            // Valida enum OrdemHeroi e utilitario RecursosUi (cache de imagens, proporcao 16:9 e nomes de chefes)
            verificar(OrdemHeroi.values().length == 6, "Seis ordens de heroi cadastradas");
            verificar(OrdemHeroi.porIndice(-1) == OrdemHeroi.AVENTUREIRO, "Indice negativo faz fallback para Aventureiro");
            verificar(OrdemHeroi.porArquivo("warlock") == OrdemHeroi.BRUXO, "Busca de ordem por arquivo");
            verificar(OrdemHeroi.porArquivo("inexistente") == OrdemHeroi.AVENTUREIRO, "Arquivo desconhecido faz fallback");
            verificar("Guardiao Esqueleto".equals(RecursosUi.nomeBoss(0)), "Nome do Boss 1");
            verificar("Soberano Abissal".equals(RecursosUi.nomeBoss(2)), "Nome do Boss 3");
            var area16x9 = RecursosUi.calcularArea16Por9(800, 600);
            verificar(area16x9.width == 800 && area16x9.height == 450, "Proporcao 16:9 limitada pela largura");
            var areaLimitadaAltura = RecursosUi.calcularArea16Por9(1200, 360);
            verificar(areaLimitadaAltura.width == 640 && areaLimitadaAltura.height == 360, "Proporcao 16:9 limitada pela altura");
            var img1 = RecursosUi.carregarImagemObrigatoria("avatares", "aprendiz.png");
            var img2 = RecursosUi.carregarImagemObrigatoria("avatares", "aprendiz.png");
            verificar(img1 == img2, "RecursosUi reutiliza imagem em cache sem reler do disco");

            if (testeAudio.possuiSaidaAudioDisponivel()) {
                testeAudio.iniciarTrilhaSalao(false);
                Thread.sleep(220);
                verificar(testeAudio.temAmbienteAtivo(), "Stream continuo de musica ambiente ativo no sistema de som");
            }
        } finally {
            testeAudio.encerrarTudo();
        }

        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Ambiente grafico headless detectado: validacoes de audio PCM concluidas com sucesso.");
            return;
        }

        SwingUtilities.invokeAndWait(() -> {
            JanelaJogo janela = new JanelaJogo();
            try {
                JButton botaoSom = (JButton) buscar(janela, "botaoSom");
                verificar("Som: ON".equals(botaoSom.getText()), "Som inicia ligado");
                botaoSom.doClick();
                verificar("Som: OFF".equals(botaoSom.getText()), "Alterna som para desligado");
                botaoSom.doClick();
                verificar("Som: ON".equals(botaoSom.getText()), "Alterna som para ligado");
                // Mantem desligado durante os testes automatizados para nao disparar audio no desktop
                botaoSom.doClick();

                janela.setVisible(true);
                verificar(!((JButton) buscar(janela, "descansar")).isEnabled(), "Descanso antes de criar");
                verificar(!((JButton) buscar(janela, "abaDesafios")).isEnabled(), "Desafios bloqueados antes de criar");
                JComboBox<?> aparencia = (JComboBox<?>) buscar(janela, "aparencia");
                verificar(aparencia.getItemCount() == 6, "Seis avatares");
                verificar(aparencia.getItemAt(4).equals("Bruxo"), "Nome em portugues");
                verificar(aparencia.getItemAt(5).equals("Feiticeiro"), "Feiticeiro em portugues");
                for (int indice = 0; indice < aparencia.getItemCount(); indice++) {
                    aparencia.setSelectedIndex(indice);
                    verificar(((JLabel) buscar(janela, "avatar")).getIcon().getIconWidth() == 96, "Avatar carregado");
                    verificar(((PainelCenaHeroi) buscar(janela, "cena")).temImagemCarregada(), "Cena carregada");
                }
                aparencia.setSelectedIndex(3); // Guerreiro
                ((JTextField) buscar(janela, "nome")).setText("Patrick");
                ((JButton) buscar(janela, "criar")).doClick();
                verificar(((JLabel) buscar(janela, "identidade")).getText().equals("Patrick"), "Criacao pela tela");
                verificar(!buscar(janela, "criar").isShowing(), "Criacao escondida apos iniciar");
                verificar(((JButton) buscar(janela, "abaDesafios")).isEnabled(), "Desafios liberados apos criar");
                ((JButton) buscar(janela, "ouvirTema")).doClick();
                verificar(!aparencia.isEnabled(), "Classe travada depois da criacao");
                verificar(((JLabel) buscar(janela, "classe")).getText().equals("Aprendiz de Guerreiro"), "Titulo de aprendiz da classe");
                verificar(((JLabel) buscar(janela, "especializacao")).getText().contains("Inicial"), "Avatar nao altera especializacao");
                capturar(janela, "out/janela-desktop.png");
                janela.setSize(940, 750);
                janela.validate();
                capturar(janela, "out/janela-compacta.png");
            } finally {
                janela.dispose();
            }

            Personagem personagem = new Personagem("Michael");
            personagem.ganharExperiencia(Trilha.BACKEND, 150);
            personagem.consumirEnergia(40);
            JanelaJogo perfil = new JanelaJogo(personagem);
            try {
                verificar(((JProgressBar) buscar(perfil, "energia")).getValue() == 60, "Energia do dominio");
                verificar(((JProgressBar) buscar(perfil, "xp")).getValue() == 50, "Progresso de nivel");
                verificar(((JLabel) buscar(perfil, "especializacao")).getText().contains("Backend"), "Afinidade do dominio");
                JButton descansar = (JButton) buscar(perfil, "descansar");
                verificar(descansar.isEnabled(), "Descanso disponivel");
                descansar.doClick();
                verificar(personagem.getEnergia() == 100, "Botao chama o dominio");
                verificar(((JProgressBar) buscar(perfil, "energia")).getValue() == 100, "Barra atualizada");
                verificar(!descansar.isEnabled(), "Descanso desabilitado com energia cheia");
            } finally {
                perfil.dispose();
            }

            // Verifica os 4 estados visuais da Arena de Batalha + som sem energia + cutscene final ao completar tudo
            List<Desafio> desafiosTeste = List.of(
                    new Quiz(
                            "Quiz POO",
                            Trilha.BACKEND,
                            100,
                            40,
                            "Qual pilar protege o estado interno do objeto?",
                            List.of("Heranca", "Encapsulamento", "Polimorfismo"),
                            1),
                    new Leitura(
                            "Leitura Frontend",
                            Trilha.FRONTEND,
                            100,
                            40,
                            "CSS separa apresentacao visual da estrutura HTML."));
            Personagem estudante = new Personagem("Aventureira");
            JanelaJogo jornada = new JanelaJogo(estudante, desafiosTeste);
            try {
                ((JButton) buscar(jornada, "botaoSom")).doClick(); // silencioso no teste
                jornada.setVisible(true);
                ((JButton) buscar(jornada, "abaDesafios")).doClick();
                PainelArenaMasmorra arena = (PainelArenaMasmorra) buscar(jornada, "arenaMasmorra");
                verificar(arena.getEstado() == PainelArenaMasmorra.EstadoCombate.EXPLORANDO, "Inicia explorando masmorra");

                JButton responder = (JButton) buscar(jornada, "responder");
                JButton proximo = (JButton) buscar(jornada, "proximo");
                JButton btnTrocar = (JButton) buscar(jornada, "trocarClasse");
                verificar(!btnTrocar.isEnabled(), "Troca de classe bloqueada antes de completar 100%");
                verificar(!jornada.trocarParaOrdem(4), "Metodo recusa troca antes do nivel maximo");
                JProgressBar barraEnergia = (JProgressBar) buscar(jornada, "energia");
                JProgressBar barraXp = (JProgressBar) buscar(jornada, "xp");

                responder.doClick();
                verificar(estudante.getEnergia() == 100, "Sem alternativa selecionada nao gasta energia");
                verificar(((JLabel) buscar(jornada, "resultadoDesafio")).getText().contains("alternativa"), "Aviso de resposta invalida");

                ((JToggleButton) buscar(jornada, "opcao1")).doClick();
                responder.doClick();
                verificar(estudante.getEnergia() == 60, "Erro no quiz consome energia");
                verificar(estudante.getExperienciaGeral() == 0, "Erro no quiz nao concede XP");
                verificar(barraEnergia.getValue() == 60, "Barra de energia reflete tentativa");
                verificar(arena.getEstado() == PainelArenaMasmorra.EstadoCombate.MONSTRO_ATACANDO, "Erro aciona golpe do monstro");

                ((JToggleButton) buscar(jornada, "opcao2")).doClick();
                verificar(arena.getEstado() == PainelArenaMasmorra.EstadoCombate.EXPLORANDO, "Nova tentativa reseta pose");
                responder.doClick();
                verificar(estudante.getEnergia() == 20, "Acerto consome energia");
                verificar(estudante.getExperienciaBackend() == 100, "Acerto concede XP Backend");
                verificar(estudante.getNivel() == 2, "Subiu para nivel 2");
                verificar(barraXp.getValue() == 0, "100 XP fecha ciclo da barra");
                verificar(!responder.isEnabled(), "Desafio concluido trava botao responder");
                verificar(arena.getEstado() == PainelArenaMasmorra.EstadoCombate.HEROI_ATACANDO, "Acerto aciona golpe do heroi");

                proximo.doClick();
                @SuppressWarnings("unchecked")
                JList<Desafio> lista = (JList<Desafio>) buscar(jornada, "listaDesafios");
                verificar(lista.getSelectedIndex() == 1, "Botao proximo avanca para pendente");
                verificar(responder.isEnabled(), "Segundo desafio disponivel");
                responder.doClick();
                verificar(estudante.getEnergia() == 20, "Energia insuficiente preserva saldo");
                verificar(((JLabel) buscar(jornada, "resultadoDesafio")).getText().contains("ENERGIA INSUFICIENTE"), "Exibe excecao de energia");

                ((JButton) buscar(jornada, "descansar")).doClick();
                PainelCutsceneFogueira fogueira = (PainelCutsceneFogueira) jornada.getGlassPane();
                verificar(fogueira.isVisible(), "Abre cutscene da fogueira ao descansar na janela visivel");
                JButton btnAticar = (JButton) buscar(fogueira, "aticarFogueira");
                btnAticar.doClick();
                verificar(estudante.getEnergia() == 20, "1o clique aquece brasa parcialmente");
                btnAticar.doClick();
                btnAticar.doClick();
                verificar(fogueira.isRecuperacaoConcluida(), "3o clique acende totalmente a fogueira");
                verificar(estudante.getEnergia() == 100, "Descansou para continuar em 100/100");
                capturar(jornada, "out/cutscene-fogueira.png");
                btnAticar.doClick(); // Clique em 'Levantar Renovado ->' fecha a fogueira
                verificar(!fogueira.isVisible(), "Fecha fogueira ao levantar renovado");
                responder.doClick();
                verificar(estudante.getExperienciaFrontend() == 100, "Leitura concedeu XP Frontend");
                verificar(((JLabel) buscar(jornada, "especializacao")).getText().contains("Fullstack"), "Evoluiu para Fullstack na tela");
                verificar(((JLabel) buscar(jornada, "especializacao")).getText().contains("MAX"), "Exibe marcador de Nivel Maximo");
                verificar(!proximo.isEnabled(), "Proximo desabilitado quando todos concluidos");
                verificar(arena.getEstado() == PainelArenaMasmorra.EstadoCombate.BOSS_DERROTADO, "Ultimo desafio derrota o Boss");

                // Verifica abertura automatica da Cutscene Anime de Golpe Final e transicao para a Consagracao
                PainelCutsceneGolpeFinal cutscene = (PainelCutsceneGolpeFinal) jornada.getGlassPane();
                verificar(cutscene.isVisible(), "Exibe cutscene anime de golpe final ao derrotar chefe");
                ((JButton) buscar(cutscene, "fecharGolpeFinal")).doClick();
                verificar(!cutscene.isVisible(), "Fecha cutscene de golpe final ao clicar em avancar");
                verificar(buscar(jornada, "cena").isShowing(), "Revela cena do heroi automaticamente apos golpe final do ultimo chefe");
                verificar(((JLabel) buscar(jornada, "classe")).getText().contains("Veterano"), "Titulo Veterano liberado ao completar tudo");
                verificar(((JTextArea) buscar(jornada, "descricaoHeroi")).getText().contains("Aventureira"), "Exibe historia personalizada com nome");

                // Verifica progressao sucessiva de Troca de Classe (1a MAX -> 2a Nivel 1 travada -> 2a MAX -> revisita 1a MAX)
                verificar(btnTrocar.isEnabled(), "Troca de classe desbloqueia ao completar 1a classe (1/6 MAX)");
                verificar(btnTrocar.getText().contains("1/6"), "Exibe contador 1/6 MAX");
                verificar(jornada.trocarParaOrdem(4), "Permite trocar para Bruxo apos 100% na 1a classe");
                verificar("Aprendiz de Bruxo".equals(((JLabel) buscar(jornada, "classe")).getText()), "2a classe inicia no Nivel 1");
                verificar(!btnTrocar.isEnabled(), "Troca trava novamente ate completar 100% da 2a classe");
                verificar(!jornada.trocarParaOrdem(5), "Impede pular para 3a classe sem concluir a 2a");

                // Completa 100% da 2a classe (Bruxo) -> desbloqueia 2/6 MAX!
                ((JButton) buscar(jornada, "abaDesafios")).doClick();
                ((JToggleButton) buscar(jornada, "opcao2")).doClick();
                responder.doClick();
                proximo.doClick();
                responder.doClick();
                ((JButton) buscar(cutscene, "fecharGolpeFinal")).doClick();
                verificar("Bruxo Veterano".equals(((JLabel) buscar(jornada, "classe")).getText()), "2a classe alcanca Veterano");
                verificar(btnTrocar.isEnabled() && btnTrocar.getText().contains("2/6"), "Desbloqueia 2/6 MAX sucessivamente");

                // Revisita a 1a classe ja consagrada e preserva seu Nivel Maximo
                verificar(jornada.trocarParaOrdem(0), "Permite revisitar 1a classe ja consagrada");
                verificar("Aventureiro Veterano".equals(((JLabel) buscar(jornada, "classe")).getText()), "Preserva estado MAX da 1a classe");
            } finally {
                jornada.dispose();
            }

            // Verifica campanha padrao de 3 masmorras: Nivel Maximo (5) e Cutscene SOMENTE ao concluir 10/10!
            Personagem heroiCampanha = new Personagem("Aegon");
            JanelaJogo campanha = new JanelaJogo(heroiCampanha);
            try {
                ((JButton) buscar(campanha, "botaoSom")).doClick();
                @SuppressWarnings("unchecked")
                JComboBox<String> comboOrdem = (JComboBox<String>) buscar(campanha, "aparencia");
                comboOrdem.setSelectedIndex(3); // Guerreiro
                campanha.setVisible(true);
                ((JButton) buscar(campanha, "abaDesafios")).doClick();
                PainelArenaMasmorra arena = (PainelArenaMasmorra) buscar(campanha, "arenaMasmorra");
                capturar(campanha, "out/arena-1-explorando.png");

                @SuppressWarnings("unchecked")
                JList<Desafio> lista = (JList<Desafio>) buscar(campanha, "listaDesafios");
                JButton responder = (JButton) buscar(campanha, "responder");
                JButton descansar = (JButton) buscar(campanha, "descansar");

                // Erro na Masmorra 1 -> Monstro hita o heroi
                lista.setSelectedIndex(1);
                ((JToggleButton) buscar(campanha, "opcao1")).doClick();
                responder.doClick();
                arena.concluirAnimacao();
                capturar(campanha, "out/arena-2-monstro-hitando.png");

                // Acerto na Masmorra 1 -> Heroi hita o monstro
                ((JToggleButton) buscar(campanha, "opcao2")).doClick();
                responder.doClick();
                arena.concluirAnimacao();
                capturar(campanha, "out/arena-3-heroi-hitando.png");

                // Conclui restante da Masmorra 1 (4/10 -> 200 XP = Nivel 3)
                descansarNaFogueira(campanha);
                lista.setSelectedIndex(0);
                responder.doClick();
                lista.setSelectedIndex(2);
                responder.doClick();
                lista.setSelectedIndex(3);
                ((JToggleButton) buscar(campanha, "opcao2")).doClick();
                responder.doClick();
                arena.concluirAnimacao();
                PainelCutsceneGolpeFinal cutsceneCampanha = (PainelCutsceneGolpeFinal) campanha.getGlassPane();
                verificar(cutsceneCampanha.isVisible(), "Golpe final anime abre ao vencer Boss 1");
                cutsceneCampanha.concluirAnimacao();
                capturar(campanha, "out/cutscene-golpefinal-boss1.png");
                ((JButton) buscar(cutsceneCampanha, "fecharGolpeFinal")).doClick();

                verificar(heroiCampanha.getNivel() == 3, "Fim da Masmorra 1 atinge Nivel 3");
                verificar(arena.getEstado() == PainelArenaMasmorra.EstadoCombate.BOSS_DERROTADO, "Boss 1 derrotado");
                verificar(!((JLabel) buscar(campanha, "classe")).getText().contains("Veterano"), "Sem cutscene veterana na Masmorra 1");
                capturar(campanha, "out/arena-4-boss1-derrotado.png");

                // Entra na Masmorra 2 e conclui (7/10 -> 300 XP = Nivel 4, ainda NAO e Nivel Maximo 5!)
                descansarNaFogueira(campanha);
                ((JButton) buscar(campanha, "masmorra2")).doClick();
                capturar(campanha, "out/arena-5-masmorra2.png");
                lista.setSelectedIndex(0);
                ((JToggleButton) buscar(campanha, "opcao2")).doClick();
                responder.doClick();
                lista.setSelectedIndex(1);
                ((JToggleButton) buscar(campanha, "opcao3")).doClick();
                responder.doClick();
                descansarNaFogueira(campanha);
                lista.setSelectedIndex(2);
                responder.doClick();
                cutsceneCampanha = (PainelCutsceneGolpeFinal) campanha.getGlassPane();
                verificar(cutsceneCampanha.isVisible(), "Golpe final anime abre ao vencer Boss 2");
                cutsceneCampanha.concluirAnimacao();
                capturar(campanha, "out/cutscene-golpefinal-boss2.png");
                ((JButton) buscar(cutsceneCampanha, "fecharGolpeFinal")).doClick();
                verificar(heroiCampanha.getNivel() == 4, "Fim da Masmorra 2 atinge Nivel 4 (abaixo do maximo)");
                verificar(!((JLabel) buscar(campanha, "classe")).getText().contains("Veterano"), "Sem cutscene veterana na Masmorra 2");

                // Entra na Masmorra 3 (Cidadela Fullstack): desafios 8 e 9 mantem Nivel 4 (370 XP)
                descansarNaFogueira(campanha);
                ((JButton) buscar(campanha, "masmorra3")).doClick();
                capturar(campanha, "out/arena-6-masmorra3-bossfinal.png");
                lista.setSelectedIndex(0);
                ((JToggleButton) buscar(campanha, "opcao2")).doClick();
                responder.doClick();
                lista.setSelectedIndex(1);
                ((JToggleButton) buscar(campanha, "opcao2")).doClick();
                responder.doClick();
                verificar(heroiCampanha.getNivel() == 4, "Com 9/10 desafios ainda permanece no Nivel 4 (370 XP)");
                verificar(!((JLabel) buscar(campanha, "classe")).getText().contains("Veterano"), "9/10 ainda nao libera Veterano");

                // 10o e ultimo desafio -> atinge Nivel 5 (MAXIMO = 400 XP), abre Golpe Final do Boss 3 e depois a Cutscene Final!
                descansarNaFogueira(campanha);
                lista.setSelectedIndex(2);
                ((JToggleButton) buscar(campanha, "opcao1")).doClick();
                responder.doClick();
                arena.concluirAnimacao();
                cutsceneCampanha = (PainelCutsceneGolpeFinal) campanha.getGlassPane();
                verificar(heroiCampanha.getNivel() == 5, "10/10 atinge exatamente o Nivel 5 (Maximo)");
                verificar(heroiCampanha.getExperienciaBackend() == 200 && heroiCampanha.getExperienciaFrontend() == 200,
                        "Equilibrio perfeito 200 Backend + 200 Frontend");
                verificar(arena.getEstado() == PainelArenaMasmorra.EstadoCombate.BOSS_DERROTADO, "Boss Final derrotado");
                verificar(cutsceneCampanha.isVisible(), "Golpe final anime abre ao vencer Boss Final");
                cutsceneCampanha.concluirAnimacao();
                capturar(campanha, "out/cutscene-golpefinal-boss3.png");

                // Ao fechar o Golpe Final do Boss 3, abre automaticamente o Salao do Heroi com a Cutscene Veterana!
                ((JButton) buscar(cutsceneCampanha, "fecharGolpeFinal")).doClick();
                verificar("Guerreiro Veterano".equals(((JLabel) buscar(campanha, "classe")).getText()),
                        "Cutscene Veterana liberada somente ao concluir 10/10");
                verificar(buscar(campanha, "cena").isShowing(), "Transiciona automaticamente para a Consagracao Final");
                verificar(((PainelCenaHeroi) buscar(campanha, "cena")).isModoSupremo(), "Cena entra no modo Supremo 16:9");
                verificar(((JLabel) buscar(campanha, "avatar")).getIcon().getIconWidth() == 108,
                        "Icone lateral evolui para a arte _action emoldurada");
                capturar(campanha, "out/cutscene-final-completa.png");
                campanha.setSize(1920, 1080);
                campanha.validate();
                capturar(campanha, "out/salao-supremo-1080p.png");

                // Verifica Final Secreto do Panteao das 6 Ordens (6/6 MAX) + Creditos Finais!
                campanha.acionarFinalSecretoApresentacao();
                PainelCutscenePanteao panteao = (PainelCutscenePanteao) campanha.getGlassPane();
                verificar(panteao.isVisible(), "Abre Final Secreto do Panteao ao dominar 6/6 Ordens");
                panteao.avancarCreditosParaCaptura();
                capturar(campanha, "out/panteao-6de6-1080p.png");
                ((JButton) buscar(panteao, "fecharPanteao")).doClick();
                verificar(!panteao.isVisible(), "Fecha Panteao e retorna ao Salao Lendario");
                verificar(((JButton) buscar(campanha, "trocarClasse")).getText().contains("6/6"),
                        "Botao exibe conquista suprema 6/6 Classes MAX");
            } finally {
                campanha.dispose();
            }

            // Verifica tambem que mesmo se um Personagem externo ja vier com muito XP mas sem concluir masmorras,
            // a cutscene Veterana NAO aparece antes de completar todos os desafios!
            Personagem semMasmorrasConcluidas = new Personagem("Sylas");
            semMasmorrasConcluidas.ganharExperiencia(Trilha.BACKEND, 500);
            JanelaJogo bloqueioCutscene = new JanelaJogo(semMasmorrasConcluidas);
            try {
                verificar(!((JLabel) buscar(bloqueioCutscene, "classe")).getText().contains("Veterano"),
                        "Nao mostra Veterano sem completar todas as masmorras");
            } finally {
                bloqueioCutscene.dispose();
            }
        });
        System.out.println("Todos os testes da janela passaram.");
    }

    private static void descansarNaFogueira(JanelaJogo janela) {
        JButton btnDescansar = (JButton) buscar(janela, "descansar");
        if (!btnDescansar.isEnabled()) {
            return;
        }
        btnDescansar.doClick();
        if (janela.getGlassPane() instanceof PainelCutsceneFogueira fogueira && fogueira.isVisible()) {
            JButton btnAticar = (JButton) buscar(fogueira, "aticarFogueira");
            btnAticar.doClick();
            btnAticar.doClick();
            btnAticar.doClick();
            btnAticar.doClick(); // Levantar Renovado ->
        }
    }

    private static Component buscar(Container pai, String nome) {
        for (Component componente : pai.getComponents()) {
            if (nome.equals(componente.getName())) {
                return componente;
            }
            if (componente instanceof Container container) {
                Component encontrado = buscar(container, nome);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }

    private static void capturar(JanelaJogo janela, String caminho) {
        File arquivo = new File(caminho);
        File pasta = arquivo.getParentFile();
        if (pasta != null && !pasta.exists()) {
            pasta.mkdirs();
        }
        BufferedImage imagem = new BufferedImage(janela.getWidth(), janela.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = imagem.createGraphics();
        janela.paint(graphics);
        graphics.dispose();
        try {
            ImageIO.write(imagem, "png", arquivo);
        } catch (IOException exception) {
            throw new IllegalStateException("Falha ao salvar captura", exception);
        }
    }

    private static void verificar(boolean condicao, String cenario) {
        if (!condicao) {
            throw new AssertionError("Falhou: " + cenario);
        }
    }
}
