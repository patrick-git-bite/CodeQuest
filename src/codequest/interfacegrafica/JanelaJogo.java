package codequest.interfacegrafica;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import codequest.dominio.Desafio;
import codequest.dominio.EnergiaEsgotadaException;
import codequest.dominio.Leitura;
import codequest.dominio.Masmorra;
import codequest.dominio.Personagem;
import codequest.dominio.PreRequisitoNaoAtendidoException;
import codequest.dominio.Quiz;
import codequest.dominio.RespostaInvalidaException;
import codequest.dominio.Trilha;

public final class JanelaJogo extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color FUNDO = new Color(25, 29, 27);
    private static final Color PAINEL = new Color(39, 36, 32);
    private static final Color PAINEL_INTERNO = new Color(31, 30, 27);
    private static final Color TEXTO = new Color(242, 232, 208);
    private static final Color TEXTO_SUAVE = new Color(190, 178, 152);
    private static final Color OURO = new Color(206, 171, 91);
    private static final Color BOTAO_VINHO = new Color(91, 43, 42);
    private static final Color BOTAO_ATIVO = new Color(128, 62, 52);
    private static final Color VERDE_FUNDO = new Color(34, 72, 52);
    private static final Color VERDE_BORDA = new Color(98, 196, 138);
    private static final Color ERRO_FUNDO = new Color(84, 34, 34);
    private static final Color ERRO_BORDA = new Color(228, 112, 98);
    private static final Color AVISO_FUNDO = new Color(76, 60, 28);

    private final String[] arquivos = {"aprendiz", "bardo", "paladino", "guerreiro", "warlock", "sorcerer"};
    private final JComboBox<String> aparencia = new JComboBox<>(
            new String[] {"Aventureiro", "Bardo", "Paladino", "Guerreiro", "Bruxo", "Feiticeiro"});
    private final JTextField nome = new JTextField(16);
    private final JLabel avatar = new JLabel("", SwingConstants.CENTER);
    private final PainelCenaHeroi cena = new PainelCenaHeroi();
    private final JLabel identidade = rotulo("Novo aventureiro", 22);
    private final JLabel especializacao = rotulo("Aprendiz", 16);
    private final JLabel bannerAscensao = rotulo("", 13);
    private final JLabel classe = rotulo("Aprendiz de Aventureiro", 24);
    private final JLabel tituloEpico = rotulo("", 15);
    private final JLabel fase = rotulo("O inicio de uma lenda", 15);
    private final JTextArea descricaoHeroi = new JTextArea(3, 36);
    private final JButton botaoContinuarJornada = new JButton("Continuar Masmorras ->");
    private final JButton botaoTrocarClasse = new JButton("Trocar Classe [Bloq.]");
    private final JLabel ordemFixa = rotulo("Aventureiro", 18);
    private final JLabel experiencia = rotulo("Backend: 0 XP | Frontend: 0 XP", 14);
    private final JProgressBar barraXp = new JProgressBar(0, 100);
    private final JProgressBar barraEnergia = new JProgressBar(0, 100);
    private final JButton descansar = new JButton("Descansar");
    private final JLabel mensagem = rotulo("", 14);
    private final JPanel cadastro = painel(new BorderLayout(8, 6));

    private final CardLayout cartoesCentro = new CardLayout();
    private final JPanel areaCartoes = painel(cartoesCentro);
    private final JButton abaHeroi = new JButton("Salao do Heroi");
    private final JButton abaDesafios = new JButton("Masmorras & Desafios");
    private final JButton botaoOuvirTema = new JButton("Ouvir Tema");
    private final JButton botaoSom = new JButton("Som: ON");
    private final JLabel contadorProgresso = rotulo("Concluidos: 0 / 0", 14);
    private final transient SomJogo somJogo = new SomJogo();
    private final PainelArenaMasmorra arenaMasmorra = new PainelArenaMasmorra();
    private final PainelCutsceneGolpeFinal cutsceneGolpeFinal = new PainelCutsceneGolpeFinal();
    private final PainelCutsceneFogueira cutsceneFogueira = new PainelCutsceneFogueira();
    private final PainelCutscenePanteao cutscenePanteao = new PainelCutscenePanteao();

    private final JPanel barraMasmorras = painel(new GridLayout(1, 0, 8, 0));
    private final transient List<JButton> botoesMasmorra = new ArrayList<>();
    private final JLabel rotuloListaDesafios = rotulo("DESAFIOS", 12);
    private final DefaultListModel<Desafio> modeloDesafios = new DefaultListModel<>();
    private final JList<Desafio> listaDesafios = new JList<>(modeloDesafios);
    private final JLabel badgeTipoTrilha = rotulo("", 12);
    private final JLabel badgeStatus = rotulo("", 12);
    private final JLabel tituloDesafio = rotulo("", 19);
    private final JLabel detalhesDesafio = rotulo("", 13);
    private final JTextArea textoAtividade = new JTextArea();
    private final JPanel painelOpcoes = new JPanel(new GridLayout(0, 1, 0, 5));
    private final ButtonGroup grupoOpcoes = new ButtonGroup();
    private final transient List<JToggleButton> botoesOpcoes = new ArrayList<>();
    private final transient Map<Desafio, Integer> indiceCorretoConhecido = new HashMap<>();
    private final JPanel faixaFeedback = new JPanel(new BorderLayout(10, 0));
    private final JLabel resultadoDesafio = rotulo("", 14);
    private final JButton responder = new JButton("Confirmar Resposta");
    private final JButton proximo = new JButton("Proximo ->");

    private record ProgressoOrdem(
            Personagem personagem,
            List<Masmorra> masmorras,
            Map<Desafio, Integer> respostasCorretas) {}

    private transient Personagem personagem;
    private final transient List<Masmorra> modeloMasmorrasBase;
    private transient List<Masmorra> masmorras;
    private final transient Map<Integer, ProgressoOrdem> progressosSalvos = new HashMap<>();
    private final transient Set<Integer> ordensDominadas = new HashSet<>();
    private int indiceMasmorraAtual;
    private boolean abaDesafiosAtiva;
    private boolean atualizandoLista;
    private boolean trocandoOrdemInternamente;
    private boolean panteaoJaExibido;
    private int ultimoIndiceErrado = -1;

    public JanelaJogo() {
        this(criarMasmorrasPadrao(), null);
    }

    public JanelaJogo(Personagem personagem) {
        this(criarMasmorrasPadrao(), personagem);
    }

    public JanelaJogo(Personagem personagem, List<Desafio> desafios) {
        this(embrulharEmMasmorraUnica(desafios), personagem);
    }

    public static JanelaJogo comMasmorras(Personagem personagem, List<Masmorra> masmorras) {
        return new JanelaJogo(masmorras, personagem);
    }

    private JanelaJogo(List<Masmorra> masmorras, Personagem personagem) {
        super("CodeQuest | Jornada do personagem");
        this.personagem = personagem;
        List<Masmorra> listaInicial = masmorras == null ? List.of() : List.copyOf(masmorras);
        this.modeloMasmorrasBase = listaInicial.stream().map(Masmorra::criarCopiaReiniciada).toList();
        this.masmorras = listaInicial;
        this.indiceMasmorraAtual = 0;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(940, 750));
        setSize(1200, 895);
        setLocationRelativeTo(null);

        JPanel conteudo = painel(new BorderLayout(16, 10));
        conteudo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO, 3), BorderFactory.createEmptyBorder(12, 18, 10, 18)));
        JPanel cabecalho = painel(new BorderLayout(8, 6));
        JLabel titulo = rotulo("CODEQUEST", 30);
        titulo.setForeground(OURO);
        cabecalho.add(titulo, BorderLayout.WEST);
        JLabel subtitulo = rotulo("CRONICAS DA ACADEMIA", 14);
        subtitulo.setHorizontalAlignment(SwingConstants.RIGHT);
        botaoOuvirTema.setName("ouvirTema");
        estilizarBotaoSecundario(botaoOuvirTema);
        botaoOuvirTema.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botaoOuvirTema.addActionListener(event -> tocarTemaAtual());

        botaoSom.setName("botaoSom");
        estilizarBotaoSecundario(botaoSom);
        botaoSom.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botaoSom.addActionListener(event -> {
            boolean ligado = somJogo.alternar();
            botaoSom.setText(ligado ? "Som: ON" : "Som: OFF");
            if (ligado && isShowing()) {
                sincronizarTrilhaMusicalFundo();
            }
        });
        JPanel controlesCabecalho = painel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controlesCabecalho.add(botaoOuvirTema);
        controlesCabecalho.add(botaoSom);
        controlesCabecalho.add(subtitulo);
        cabecalho.add(controlesCabecalho, BorderLayout.EAST);
        cabecalho.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, OURO),
                BorderFactory.createEmptyBorder(0, 0, 6, 0)));
        conteudo.add(cabecalho, BorderLayout.NORTH);

        JPanel centro = painel(new BorderLayout(16, 10));
        centro.add(criarPerfil(), BorderLayout.WEST);
        centro.add(criarAreaPrincipal(), BorderLayout.CENTER);
        conteudo.add(centro, BorderLayout.CENTER);

        JPanel rodape = painel(new BorderLayout(8, 6));
        nome.setName("nome");
        nome.setFont(new Font(Font.SERIF, Font.PLAIN, 18));
        nome.setBackground(PAINEL);
        nome.setForeground(TEXTO);
        nome.setCaretColor(OURO);
        nome.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        cadastro.add(rotulo("Nome do personagem", 13), BorderLayout.NORTH);
        cadastro.add(nome, BorderLayout.CENTER);
        JButton criar = new JButton("Criar personagem");
        estilizarBotao(criar);
        criar.setName("criar");
        criar.addActionListener(event -> criarPersonagem());
        cadastro.add(criar, BorderLayout.EAST);
        rodape.add(cadastro, BorderLayout.NORTH);
        mensagem.setName("mensagem");
        rodape.add(mensagem, BorderLayout.SOUTH);
        conteudo.add(rodape, BorderLayout.SOUTH);

        setContentPane(conteudo);
        setGlassPane(cutsceneGolpeFinal);
        arenaMasmorra.setAoClicarReplayFinalizador(() -> abrirCutsceneGolpeFinal(false, false));

        aparencia.addActionListener(event -> {
            if (trocandoOrdemInternamente) {
                return;
            }
            // Apenas atualiza o visual e a lore sem cortar a trilha sonora!
            // O som da classe toca somente ao confirmar em 'Criar personagem' (ou 'Ouvir Tema').
            atualizarImagens();
            sincronizarArenaMasmorra(false);
        });
        descansar.addActionListener(event -> iniciarDescansoNaFogueira());

        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                sincronizarTrilhaMusicalFundo();
            }
        });

        construirBotoesMasmorra();
        carregarListaDesafiosMasmorraAtual(0);
        atualizarAbas();
        atualizarPerfil();
        atualizarImagens();
        sincronizarArenaMasmorra(false);
        configurarAtalhosApresentacao();
    }

    private static List<Masmorra> embrulharEmMasmorraUnica(List<Desafio> desafios) {
        if (desafios == null || desafios.isEmpty()) {
            return List.of();
        }
        return List.of(new Masmorra("Masmorra de Treinamento", "Normal", 1, 0, desafios));
    }

    private JPanel criarAreaPrincipal() {
        JPanel principal = painel(new BorderLayout(0, 8));
        JPanel barraTopo = painel(new BorderLayout(10, 0));
        JPanel navegacao = painel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        abaHeroi.setName("abaHeroi");
        abaDesafios.setName("abaDesafios");
        abaHeroi.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        abaDesafios.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        abaHeroi.addActionListener(event -> alternarAba(false));
        abaDesafios.addActionListener(event -> alternarAba(true));
        navegacao.add(abaHeroi);
        navegacao.add(abaDesafios);
        barraTopo.add(navegacao, BorderLayout.WEST);

        contadorProgresso.setForeground(OURO);
        contadorProgresso.setHorizontalAlignment(SwingConstants.RIGHT);
        barraTopo.add(contadorProgresso, BorderLayout.EAST);
        principal.add(barraTopo, BorderLayout.NORTH);

        areaCartoes.add(criarPainelEstandarte(), "estandarte");
        areaCartoes.add(criarPainelDesafios(), "desafios");
        principal.add(areaCartoes, BorderLayout.CENTER);
        return principal;
    }

    private JPanel criarPainelEstandarte() {
        JPanel estandarte = painel(new BorderLayout(0, 8));

        JPanel topoHeroi = painel(new BorderLayout(0, 4));
        bannerAscensao.setName("bannerAscensao");
        bannerAscensao.setOpaque(true);
        bannerAscensao.setHorizontalAlignment(SwingConstants.CENTER);
        bannerAscensao.setFont(new Font(Font.SERIF, Font.BOLD, 13));
        bannerAscensao.setBackground(VERDE_FUNDO);
        bannerAscensao.setForeground(OURO);
        bannerAscensao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        bannerAscensao.setVisible(false);

        JPanel titulos = painel(new GridLayout(2, 1, 0, 1));
        classe.setName("classe");
        classe.setFont(new Font(Font.SERIF, Font.BOLD, 24));
        classe.setForeground(OURO);
        classe.setHorizontalAlignment(SwingConstants.CENTER);
        tituloEpico.setName("tituloEpico");
        tituloEpico.setFont(new Font(Font.SERIF, Font.ITALIC, 16));
        tituloEpico.setForeground(TEXTO_SUAVE);
        tituloEpico.setHorizontalAlignment(SwingConstants.CENTER);
        titulos.add(classe);
        titulos.add(tituloEpico);

        topoHeroi.add(bannerAscensao, BorderLayout.NORTH);
        topoHeroi.add(titulos, BorderLayout.CENTER);
        estandarte.add(topoHeroi, BorderLayout.NORTH);
        estandarte.add(cena, BorderLayout.CENTER);

        JPanel pergaminhoLore = new JPanel(new BorderLayout(12, 6));
        pergaminhoLore.setBackground(PAINEL);
        pergaminhoLore.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));

        fase.setFont(new Font(Font.SERIF, Font.BOLD, 14));
        fase.setForeground(OURO);
        fase.setHorizontalAlignment(SwingConstants.CENTER);
        pergaminhoLore.add(fase, BorderLayout.NORTH);

        descricaoHeroi.setName("descricaoHeroi");
        descricaoHeroi.setEditable(false);
        descricaoHeroi.setFocusable(false);
        descricaoHeroi.setLineWrap(true);
        descricaoHeroi.setWrapStyleWord(true);
        descricaoHeroi.setFont(new Font(Font.SERIF, Font.PLAIN, 15));
        descricaoHeroi.setBackground(PAINEL);
        descricaoHeroi.setForeground(TEXTO);
        pergaminhoLore.add(descricaoHeroi, BorderLayout.CENTER);

        botaoContinuarJornada.setName("continuarJornada");
        estilizarBotaoSecundario(botaoContinuarJornada);
        botaoContinuarJornada.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botaoContinuarJornada.setVisible(false);
        botaoContinuarJornada.addActionListener(event -> {
            selecionarProximoPendente();
            alternarAba(true);
        });
        JPanel barraBotaoLore = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        barraBotaoLore.setBackground(PAINEL);
        barraBotaoLore.add(botaoContinuarJornada);
        pergaminhoLore.add(barraBotaoLore, BorderLayout.EAST);

        estandarte.add(pergaminhoLore, BorderLayout.SOUTH);
        return estandarte;
    }

    private void alternarAba(boolean mostrarDesafios) {
        this.abaDesafiosAtiva = mostrarDesafios;
        atualizarAbas();
        if (mostrarDesafios) {
            atualizarBotoesMasmorra();
            sincronizarArenaMasmorra(true);
            atualizarDesafioSelecionado(true);
            cartoesCentro.show(areaCartoes, "desafios");
        } else {
            atualizarImagens();
            cartoesCentro.show(areaCartoes, "estandarte");
        }
        if (isShowing()) {
            sincronizarTrilhaMusicalFundo();
        }
        areaCartoes.revalidate();
        areaCartoes.repaint();
    }

    private void sincronizarTrilhaMusicalFundo() {
        if (abaDesafiosAtiva) {
            somJogo.iniciarAmbienteMasmorra(indiceMasmorraAtual);
        } else {
            somJogo.iniciarTrilhaSalao(jornadaCompleta());
        }
    }

    private void atualizarAbas() {
        estilizarAba(abaHeroi, !abaDesafiosAtiva);
        estilizarAba(abaDesafios, abaDesafiosAtiva);
    }

    private JPanel criarPainelDesafios() {
        JPanel raizDesafios = painel(new BorderLayout(0, 8));

        JPanel topoMasmorraEArena = painel(new BorderLayout(0, 6));
        JPanel secaoMasmorras = painel(new BorderLayout(0, 3));
        JLabel rotuloMasmorras = rotulo("MASMORRAS DA ACADEMIA (SELECIONE PARA EXPLORAR)", 12);
        rotuloMasmorras.setForeground(OURO);
        secaoMasmorras.add(rotuloMasmorras, BorderLayout.NORTH);
        barraMasmorras.setName("barraMasmorras");
        secaoMasmorras.add(barraMasmorras, BorderLayout.CENTER);
        topoMasmorraEArena.add(secaoMasmorras, BorderLayout.NORTH);
        topoMasmorraEArena.add(arenaMasmorra, BorderLayout.CENTER);
        raizDesafios.add(topoMasmorraEArena, BorderLayout.NORTH);

        JPanel container = painel(new BorderLayout(12, 0));

        JPanel colunaLista = painel(new BorderLayout(0, 4));
        colunaLista.setPreferredSize(new Dimension(222, 320));
        rotuloListaDesafios.setForeground(OURO);
        colunaLista.add(rotuloListaDesafios, BorderLayout.NORTH);

        listaDesafios.setName("listaDesafios");
        listaDesafios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaDesafios.setBackground(PAINEL_INTERNO);
        listaDesafios.setForeground(TEXTO);
        listaDesafios.setFixedCellHeight(54);
        listaDesafios.setCellRenderer(this::renderizarItemDesafio);
        listaDesafios.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && !atualizandoLista) {
                ultimoIndiceErrado = -1;
                sincronizarArenaMasmorra(false);
                atualizarDesafioSelecionado(true);
            }
        });
        JScrollPane rolagemLista = new JScrollPane(listaDesafios);
        rolagemLista.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rolagemLista.setBorder(BorderFactory.createLineBorder(OURO));
        estilizarRolagem(rolagemLista);
        colunaLista.add(rolagemLista, BorderLayout.CENTER);
        container.add(colunaLista, BorderLayout.WEST);

        JPanel cartao = new JPanel(new BorderLayout(0, 8));
        cartao.setBackground(PAINEL);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO), BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JPanel cabecalhoAtividade = new JPanel(new BorderLayout(0, 4));
        cabecalhoAtividade.setBackground(PAINEL);
        JPanel linhaBadges = new JPanel(new BorderLayout(8, 0));
        linhaBadges.setBackground(PAINEL);
        badgeTipoTrilha.setOpaque(true);
        badgeTipoTrilha.setFont(new Font(Font.SERIF, Font.BOLD, 12));
        badgeTipoTrilha.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        badgeStatus.setOpaque(true);
        badgeStatus.setFont(new Font(Font.SERIF, Font.BOLD, 12));
        badgeStatus.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        linhaBadges.add(badgeTipoTrilha, BorderLayout.WEST);
        linhaBadges.add(badgeStatus, BorderLayout.EAST);

        JPanel blocoTitulo = new JPanel(new GridLayout(2, 1, 0, 1));
        blocoTitulo.setBackground(PAINEL);
        tituloDesafio.setName("tituloDesafio");
        tituloDesafio.setFont(new Font(Font.SERIF, Font.BOLD, 19));
        tituloDesafio.setForeground(OURO);
        detalhesDesafio.setName("detalhesDesafio");
        detalhesDesafio.setForeground(TEXTO_SUAVE);
        blocoTitulo.add(tituloDesafio);
        blocoTitulo.add(detalhesDesafio);

        cabecalhoAtividade.add(linhaBadges, BorderLayout.NORTH);
        cabecalhoAtividade.add(blocoTitulo, BorderLayout.CENTER);
        cabecalhoAtividade.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(90, 78, 52)),
                BorderFactory.createEmptyBorder(0, 0, 6, 0)));
        cartao.add(cabecalhoAtividade, BorderLayout.NORTH);

        JPanel conteudoRolavel = new JPanel(new BorderLayout(0, 8));
        conteudoRolavel.setBackground(PAINEL);

        textoAtividade.setName("textoAtividade");
        textoAtividade.setEditable(false);
        textoAtividade.setLineWrap(true);
        textoAtividade.setWrapStyleWord(true);
        textoAtividade.setFont(new Font(Font.SERIF, Font.PLAIN, 16));
        textoAtividade.setBackground(PAINEL_INTERNO);
        textoAtividade.setForeground(TEXTO);
        textoAtividade.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(110, 92, 56)),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        conteudoRolavel.add(textoAtividade, BorderLayout.NORTH);

        JPanel envoltorioOpcoes = new JPanel(new BorderLayout());
        envoltorioOpcoes.setBackground(PAINEL);
        painelOpcoes.setName("painelOpcoes");
        painelOpcoes.setBackground(PAINEL);
        envoltorioOpcoes.add(painelOpcoes, BorderLayout.NORTH);
        conteudoRolavel.add(envoltorioOpcoes, BorderLayout.CENTER);

        JScrollPane rolagemMiolo = new JScrollPane(conteudoRolavel);
        rolagemMiolo.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rolagemMiolo.setBorder(BorderFactory.createEmptyBorder());
        rolagemMiolo.getViewport().setBackground(PAINEL);
        estilizarRolagem(rolagemMiolo);
        cartao.add(rolagemMiolo, BorderLayout.CENTER);

        JPanel rodapeAtividade = new JPanel(new BorderLayout(0, 6));
        rodapeAtividade.setBackground(PAINEL);

        faixaFeedback.setBackground(PAINEL_INTERNO);
        faixaFeedback.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        resultadoDesafio.setName("resultadoDesafio");
        resultadoDesafio.setFont(new Font(Font.SERIF, Font.BOLD, 13));
        faixaFeedback.add(resultadoDesafio, BorderLayout.CENTER);
        rodapeAtividade.add(faixaFeedback, BorderLayout.NORTH);

        JPanel botoesAcao = new JPanel(new BorderLayout(8, 0));
        botoesAcao.setBackground(PAINEL);
        responder.setName("responder");
        estilizarBotao(responder);
        responder.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        responder.addActionListener(event -> executarDesafioSelecionado());
        botoesAcao.add(responder, BorderLayout.CENTER);

        proximo.setName("proximo");
        estilizarBotaoSecundario(proximo);
        proximo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        proximo.addActionListener(event -> selecionarProximoPendente());
        botoesAcao.add(proximo, BorderLayout.EAST);
        rodapeAtividade.add(botoesAcao, BorderLayout.SOUTH);

        cartao.add(rodapeAtividade, BorderLayout.SOUTH);
        container.add(cartao, BorderLayout.CENTER);
        raizDesafios.add(container, BorderLayout.CENTER);
        return raizDesafios;
    }

    private void construirBotoesMasmorra() {
        barraMasmorras.removeAll();
        botoesMasmorra.clear();
        for (int i = 0; i < masmorras.size(); i++) {
            final int indice = i;
            JButton botao = new JButton();
            botao.setName("masmorra" + (i + 1));
            botao.setFocusPainted(false);
            botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            botao.addActionListener(event -> tentarSelecionarMasmorra(indice, true));
            botoesMasmorra.add(botao);
            barraMasmorras.add(botao);
        }
        barraMasmorras.getParent().setVisible(!masmorras.isEmpty());
        atualizarBotoesMasmorra();
    }

    private void atualizarBotoesMasmorra() {
        for (int i = 0; i < botoesMasmorra.size(); i++) {
            Masmorra masmorra = masmorras.get(i);
            JButton botao = botoesMasmorra.get(i);
            boolean selecionada = i == indiceMasmorraAtual;
            boolean concluida = masmorra.isConcluida();
            boolean liberada = personagem != null && masmorra.permissaoEntrada(personagem);
            int feitos = masmorra.getQtdDesafiosConcluidos();
            int total = masmorra.getDesafios().size();

            String prefixo = concluida
                    ? "[OK] "
                    : (personagem != null && !liberada ? "[Niv." + masmorra.getNivelMinimo() + "] " : "");
            botao.setText(prefixo + masmorra.getNome() + " (" + feitos + "/" + total + ")");
            botao.setToolTipText("Dificuldade: " + masmorra.getDificuldade()
                    + " | Nivel min.: " + masmorra.getNivelMinimo()
                    + " | Energia min.: " + masmorra.getEnergiaMinima());
            botao.setFont(new Font(Font.SERIF, Font.BOLD, 13));

            if (selecionada) {
                botao.setBackground(BOTAO_ATIVO);
                botao.setForeground(concluida ? VERDE_BORDA : OURO);
                botao.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(concluida ? VERDE_BORDA : OURO, 2),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)));
            } else if (concluida) {
                botao.setBackground(VERDE_FUNDO);
                botao.setForeground(VERDE_BORDA);
                botao.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(VERDE_BORDA, 1),
                        BorderFactory.createEmptyBorder(7, 9, 7, 9)));
            } else if (personagem != null && !liberada) {
                botao.setBackground(PAINEL_INTERNO);
                botao.setForeground(new Color(145, 135, 118));
                botao.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(75, 68, 56), 1),
                        BorderFactory.createEmptyBorder(7, 9, 7, 9)));
            } else {
                botao.setBackground(PAINEL);
                botao.setForeground(TEXTO);
                botao.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(110, 92, 56), 1),
                        BorderFactory.createEmptyBorder(7, 9, 7, 9)));
            }
        }
    }

    private boolean tentarSelecionarMasmorra(int indice, boolean tocarSomPorta) {
        if (indice < 0 || indice >= masmorras.size()) {
            return false;
        }
        Masmorra alvo = masmorras.get(indice);
        if (personagem != null) {
            try {
                alvo.validarEntrada(personagem);
            } catch (PreRequisitoNaoAtendidoException exception) {
                if (isShowing()) {
                    if (personagem.getNivel() >= alvo.getNivelMinimo()
                            && personagem.getEnergia() < alvo.getEnergiaMinima()) {
                        somJogo.tocarSemEnergia();
                    } else {
                        somJogo.tocarMasmorraBloqueada();
                    }
                }
                definirFeedback(exception.getMessage(), ERRO_FUNDO, ERRO_BORDA);
                mensagem.setText(exception.getMessage());
                return false;
            }
        }
        boolean mudou = this.indiceMasmorraAtual != indice;
        this.indiceMasmorraAtual = indice;
        this.ultimoIndiceErrado = -1;
        carregarListaDesafiosMasmorraAtual(0);
        atualizarBotoesMasmorra();
        sincronizarArenaMasmorra(false);
        if (abaDesafiosAtiva && isShowing()) {
            somJogo.iniciarAmbienteMasmorra(indiceMasmorraAtual);
            if (mudou && tocarSomPorta) {
                somJogo.tocarEntrarMasmorra();
            }
        }
        definirFeedback(
                "Explorando " + alvo.getNome() + " (Dificuldade: " + alvo.getDificuldade()
                        + " | Nivel min.: " + alvo.getNivelMinimo() + ").",
                PAINEL_INTERNO,
                OURO);
        return true;
    }

    private void sincronizarArenaMasmorra(boolean manterEstadoCombateRecente) {
        int idxOrdem = aparencia.getSelectedIndex();
        String arquivoClasse = arquivos[idxOrdem];
        String nomeOrdem = (String) aparencia.getSelectedItem();
        int nivel = personagem == null ? 1 : personagem.getNivel();
        String retrato = nivel < 3 ? "aprendiz" : arquivoClasse;
        String nomeHeroi = personagem == null ? "Aventureiro" : personagem.getNome();

        if (masmorras.isEmpty()) {
            arenaMasmorra.atualizarCena(0, "Masmorra", arquivoClasse, retrato, nomeHeroi, nomeOrdem, nivel, 1, 1, false);
            return;
        }
        Masmorra atual = masmorras.get(indiceMasmorraAtual);
        int total = atual.getDesafios().size();
        int restantes = Math.max(0, total - atual.getQtdDesafiosConcluidos());
        arenaMasmorra.atualizarCena(
                indiceMasmorraAtual,
                atual.getNome(),
                arquivoClasse,
                retrato,
                nomeHeroi,
                nomeOrdem,
                nivel,
                restantes,
                total,
                manterEstadoCombateRecente);
    }

    private Component renderizarItemDesafio(
            JList<? extends Desafio> lista, Desafio desafio, int indice, boolean selecionado, boolean foco) {
        JPanel item = new JPanel(new BorderLayout(4, 2));
        item.setOpaque(true);
        item.setBackground(selecionado ? BOTAO_VINHO : (indice % 2 == 0 ? PAINEL : PAINEL_INTERNO));
        item.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, selecionado ? 4 : 0, 1, 0, selecionado ? OURO : new Color(65, 58, 48)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        String icone = desafio.isConcluido() ? "[OK] " : (indice + 1) + ". ";
        JLabel nomeItem = rotulo(icone + desafio.getTituloDesafio(), 13);
        nomeItem.setFont(new Font(Font.SERIF, Font.BOLD, 13));
        nomeItem.setForeground(desafio.isConcluido() ? VERDE_BORDA : (selecionado ? OURO : TEXTO));

        String tipo = desafio instanceof Quiz ? "Quiz" : "Leitura";
        JLabel meta = rotulo(
                tipo + " • " + nomeTrilha(desafio.getTrilha()) + " • +" + desafio.getRecompensaXp() + " XP",
                12);
        meta.setForeground(TEXTO_SUAVE);

        item.add(nomeItem, BorderLayout.NORTH);
        item.add(meta, BorderLayout.SOUTH);
        return item;
    }

    private JPanel criarPerfil() {
        JPanel perfil = painel(new BorderLayout(0, 12));
        perfil.setBackground(PAINEL);
        perfil.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO), BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        perfil.setPreferredSize(new Dimension(265, 480));
        aparencia.setName("aparencia");
        estilizarCombo(aparencia);
        avatar.setName("avatar");
        identidade.setName("identidade");
        especializacao.setName("especializacao");
        barraXp.setName("xp");
        barraEnergia.setName("energia");
        descansar.setName("descansar");
        barraXp.setStringPainted(true);
        barraXp.setForeground(OURO);
        barraEnergia.setStringPainted(true);
        barraEnergia.setForeground(new Color(70, 135, 104));
        estilizarBarra(barraXp);
        estilizarBarra(barraEnergia);
        estilizarBotao(descansar);
        JPanel retrato = painel(new BorderLayout(0, 6));
        avatar.setPreferredSize(new Dimension(112, 112));
        JPanel escolha = painel(new BorderLayout(0, 4));
        escolha.add(rotulo("ORDEM DO AVENTUREIRO", 12), BorderLayout.NORTH);
        escolha.add(aparencia, BorderLayout.CENTER);

        JPanel painelOrdemPosCriacao = painel(new BorderLayout(0, 4));
        ordemFixa.setForeground(OURO);
        botaoTrocarClasse.setName("trocarClasse");
        botaoTrocarClasse.setFont(new Font(Font.SERIF, Font.BOLD, 12));
        botaoTrocarClasse.setFocusPainted(false);
        botaoTrocarClasse.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botaoTrocarClasse.addActionListener(event -> abrirSeletorTrocaClasse());
        painelOrdemPosCriacao.add(ordemFixa, BorderLayout.NORTH);
        painelOrdemPosCriacao.add(botaoTrocarClasse, BorderLayout.SOUTH);

        escolha.add(painelOrdemPosCriacao, BorderLayout.SOUTH);
        retrato.add(escolha, BorderLayout.NORTH);
        retrato.add(avatar, BorderLayout.CENTER);
        perfil.add(retrato, BorderLayout.NORTH);
        JPanel atributos = painel(new GridLayout(6, 1, 0, 6));
        atributos.add(identidade);
        atributos.add(especializacao);
        atributos.add(barraXp);
        atributos.add(experiencia);
        atributos.add(barraEnergia);
        atributos.add(descansar);
        perfil.add(atributos, BorderLayout.CENTER);
        return perfil;
    }

    private void criarPersonagem() {
        try {
            personagem = new Personagem(nome.getText());
            atualizarPerfil();
            atualizarBotoesMasmorra();
            sincronizarArenaMasmorra(false);
            atualizarDesafioSelecionado(true);
            if (isShowing()) {
                somJogo.definirTrilhaDesejada(SomJogo.TRILHA_SALAO);
                somJogo.tocarInicio(arquivos[aparencia.getSelectedIndex()]);
            }
            mensagem.setText("Personagem criado! Abra 'Masmorras & Desafios' no topo para iniciar sua jornada.");
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Nome invalido", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void tocarTemaAtual() {
        String prefixo = arquivos[aparencia.getSelectedIndex()];
        if (personagem == null) {
            somJogo.tocarPrevia(prefixo);
            return;
        }
        if (jornadaCompleta()) {
            somJogo.tocarVeterano(prefixo);
        } else if (personagem.getNivel() >= 3) {
            somJogo.tocarOrdem(prefixo);
        } else {
            somJogo.tocarInicio(prefixo);
        }
    }

    private void iniciarDescansoNaFogueira() {
        if (this.personagem == null || this.personagem.getEnergia() >= 100) {
            return;
        }
        // Em execucao sem tela aberta (testes unitarios de dominio/perfil), aplica direto
        if (!isShowing()) {
            concluirRecuperacaoEnergia();
            return;
        }
        int indiceOrdem = aparencia.getSelectedIndex();
        String arquivoClasse = arquivos[indiceOrdem];
        String retratoFogueira = (personagem.getNivel() < 3 && !jornadaCompleta()) ? "aprendiz" : arquivoClasse;
        String nomeOrdem = (String) aparencia.getSelectedItem();

        somJogo.iniciarAmbienteFogueira();
        setGlassPane(cutsceneFogueira);
        cutsceneFogueira.setBounds(0, 0, getRootPane().getWidth(), getRootPane().getHeight());
        cutsceneFogueira.exibir(
                retratoFogueira,
                personagem.getNome(),
                nomeOrdem,
                personagem.getEnergia(),
                somJogo::tocarAticarBrasa,
                this::concluirRecuperacaoEnergia,
                () -> {
                    if (isShowing()) {
                        sincronizarTrilhaMusicalFundo();
                    }
                });
        getRootPane().validate();
    }

    private void concluirRecuperacaoEnergia() {
        if (this.personagem == null) {
            return;
        }
        this.personagem.descansar();
        atualizarPerfil();
        atualizarBotoesMasmorra();
        sincronizarArenaMasmorra(false);
        definirFeedback("Energia restaurada em 100/100 na fogueira! Continue explorando as masmorras.", VERDE_FUNDO, VERDE_BORDA);
        mensagem.setText("Energia recuperada no acampamento da floresta. Sua jornada continua!");
    }

    @Override
    public void dispose() {
        cutsceneGolpeFinal.encerrar();
        cutsceneFogueira.encerrar();
        cutscenePanteao.encerrar();
        cena.encerrar();
        arenaMasmorra.encerrar();
        somJogo.encerrarTudo();
        super.dispose();
    }

    private List<Desafio> desafiosDaMasmorraAtual() {
        if (masmorras.isEmpty() || indiceMasmorraAtual < 0 || indiceMasmorraAtual >= masmorras.size()) {
            return List.of();
        }
        return masmorras.get(indiceMasmorraAtual).getDesafios();
    }

    private void carregarListaDesafiosMasmorraAtual(int indiceSelecionado) {
        List<Desafio> atuais = desafiosDaMasmorraAtual();
        atualizandoLista = true;
        try {
            modeloDesafios.clear();
            for (Desafio desafio : atuais) {
                modeloDesafios.addElement(desafio);
            }
            if (!masmorras.isEmpty()) {
                Masmorra atual = masmorras.get(indiceMasmorraAtual);
                rotuloListaDesafios.setText(atual.getNome().toUpperCase() + " (" + atual.getDificuldade() + ")");
            } else {
                rotuloListaDesafios.setText("DESAFIOS (0)");
            }
            if (!atuais.isEmpty() && indiceSelecionado >= 0 && indiceSelecionado < atuais.size()) {
                listaDesafios.setSelectedIndex(indiceSelecionado);
            }
        } finally {
            atualizandoLista = false;
        }
        atualizarContadorProgresso();
        atualizarDesafioSelecionado(true);
    }

    private int totalDesafiosGlobal() {
        return masmorras.stream().mapToInt(m -> m.getDesafios().size()).sum();
    }

    private int contarConcluidosGlobal() {
        return masmorras.stream().mapToInt(Masmorra::getQtdDesafiosConcluidos).sum();
    }

    private long contarMasmorrasConcluidas() {
        return masmorras.stream().filter(Masmorra::isConcluida).count();
    }

    private boolean jornadaCompleta() {
        int total = totalDesafiosGlobal();
        return personagem != null && total > 0 && contarConcluidosGlobal() == total;
    }

    private void atualizarContadorProgresso() {
        int concluidos = contarConcluidosGlobal();
        int total = totalDesafiosGlobal();
        if (masmorras.size() > 1) {
            contadorProgresso.setText("Masmorras: " + contarMasmorrasConcluidas() + "/" + masmorras.size()
                    + "  |  Desafios: " + concluidos + "/" + total);
        } else {
            contadorProgresso.setText("Concluidos: " + concluidos + " / " + total);
        }
        proximo.setEnabled(personagem != null && concluidos < total);
    }

    private void selecionarProximoPendente() {
        List<Desafio> atuais = desafiosDaMasmorraAtual();
        int atual = Math.max(0, listaDesafios.getSelectedIndex());
        for (int deslocamento = 1; deslocamento <= atuais.size(); deslocamento++) {
            int candidato = (atual + deslocamento) % atuais.size();
            if (!atuais.get(candidato).isConcluido()) {
                listaDesafios.setSelectedIndex(candidato);
                listaDesafios.ensureIndexIsVisible(candidato);
                return;
            }
        }
        for (int m = 0; m < masmorras.size(); m++) {
            Masmorra candidata = masmorras.get(m);
            if (!candidata.isConcluida() && (personagem == null || candidata.permissaoEntrada(personagem))) {
                if (tentarSelecionarMasmorra(m, true)) {
                    List<Desafio> novos = desafiosDaMasmorraAtual();
                    for (int j = 0; j < novos.size(); j++) {
                        if (!novos.get(j).isConcluido()) {
                            listaDesafios.setSelectedIndex(j);
                            return;
                        }
                    }
                }
            }
        }
    }

    private void atualizarDesafioSelecionado(boolean resetarMensagemPadrao) {
        painelOpcoes.removeAll();
        grupoOpcoes.clearSelection();
        botoesOpcoes.clear();

        Desafio desafio = listaDesafios.getSelectedValue();
        if (desafio == null) {
            tituloDesafio.setText("Nenhum desafio disponivel");
            detalhesDesafio.setText("");
            textoAtividade.setText("");
            responder.setEnabled(false);
            validate();
            repaint();
            return;
        }

        String tipo = desafio instanceof Quiz ? "QUIZ DE MULTIPLA ESCOLHA" : "PERGAMINHO DE LEITURA";
        badgeTipoTrilha.setText(tipo + "  •  " + nomeTrilha(desafio.getTrilha()).toUpperCase());
        badgeTipoTrilha.setBackground(desafio.getTrilha() == Trilha.BACKEND ? new Color(46, 58, 78) : new Color(74, 48, 72));
        badgeTipoTrilha.setForeground(OURO);

        if (desafio.isConcluido()) {
            badgeStatus.setText("CONCLUIDO");
            badgeStatus.setBackground(VERDE_FUNDO);
            badgeStatus.setForeground(VERDE_BORDA);
        } else {
            badgeStatus.setText("DISPONIVEL");
            badgeStatus.setBackground(AVISO_FUNDO);
            badgeStatus.setForeground(OURO);
        }

        tituloDesafio.setText(desafio.getTituloDesafio());
        detalhesDesafio.setText("Recompensa: +" + desafio.getRecompensaXp() + " XP em " + nomeTrilha(desafio.getTrilha())
                + "  |  Custo: -" + desafio.getCustoEnergia() + " Energia");

        boolean disponivel = personagem != null && !desafio.isConcluido();
        char[] letras = {'A', 'B', 'C', 'D', 'E', 'F'};

        if (desafio instanceof Quiz quiz) {
            textoAtividade.setText(quiz.getEnunciado());
            Integer indiceCorreto = indiceCorretoConhecido.get(desafio);
            List<String> alternativas = quiz.getAlternativas();
            for (int i = 0; i < alternativas.size(); i++) {
                char letra = i < letras.length ? letras[i] : (char) ('1' + i);
                String prefixo = indiceCorreto != null && indiceCorreto == i ? "[CORRETA]  " : "";
                JToggleButton botaoOpcao = new JToggleButton(prefixo + letra + ")  " + alternativas.get(i)) {
                    private static final long serialVersionUID = 1L;

                    @Override
                    protected void paintComponent(Graphics graphics) {
                        graphics.setColor(getBackground());
                        graphics.fillRect(0, 0, getWidth(), getHeight());
                        super.paintComponent(graphics);
                    }
                };
                botaoOpcao.setContentAreaFilled(false);
                botaoOpcao.setOpaque(false);
                botaoOpcao.setName("opcao" + (i + 1));
                botaoOpcao.setHorizontalAlignment(SwingConstants.LEFT);
                botaoOpcao.setFocusPainted(false);
                botaoOpcao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                botaoOpcao.setFont(new Font(Font.SERIF, Font.PLAIN, 15));
                botaoOpcao.setEnabled(disponivel);
                botaoOpcao.addActionListener(event -> {
                    ultimoIndiceErrado = -1;
                    sincronizarArenaMasmorra(false);
                    estilizarOpcoesQuiz(desafio);
                });
                grupoOpcoes.add(botaoOpcao);
                botoesOpcoes.add(botaoOpcao);
                painelOpcoes.add(botaoOpcao);
            }
            estilizarOpcoesQuiz(desafio);
            responder.setText(desafio.isConcluido() ? "Quiz ja concluido" : "Confirmar Resposta");
        } else if (desafio instanceof Leitura leitura) {
            textoAtividade.setText(leitura.getConteudo());
            JPanel caixaDica = new JPanel(new BorderLayout());
            caixaDica.setBackground(desafio.isConcluido() ? VERDE_FUNDO : PAINEL_INTERNO);
            caixaDica.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(desafio.isConcluido() ? VERDE_BORDA : new Color(90, 78, 52)),
                    BorderFactory.createEmptyBorder(9, 12, 9, 12)));
            JLabel instrucao = rotulo(
                    desafio.isConcluido()
                            ? "<html>Leitura concluida! Clique em <b>Proximo -&gt;</b> para avancar na masmorra.</html>"
                            : "<html>Leia o pergaminho acima e clique em <b>Concluir Leitura</b> para golpear o chefe (+"
                                    + desafio.getRecompensaXp() + " XP).</html>",
                    14);
            instrucao.setForeground(desafio.isConcluido() ? TEXTO : OURO);
            caixaDica.add(instrucao, BorderLayout.CENTER);
            painelOpcoes.add(caixaDica);
            responder.setText(desafio.isConcluido() ? "Leitura ja concluida" : "Concluir Leitura");
        }

        if (resetarMensagemPadrao) {
            if (desafio.isConcluido()) {
                definirFeedback(
                        "Desafio concluido! Recompensa de +" + desafio.getRecompensaXp()
                                + " XP recebida. Use 'Proximo ->' para avancar.",
                        VERDE_FUNDO,
                        VERDE_BORDA);
            } else {
                definirFeedback(
                        "Pronto para atacar! Acertando voce causa dano no chefe e ganha +" + desafio.getRecompensaXp() + " XP.",
                        PAINEL_INTERNO,
                        OURO);
            }
        }

        textoAtividade.setCaretPosition(0);
        responder.setEnabled(disponivel);
        validate();
        repaint();
    }

    private void estilizarOpcoesQuiz(Desafio desafio) {
        Integer indiceCorreto = indiceCorretoConhecido.get(desafio);
        boolean concluido = desafio.isConcluido();
        for (int i = 0; i < botoesOpcoes.size(); i++) {
            JToggleButton botao = botoesOpcoes.get(i);
            if (concluido && indiceCorreto != null && indiceCorreto == i) {
                botao.setBackground(VERDE_FUNDO);
                botao.setForeground(VERDE_BORDA);
                botao.setFont(new Font(Font.SERIF, Font.BOLD, 15));
                botao.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(VERDE_BORDA, 2),
                        BorderFactory.createEmptyBorder(6, 12, 6, 12)));
            } else if (concluido) {
                botao.setBackground(PAINEL_INTERNO);
                botao.setForeground(TEXTO_SUAVE);
                botao.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(75, 68, 56)),
                        BorderFactory.createEmptyBorder(7, 13, 7, 13)));
            } else if (i == ultimoIndiceErrado) {
                botao.setBackground(ERRO_FUNDO);
                botao.setForeground(TEXTO);
                botao.setFont(new Font(Font.SERIF, Font.BOLD, 15));
                botao.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ERRO_BORDA, 2),
                        BorderFactory.createEmptyBorder(6, 12, 6, 12)));
            } else if (botao.isSelected()) {
                botao.setBackground(BOTAO_ATIVO);
                botao.setForeground(OURO);
                botao.setFont(new Font(Font.SERIF, Font.BOLD, 15));
                botao.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(OURO, 2),
                        BorderFactory.createEmptyBorder(6, 12, 6, 12)));
            } else {
                botao.setBackground(PAINEL_INTERNO);
                botao.setForeground(TEXTO);
                botao.setFont(new Font(Font.SERIF, Font.PLAIN, 15));
                botao.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(95, 82, 58)),
                        BorderFactory.createEmptyBorder(7, 13, 7, 13)));
            }
        }
    }

    private void definirFeedback(String texto, Color fundo, Color borda) {
        faixaFeedback.setBackground(fundo);
        faixaFeedback.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borda, 2),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        resultadoDesafio.setForeground(TEXTO);
        resultadoDesafio.setText(texto);
    }

    private void executarDesafioSelecionado() {
        if (personagem == null) {
            definirFeedback("Crie um personagem antes de iniciar os desafios.", ERRO_FUNDO, ERRO_BORDA);
            return;
        }

        Desafio desafio = listaDesafios.getSelectedValue();
        if (desafio == null) {
            return;
        }

        int indiceOpcaoEscolhida = obterIndiceOpcaoSelecionada();
        String resposta = desafio instanceof Leitura
                ? "CONFIRMAR"
                : (indiceOpcaoEscolhida >= 0 ? String.valueOf(indiceOpcaoEscolhida + 1) : "");
        int nivelAnterior = personagem.getNivel();

        try {
            boolean acertou = desafio.tentar(personagem, resposta);
            atualizarPerfil();
            atualizarContadorProgresso();
            atualizarBotoesMasmorra();
            listaDesafios.repaint();

            if (acertou) {
                ultimoIndiceErrado = -1;
                if (indiceOpcaoEscolhida >= 0) {
                    indiceCorretoConhecido.put(desafio, indiceOpcaoEscolhida);
                }
                atualizarDesafioSelecionado(false);
                int novoNivel = personagem.getNivel();
                boolean despertouOrdem = nivelAnterior < 3 && novoNivel >= 3;
                boolean concluiuTudo = jornadaCompleta();
                boolean masmorraVencida = !masmorras.isEmpty() && masmorras.get(indiceMasmorraAtual).isConcluida();

                sincronizarArenaMasmorra(true);
                arenaMasmorra.registrarGolpeHeroi(desafio.getRecompensaXp(), masmorraVencida);

                String evolucao = concluiuTudo
                        ? " NIVEL MAXIMO (" + novoNivel + ") ALCANCADO!"
                        : (novoNivel > nivelAnterior ? " SUBIU PARA O NIVEL " + novoNivel + "!" : "");
                String avisoMasmorra = concluiuTudo
                        ? " CHEFE FINAL DERROTADO! Abrindo Cutscene Final..."
                        : (masmorraVencida ? " Chefe derrotado e masmorra concluida!" : "");
                String textoSucesso = "ATAQUE CERTEIRO! +" + desafio.getRecompensaXp()
                        + " XP em " + nomeTrilha(desafio.getTrilha()) + "!" + evolucao + avisoMasmorra;
                definirFeedback(textoSucesso, VERDE_FUNDO, VERDE_BORDA);
                mensagem.setText(textoSucesso);

                String prefixo = arquivos[aparencia.getSelectedIndex()];
                if (masmorraVencida) {
                    abrirCutsceneGolpeFinal(despertouOrdem, concluiuTudo);
                } else if (isShowing()) {
                    if (despertouOrdem) {
                        somJogo.tocarOrdem(prefixo);
                    } else {
                        somJogo.tocarAcerto(prefixo);
                    }
                }
            } else {
                ultimoIndiceErrado = indiceOpcaoEscolhida;
                estilizarOpcoesQuiz(desafio);
                sincronizarArenaMasmorra(true);
                arenaMasmorra.registrarGolpeMonstro(desafio.getCustoEnergia());
                if (isShowing()) {
                    somJogo.tocarErro();
                }
                String textoErro = "O MONSTRO CONTRA-ATACOU! -" + desafio.getCustoEnergia()
                        + " de energia. A alternativa em vermelho esta incorreta; tente outra!";
                definirFeedback(textoErro, ERRO_FUNDO, ERRO_BORDA);
                mensagem.setText(textoErro);
            }
        } catch (RespostaInvalidaException exception) {
            definirFeedback(
                    "Selecione uma alternativa acima antes de clicar em Confirmar (nenhuma energia gasta).",
                    AVISO_FUNDO,
                    OURO);
            mensagem.setText(exception.getMessage());
        } catch (EnergiaEsgotadaException exception) {
            atualizarPerfil();
            if (isShowing()) {
                somJogo.tocarSemEnergia();
            }
            definirFeedback(
                    "ENERGIA INSUFICIENTE! Clique em 'Descansar' a esquerda para recuperar 100/100.",
                    ERRO_FUNDO,
                    ERRO_BORDA);
            mensagem.setText(exception.getMessage());
        }
    }

    private void abrirCutsceneGolpeFinal(boolean tocarOrdemAoFechar, boolean abrirConsagracaoFinalAoFechar) {
        String prefixo = arquivos[aparencia.getSelectedIndex()];
        String nomeOrdem = (String) aparencia.getSelectedItem();
        String nomeHeroi = personagem == null ? "Aventureiro" : personagem.getNome();
        String nomeMasmorra = masmorras.isEmpty() ? "Masmorra" : masmorras.get(indiceMasmorraAtual).getNome();

        if (isShowing()) {
            somJogo.tocarFinalizador(prefixo);
        }

        setGlassPane(cutsceneGolpeFinal);
        cutsceneGolpeFinal.setBounds(0, 0, getRootPane().getWidth(), getRootPane().getHeight());
        cutsceneGolpeFinal.exibir(
                prefixo,
                nomeOrdem,
                nomeHeroi,
                indiceMasmorraAtual,
                nomeMasmorra,
                abrirConsagracaoFinalAoFechar,
                () -> {
                    if (abrirConsagracaoFinalAoFechar) {
                        ordensDominadas.add(aparencia.getSelectedIndex());
                        this.abaDesafiosAtiva = false;
                        atualizarAbas();
                        atualizarImagens();
                        cartoesCentro.show(areaCartoes, "estandarte");
                        areaCartoes.revalidate();
                        areaCartoes.repaint();

                        // Se acabou de consagrar TODAS as 6 Ordens (6/6 MAX), revela a Surpresa Secreta do Panteao!
                        if (ordensDominadas.size() >= arquivos.length && !panteaoJaExibido) {
                            panteaoJaExibido = true;
                            abrirCutscenePanteao(() -> {
                                mensagem.setText("★ GRAO-MESTRE SUPREMO (6/6 ORDENS)! Voce conquistou 100% do CodeQuest! ★");
                                if (isShowing()) {
                                    somJogo.iniciarTrilhaFundo(SomJogo.TRILHA_SUPREMO);
                                    somJogo.tocarVeterano(prefixo);
                                }
                            });
                        } else {
                            somJogo.definirTrilhaDesejada(SomJogo.TRILHA_SUPREMO);
                            mensagem.setText("★ JORNADA COMPLETA! Nivel Maximo alcancado — contemple sua Ascensao Suprema! ★");
                            if (isShowing()) {
                                somJogo.tocarVeterano(prefixo);
                            }
                        }
                    } else if (tocarOrdemAoFechar && isShowing()) {
                        somJogo.tocarOrdem(prefixo);
                    }
                });
        getRootPane().validate();
    }

    private int obterIndiceOpcaoSelecionada() {
        for (int i = 0; i < botoesOpcoes.size(); i++) {
            if (botoesOpcoes.get(i).isSelected()) {
                return i;
            }
        }
        return -1;
    }

    private void atualizarPerfil() {
        cadastro.setVisible(personagem == null);
        aparencia.setEnabled(personagem == null);
        aparencia.setVisible(personagem == null);
        ordemFixa.setVisible(personagem != null);
        botaoTrocarClasse.setVisible(personagem != null && totalDesafiosGlobal() > 0);
        abaDesafios.setEnabled(personagem != null && totalDesafiosGlobal() > 0);
        descansar.setEnabled(personagem != null && personagem.getEnergia() < 100);
        atualizarContadorProgresso();
        atualizarBotaoTrocarClasse();
        if (personagem == null) {
            barraXp.setValue(0);
            barraXp.setString("XP: 0 / 100");
            barraEnergia.setValue(100);
            barraEnergia.setString("Energia: 100 / 100");
            return;
        }
        identidade.setText(personagem.getNome());
        especializacao.setFont(new Font(Font.SERIF, Font.PLAIN, 15));
        String afinidade = switch (personagem.getArquetipo()) {
            case APRENDIZ -> "Inicial";
            case MAGO_BACKEND -> "Backend";
            case LADINO_FRONTEND -> "Frontend";
            case ARQUIMAGO_FULLSTACK -> "Fullstack";
        };
        boolean maxAlcancado = jornadaCompleta();
        String rotuloNivel = maxAlcancado ? personagem.getNivel() + " MAX" : String.valueOf(personagem.getNivel());
        especializacao.setText("Estudos: " + afinidade + " | Niv. " + rotuloNivel);

        if (maxAlcancado) {
            barraXp.setValue(100);
            barraXp.setString("NIVEL MAX (" + personagem.getExperienciaGeral() + " XP)");
        } else {
            int progresso = personagem.getExperienciaGeral() % 100;
            barraXp.setValue(progresso);
            barraXp.setString("XP: " + progresso + " / 100 | Total: " + personagem.getExperienciaGeral());
        }
        experiencia.setText("Backend: " + personagem.getExperienciaBackend()
                + " | Frontend: " + personagem.getExperienciaFrontend());
        barraEnergia.setValue(personagem.getEnergia());
        barraEnergia.setString("Energia: " + personagem.getEnergia() + " / 100");
        atualizarImagens();
    }

    private void atualizarImagens() {
        int indiceOrdem = aparencia.getSelectedIndex();
        String arquivo = arquivos[indiceOrdem];
        String escolhida = (String) aparencia.getSelectedItem();
        ordemFixa.setText(escolhida);

        int nivel = personagem == null ? 1 : personagem.getNivel();
        int totalGlobal = totalDesafiosGlobal();
        int concluidosGlobal = contarConcluidosGlobal();
        boolean concluiuTudo = jornadaCompleta();
        boolean restamDesafios = personagem != null && concluidosGlobal < totalGlobal;
        boolean iniciante = nivel < 3 && !concluiuTudo;

        // No Nivel Maximo (concluiuTudo):
        // - O icone lateral (avatar) evolui para a arte _action.png emoldurada em ouro!
        // - O painel central (cena) exibe a nova cena widescreen 16:9 Suprema com efeitos animados!
        String retrato = iniciante ? "aprendiz" : arquivo;
        if (concluiuTudo) {
            avatar.setIcon(carregarImagemEmolduradaOuro(arquivo + "_action.png", 108));
        } else {
            avatar.setIcon(carregarImagem(retrato + ".png", 96));
        }
        cena.definirEstado(arquivo, retrato, concluiuTudo);

        classe.setText(concluiuTudo ? escolhida + " Veterano" : (iniciante ? "Aprendiz de " + escolhida : escolhida));
        fase.setText(concluiuTudo ? "Consagracao Suprema • Nivel Maximo" : (iniciante ? "O inicio de uma lenda" : "A jornada ganha forma"));

        if (personagem == null) {
            bannerAscensao.setVisible(false);
            tituloEpico.setText("Escolha sua Ordem e inicie sua cronica na Academia");
            descricaoHeroi.setText(descricaoInicialOrdem(indiceOrdem));
            botaoContinuarJornada.setVisible(false);
            return;
        }

        String nomeHeroi = personagem.getNome();
        String nomeArquetipo = personagem.getArquetipo().getNome();

        if (concluiuTudo) {
            ordensDominadas.add(indiceOrdem);
            String progressoOrdens = ordensDominadas.size() + "/" + arquivos.length + " ORDENS DOMINADAS";
            bannerAscensao.setText("★ NIVEL MAXIMO • JORNADA COMPLETA (" + concluidosGlobal + "/" + totalGlobal
                    + ") • " + progressoOrdens + " ★");
            bannerAscensao.setBackground(VERDE_FUNDO);
            bannerAscensao.setVisible(true);
            tituloEpico.setText(nomeHeroi + ", " + tituloVeterano(indiceOrdem) + "  •  " + nomeArquetipo);
            descricaoHeroi.setText(historiaVeterana(indiceOrdem, nomeHeroi, nomeArquetipo)
                    + " Conquistou todas as masmorras da Academia! Use 'Trocar Classe' a esquerda para iniciar e consagrar a proxima Ordem!");
        } else if (!iniciante) {
            bannerAscensao.setText("ORDEM DESPERTADA (NIVEL " + nivel + ")  •  COMPLETE TODAS AS MASMORRAS PARA A ASCENSAO MAXIMA");
            bannerAscensao.setBackground(AVISO_FUNDO);
            bannerAscensao.setVisible(true);
            tituloEpico.setText(nomeHeroi + ", Guardiao da Ordem de " + escolhida + "  •  " + nomeArquetipo);
            descricaoHeroi.setText(historiaIntermediaria(indiceOrdem, nomeHeroi, nomeArquetipo));
        } else {
            bannerAscensao.setVisible(false);
            tituloEpico.setText(nomeHeroi + "  •  " + nomeArquetipo + " (Nivel " + nivel + ")");
            descricaoHeroi.setText(nomeHeroi + " deu os primeiros passos como Aprendiz de " + escolhida
                    + ". Venca a Cripta dos Iniciados para despertar sua Ordem no Nivel 3 e conquiste todas as masmorras para alcancar o Nivel Maximo e revelar sua forma lendaria!");
        }

        botaoContinuarJornada.setVisible(restamDesafios && !iniciante);
        atualizarBotaoTrocarClasse();
    }

    private void atualizarBotaoTrocarClasse() {
        if (personagem == null) {
            return;
        }
        int concluidos = contarConcluidosGlobal();
        int total = totalDesafiosGlobal();
        boolean liberado = total > 0 && concluidos == total;
        if (liberado) {
            ordensDominadas.add(aparencia.getSelectedIndex());
            int qtdDominadas = ordensDominadas.size();
            botaoTrocarClasse.setEnabled(true);
            botaoTrocarClasse.setText(qtdDominadas >= arquivos.length
                    ? "★ 6/6 Classes MAX (Trocar)"
                    : "★ Trocar Classe (" + qtdDominadas + "/" + arquivos.length + " MAX)");
            botaoTrocarClasse.setToolTipText("Ordem atual consagrada no Nivel Maximo! Clique para escolher a proxima Ordem.");
            botaoTrocarClasse.setBackground(VERDE_FUNDO);
            botaoTrocarClasse.setForeground(OURO);
            botaoTrocarClasse.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(OURO, 2),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        } else {
            botaoTrocarClasse.setEnabled(false);
            botaoTrocarClasse.setText("Trocar Classe [Bloq. " + concluidos + "/" + total + "]");
            botaoTrocarClasse.setToolTipText("Evolua esta Ordem ate o Nivel Maximo (" + total + "/" + total
                    + " desafios) para liberar a troca sucessiva de classe!");
            botaoTrocarClasse.setBackground(PAINEL_INTERNO);
            botaoTrocarClasse.setForeground(TEXTO_SUAVE);
            botaoTrocarClasse.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(85, 75, 58), 1),
                    BorderFactory.createEmptyBorder(6, 9, 6, 9)));
        }
    }

    boolean trocarParaOrdem(int novoIndice) {
        if (personagem == null || !jornadaCompleta()) {
            return false;
        }
        if (novoIndice < 0 || novoIndice >= arquivos.length || novoIndice == aparencia.getSelectedIndex()) {
            return false;
        }

        int indiceAnterior = aparencia.getSelectedIndex();
        ordensDominadas.add(indiceAnterior);
        progressosSalvos.put(
                indiceAnterior,
                new ProgressoOrdem(personagem, masmorras, new HashMap<>(indiceCorretoConhecido)));

        String nomeHeroi = personagem.getNome();
        trocandoOrdemInternamente = true;
        try {
            aparencia.setSelectedIndex(novoIndice);
        } finally {
            trocandoOrdemInternamente = false;
        }

        ProgressoOrdem salvo = progressosSalvos.get(novoIndice);
        indiceCorretoConhecido.clear();
        ultimoIndiceErrado = -1;
        indiceMasmorraAtual = 0;

        if (salvo != null) {
            this.personagem = salvo.personagem();
            this.masmorras = salvo.masmorras();
            this.indiceCorretoConhecido.putAll(salvo.respostasCorretas());
        } else {
            this.personagem = new Personagem(nomeHeroi);
            this.masmorras = modeloMasmorrasBase.stream()
                    .map(Masmorra::criarCopiaReiniciada)
                    .toList();
        }

        construirBotoesMasmorra();
        carregarListaDesafiosMasmorraAtual(0);
        this.abaDesafiosAtiva = false;
        atualizarAbas();
        atualizarPerfil();
        sincronizarArenaMasmorra(false);
        cartoesCentro.show(areaCartoes, "estandarte");
        areaCartoes.revalidate();
        areaCartoes.repaint();

        String escolhida = (String) aparencia.getSelectedItem();
        String prefixo = arquivos[novoIndice];
        if (jornadaCompleta()) {
            mensagem.setText("★ Revisitando Ordem consagrada: " + escolhida + " Veterano (" + ordensDominadas.size()
                    + "/" + arquivos.length + " Ordens no Nivel Maximo)! ★");
            if (isShowing()) {
                somJogo.definirTrilhaDesejada(SomJogo.TRILHA_SUPREMO);
                somJogo.tocarVeterano(prefixo);
            }
        } else {
            mensagem.setText("Nova jornada iniciada como Aprendiz de " + escolhida
                    + "! Conquiste todas as masmorras para consagra-la e liberar a proxima Classe!");
            if (isShowing()) {
                somJogo.definirTrilhaDesejada(SomJogo.TRILHA_SALAO);
                somJogo.tocarInicio(prefixo);
            }
        }
        return true;
    }

    private void abrirSeletorTrocaClasse() {
        if (!jornadaCompleta() || personagem == null) {
            return;
        }
        JDialog dialogo = new JDialog(this, "Salao das Seis Ordens • Trocar de Classe", true);
        dialogo.setSize(680, 440);
        dialogo.setLocationRelativeTo(this);

        JPanel raiz = painel(new BorderLayout(12, 12));
        raiz.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO, 3),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));

        JPanel topo = painel(new GridLayout(2, 1, 0, 2));
        JLabel titulo = rotulo("ORDENS DOMINADAS: " + ordensDominadas.size() + " / " + arquivos.length, 20);
        titulo.setFont(new Font(Font.SERIF, Font.BOLD, 20));
        titulo.setForeground(OURO);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel subtitulo = rotulo(
                "Escolha uma nova Ordem para evoluir do Nivel 1 ao Maximo, ou reveja uma Ordem ja consagrada:",
                14);
        subtitulo.setForeground(TEXTO_SUAVE);
        subtitulo.setHorizontalAlignment(SwingConstants.CENTER);
        topo.add(titulo);
        topo.add(subtitulo);
        raiz.add(topo, BorderLayout.NORTH);

        JPanel grade = painel(new GridLayout(2, 3, 10, 10));
        int atual = aparencia.getSelectedIndex();
        for (int i = 0; i < arquivos.length; i++) {
            final int indice = i;
            String nomeOrdem = aparencia.getItemAt(i);
            boolean ehAtual = (i == atual);
            boolean dominada = ordensDominadas.contains(i);

            JButton card = new JButton();
            card.setLayout(new BorderLayout(0, 6));
            card.setFocusPainted(false);
            card.setEnabled(!ehAtual);
            card.setCursor(Cursor.getPredefinedCursor(ehAtual ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
            card.setBackground(ehAtual ? BOTAO_ATIVO : (dominada ? VERDE_FUNDO : PAINEL));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(dominada ? OURO : new Color(110, 92, 56), dominada ? 2 : 1),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));

            ImageIcon icone = dominada
                    ? carregarImagemEmolduradaOuro(arquivos[i] + "_action.png", 68)
                    : carregarImagem(arquivos[i] + ".png", 64);
            JLabel lblIcone = new JLabel(icone, SwingConstants.CENTER);

            JLabel lblNome = rotulo(nomeOrdem, 16);
            lblNome.setFont(new Font(Font.SERIF, Font.BOLD, 16));
            lblNome.setForeground(OURO);
            lblNome.setHorizontalAlignment(SwingConstants.CENTER);

            String statusTxt = ehAtual
                    ? "[ORDEM ATUAL]"
                    : (dominada ? "★ NIVEL MAX (Rever)" : "NOVA JORNADA (Niv. 1)");
            JLabel lblStatus = rotulo(statusTxt, 12);
            lblStatus.setFont(new Font(Font.SERIF, Font.BOLD, 12));
            lblStatus.setForeground(dominada ? VERDE_BORDA : TEXTO);
            lblStatus.setHorizontalAlignment(SwingConstants.CENTER);

            card.add(lblNome, BorderLayout.NORTH);
            card.add(lblIcone, BorderLayout.CENTER);
            card.add(lblStatus, BorderLayout.SOUTH);

            card.addActionListener(event -> {
                dialogo.dispose();
                trocarParaOrdem(indice);
            });
            grade.add(card);
        }
        raiz.add(grade, BorderLayout.CENTER);

        JButton cancelar = new JButton("Fechar");
        estilizarBotaoSecundario(cancelar);
        cancelar.addActionListener(event -> dialogo.dispose());
        JPanel rodape = painel(new BorderLayout(10, 0));
        if (ordensDominadas.size() >= arquivos.length) {
            JButton btnPanteao = new JButton("★ Ver Final Secreto: Panteao das 6 Ordens ★");
            estilizarBotao(btnPanteao);
            btnPanteao.setBackground(VERDE_FUNDO);
            btnPanteao.setForeground(OURO);
            btnPanteao.addActionListener(event -> {
                dialogo.dispose();
                abrirCutscenePanteao(null);
            });
            rodape.add(btnPanteao, BorderLayout.WEST);
        }
        JPanel dir = painel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        dir.add(cancelar);
        rodape.add(dir, BorderLayout.EAST);
        raiz.add(rodape, BorderLayout.SOUTH);

        dialogo.setContentPane(raiz);
        dialogo.setVisible(true);
    }

    void abrirCutscenePanteao(Runnable aposFechar) {
        String nomeHeroi = personagem == null ? "Patrick" : personagem.getNome();
        if (isShowing()) {
            somJogo.iniciarTrilhaFundo(SomJogo.TRILHA_PANTEAO);
            somJogo.tocarFanfarraPanteao();
        }
        setGlassPane(cutscenePanteao);
        cutscenePanteao.setBounds(0, 0, getRootPane().getWidth(), getRootPane().getHeight());
        cutscenePanteao.exibir(nomeHeroi, () -> {
            if (aposFechar != null) {
                aposFechar.run();
            } else if (isShowing()) {
                sincronizarTrilhaMusicalFundo();
            }
        });
        getRootPane().validate();
    }

    // Atalhos discretos para demonstracao ao vivo na banca:
    // - Ctrl+Shift+P: marca as outras 5 Ordens como MAX (5/6), deixando a Ordem atual pronta para fechar o 6/6 ao vivo!
    // - Ctrl+Shift+F: consagra 6/6 imediatamente e abre o Final Secreto (Panteao + Creditos Finais)!
    private void configurarAtalhosApresentacao() {
        int mask = InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_P, mask), "atalhoPrePanteao");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F, mask), "atalhoFinalSecreto");

        getRootPane().getActionMap().put("atalhoPrePanteao", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent event) {
                ativarPrePanteaoCincoOrdens();
            }
        });
        getRootPane().getActionMap().put("atalhoFinalSecreto", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent event) {
                acionarFinalSecretoApresentacao();
            }
        });
    }

    void ativarPrePanteaoCincoOrdens() {
        int atual = aparencia.getSelectedIndex();
        for (int i = 0; i < arquivos.length; i++) {
            if (i != atual) {
                ordensDominadas.add(i);
            }
        }
        panteaoJaExibido = false;
        atualizarPerfil();
        mensagem.setText("Modo Apresentacao: 5/6 Ordens marcadas como dominadas! Conclua a Ordem atual para revelar o Panteao 6/6.");
    }

    void acionarFinalSecretoApresentacao() {
        if (personagem == null) {
            String digitado = nome.getText().isBlank() ? "Patrick" : nome.getText();
            personagem = new Personagem(digitado);
        }
        for (Masmorra m : masmorras) {
            for (Desafio d : m.getDesafios()) {
                if (!d.isConcluido()) {
                    personagem.descansar();
                    if (d instanceof Leitura) {
                        d.tentar(personagem, "CONFIRMAR");
                    } else if (d instanceof Quiz q) {
                        for (int alt = 1; alt <= q.getAlternativas().size(); alt++) {
                            personagem.descansar();
                            if (d.tentar(personagem, String.valueOf(alt))) {
                                indiceCorretoConhecido.put(d, alt - 1);
                                break;
                            }
                        }
                    }
                }
            }
        }
        for (int i = 0; i < arquivos.length; i++) {
            ordensDominadas.add(i);
        }
        panteaoJaExibido = true;
        this.abaDesafiosAtiva = false;
        atualizarAbas();
        atualizarBotoesMasmorra();
        atualizarPerfil();
        sincronizarArenaMasmorra(false);
        cartoesCentro.show(areaCartoes, "estandarte");
        areaCartoes.revalidate();
        areaCartoes.repaint();
        mensagem.setText("★ GRAO-MESTRE SUPREMO (6/6 ORDENS)! Final Secreto do Panteao desbloqueado! ★");
        abrirCutscenePanteao(null);
    }

    private static String descricaoInicialOrdem(int indiceOrdem) {
        return switch (indiceOrdem) {
            case 1 -> "Ordem dos Bardos: transforma criatividade e logica em cronicas memoraveis capazes de encantar toda a Academia.";
            case 2 -> "Ordem dos Paladinos: defensores da disciplina e do codigo integro, erguem escudos dourados contra qualquer falha.";
            case 3 -> "Ordem dos Guerreiros: mestres da linha de frente que superam masmorras complexas com determinacao implacavel.";
            case 4 -> "Ordem dos Bruxos: estudiosos de grimorios profundos que dominam pactos arcanos e segredos ocultos da computacao.";
            case 5 -> "Ordem dos Feiticeiros: canalizadores natos de tempestades arcanas, moldando arquiteturas inteiras com pura maestria.";
            default -> "Ordem dos Aventureiros: exploradores versateis e destemidos que desbravam tanto o Backend quanto o Frontend.";
        };
    }

    private static String tituloVeterano(int indiceOrdem) {
        return switch (indiceOrdem) {
            case 1 -> "Mestre Trovador das Cronicas Arcanas";
            case 2 -> "Campeao Sagrado da Luz Dourada";
            case 3 -> "Senhor Imortal da Lamina Runica";
            case 4 -> "Soberano Oculto dos Pactos Abissais";
            case 5 -> "Soberano Arcano da Tempestade";
            default -> "Desbravador Lendario dos Reinos";
        };
    }

    private static String historiaIntermediaria(int indiceOrdem, String nomeHeroi, String arquetipo) {
        return switch (indiceOrdem) {
            case 1 -> nomeHeroi + " deixou o manto de aprendiz e assumiu seu alaude encantado de Bardo! Evoluindo como "
                    + arquetipo + ", deve derrotar os chefes restantes para alcancar o Nivel Maximo.";
            case 2 -> nomeHeroi + " recebeu a armadura consagrada dos Paladinos! Guiado pelos estudos de "
                    + arquetipo + ", marcha pelas masmorras restantes rumo ao Nivel Maximo.";
            case 3 -> nomeHeroi + " empunhou o aco oficial dos Guerreiros da Academia! Fortalecido como "
                    + arquetipo + ", avanca contra os chefes das masmorras rumo ao Nivel Maximo.";
            case 4 -> nomeHeroi + " selou os primeiros tomos secretos dos Bruxos! Dominando a trilha de "
                    + arquetipo + ", enfrenta as masmorras superiores rumo ao Nivel Maximo.";
            case 5 -> nomeHeroi + " despertou as chamas azuis da Ordem dos Feiticeiros! Como "
                    + arquetipo + ", canaliza seu poder nas masmorras finais rumo ao Nivel Maximo.";
            default -> nomeHeroi + " provou seu valor e conquistou o traje oficial de Aventureiro! Atuando como "
                    + arquetipo + ", segue para conquistar todas as masmorras rumo ao Nivel Maximo.";
        };
    }

    private static String historiaVeterana(int indiceOrdem, String nomeHeroi, String arquetipo) {
        return switch (indiceOrdem) {
            case 1 -> "O Bardo " + nomeHeroi + " tornou-se o Mestre Trovador das Cronicas Arcanas! Consagrado como "
                    + arquetipo + ", transforma algoritmos e interfaces em acordes lendarios que ecoam por todo o reino.";
            case 2 -> "O Paladino " + nomeHeroi + " tornou-se o Campeao Sagrado da Luz Dourada! Revestido pela honra de "
                    + arquetipo + ", protege sistemas inteiros com perfeicao e coragem inabalavel.";
            case 3 -> "O Guerreiro " + nomeHeroi + " tornou-se o Senhor Imortal da Lamina Runica! Forjado nas masmorras como "
                    + arquetipo + ", nenhum desafio de codigo resiste a forca do seu golpe.";
            case 4 -> "O Bruxo " + nomeHeroi + " tornou-se o Soberano Oculto dos Pactos Abissais! Mestre absoluto como "
                    + arquetipo + ", curva sombras, excecoes e estruturas complexas a sua vontade.";
            case 5 -> "Flutuando sobre runas vivas de pura energia, o Feiticeiro " + nomeHeroi
                    + " tornou-se o Soberano Arcano da Tempestade! Consagrado como " + arquetipo
                    + ", comanda relampagos de logica e arquitetura suprema.";
            default -> "De simples iniciado a lenda viva, " + nomeHeroi
                    + " tornou-se o Desbravador Lendario dos Reinos! Com a maestria de " + arquetipo
                    + ", dominou os segredos mais altos da Academia.";
        };
    }

    private ImageIcon carregarImagemEmolduradaOuro(String arquivo, int tamanho) {
        ImageIcon base = carregarImagem(arquivo, tamanho - 4);
        java.awt.image.BufferedImage emoldurada = new java.awt.image.BufferedImage(
                tamanho, tamanho, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2 = emoldurada.createGraphics();
        try {
            g2.setColor(OURO);
            g2.fillRect(0, 0, tamanho, tamanho);
            g2.drawImage(base.getImage(), 2, 2, null);
        } finally {
            g2.dispose();
        }
        return new ImageIcon(emoldurada);
    }

    private ImageIcon carregarImagem(String arquivo, int tamanho) {
        try {
            URL recurso = getClass().getResource("/avatares/" + arquivo);
            if (recurso == null) {
                Path caminhoLocal = Path.of("resources", "avatares", arquivo);
                if (Files.exists(caminhoLocal)) {
                    recurso = caminhoLocal.toUri().toURL();
                }
            }
            if (recurso == null) {
                throw new IllegalStateException("Imagem nao encontrada: " + arquivo + ". Inclua resources no classpath.");
            }
            Image imagem = ImageIO.read(recurso);
            if (imagem == null) {
                throw new IOException("Formato de imagem invalido");
            }
            return new ImageIcon(imagem.getScaledInstance(tamanho, tamanho, Image.SCALE_REPLICATE));
        } catch (IOException exception) {
            throw new IllegalStateException("Nao foi possivel carregar " + arquivo, exception);
        }
    }

    private static String nomeTrilha(Trilha trilha) {
        return trilha == Trilha.BACKEND ? "Backend" : "Frontend";
    }

    // Catalogo oficial balanceado com 3 Masmorras (10 desafios = 400 XP: 200 Backend + 200 Frontend)
    // Garante que o Nivel Maximo (Nivel 5) seja atingido SOMENTE ao concluir o 10o e ultimo desafio!
    private static List<Masmorra> criarMasmorrasPadrao() {
        Masmorra criptaIniciados = new Masmorra(
                "Cripta dos Iniciados",
                "Facil",
                1,
                15,
                List.of(
                        new Leitura(
                                "Encapsulamento em POO",
                                Trilha.BACKEND,
                                50,
                                15,
                                "Em POO, o encapsulamento oculta os atributos internos da classe (private) e permite alteracoes somente por metodos que validam as regras de negocio, impedindo estados invalidos."),
                        new Quiz(
                                "Heranca em Java",
                                Trilha.BACKEND,
                                50,
                                20,
                                "Qual palavra-chave da linguagem Java indica que uma subclasse herda atributos e metodos de uma superclasse?",
                                List.of("implements", "extends", "super", "abstract"),
                                1),
                        new Leitura(
                                "Semantica no HTML5",
                                Trilha.FRONTEND,
                                50,
                                15,
                                "Tags semanticas como <header>, <nav>, <main>, <article> e <footer> comunicam o significado estrutural de cada bloco da pagina para navegadores e leitores de tela."),
                        new Quiz(
                                "Alinhamento Flexbox",
                                Trilha.FRONTEND,
                                50,
                                20,
                                "No CSS, qual declaracao transforma um container em um contexto flexivel para alinhar itens em linha ou coluna?",
                                List.of("position: relative", "display: flex", "float: inline-start", "box-sizing: border-box"),
                                1)));

        Masmorra torreTrilhas = new Masmorra(
                "Torre das Trilhas",
                "Media",
                3,
                20,
                List.of(
                        new Quiz(
                                "Polimorfismo e @Override",
                                Trilha.BACKEND,
                                35,
                                25,
                                "Qual anotacao em Java verifica em tempo de compilacao que um metodo esta sobrescrevendo corretamente um metodo da superclasse?",
                                List.of("@Overload", "@Override", "@Polimorphic", "@Final"),
                                1),
                        new Quiz(
                                "Especificidade no CSS",
                                Trilha.FRONTEND,
                                35,
                                25,
                                "Entre os seletores CSS abaixo, qual possui a MAIOR especificidade ao estilizar um elemento?",
                                List.of("Seletor de tag (div)", "Seletor de classe (.cartao)", "Seletor de ID (#perfil)", "Seletor universal (*)"),
                                2),
                        new Leitura(
                                "Tratamento de Excecoes",
                                Trilha.BACKEND,
                                30,
                                15,
                                "Excecoes separam o fluxo normal do tratamento de falhas (try-catch). Excecoes de dominio como EnergiaEsgotadaException tornam os erros expressivos e preservam o estado do objeto.")));

        Masmorra cidadelaFullstack = new Masmorra(
                "Cidadela Fullstack",
                "Dificil",
                4,
                25,
                List.of(
                        new Quiz(
                                "Eventos no JavaScript",
                                Trilha.FRONTEND,
                                35,
                                25,
                                "Qual metodo padrao do JavaScript registra uma funcao para reagir ao clique de um botao sem sobrescrever outros ouvintes?",
                                List.of("elemento.onClickNow()", "elemento.addEventListener('click', fn)", "document.listenClick(fn)", "window.trigger('click')"),
                                1),
                        new Quiz(
                                "Colecoes Imutaveis Java",
                                Trilha.BACKEND,
                                35,
                                25,
                                "Qual chamada cria uma copia imutavel de uma lista em Java moderno, lancando excecao caso alguem tente adicionar ou remover itens?",
                                List.of("new ArrayList<>(lista)", "List.copyOf(lista)", "Arrays.sort(lista)", "lista.clone()"),
                                1),
                        new Quiz(
                                "Media Queries CSS",
                                Trilha.FRONTEND,
                                30,
                                20,
                                "Qual recurso do CSS permite aplicar estilos diferentes conforme a largura da tela do dispositivo (mobile, tablet ou desktop)?",
                                List.of("@media (max-width: 768px)", "@keyframes resize", "@import screen", "display: responsive"),
                                0)));

        return List.of(criptaIniciados, torreTrilhas, cidadelaFullstack);
    }

    private static JLabel rotulo(String texto, int tamanho) {
        JLabel label = new JLabel(texto);
        label.setForeground(TEXTO);
        label.setFont(new Font(Font.SERIF, Font.PLAIN, tamanho));
        return label;
    }

    private static JPanel painel(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                graphics.setColor(new Color(255, 255, 255, 5));
                for (int altura = 0; altura < getHeight(); altura += 4) {
                    graphics.drawLine(0, altura, getWidth(), altura);
                }
            }
        };
        panel.setBackground(FUNDO);
        return panel;
    }

    private static void estilizarCombo(JComboBox<String> combo) {
        combo.setFocusable(false);
        combo.setFont(new Font(Font.SERIF, Font.BOLD, 16));
        combo.setBackground(PAINEL);
        combo.setForeground(OURO);
        combo.setBorder(BorderFactory.createLineBorder(OURO));
        DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        combo.setRenderer((lista, valor, indice, selecionado, foco) -> {
            JLabel item = (JLabel) renderer.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
            item.setBackground(selecionado ? BOTAO_VINHO : PAINEL);
            item.setForeground(OURO);
            item.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            return item;
        });
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton seta = new JButton("v");
                seta.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                seta.setBackground(BOTAO_VINHO);
                seta.setForeground(OURO);
                seta.setFocusPainted(false);
                seta.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, OURO));
                return seta;
            }

            @Override
            public void paintCurrentValueBackground(Graphics graphics, Rectangle bounds, boolean hasFocus) {
                graphics.setColor(PAINEL);
                graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
    }

    private static void estilizarRolagem(JScrollPane scroll) {
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setBackground(PAINEL_INTERNO);
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(110, 92, 56);
                this.trackColor = PAINEL_INTERNO;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return botaoInvisivel();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return botaoInvisivel();
            }

            private JButton botaoInvisivel() {
                JButton botao = new JButton();
                botao.setPreferredSize(new Dimension(0, 0));
                return botao;
            }
        });
    }

    private static void estilizarAba(JButton aba, boolean ativa) {
        aba.setFont(new Font(Font.SERIF, Font.BOLD, 15));
        aba.setBackground(ativa ? BOTAO_ATIVO : PAINEL);
        aba.setForeground(ativa ? OURO : TEXTO_SUAVE);
        aba.setFocusPainted(false);
        aba.setBorder(ativa
                ? BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(OURO, 2),
                        BorderFactory.createEmptyBorder(7, 15, 7, 15))
                : BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(95, 82, 58), 1),
                        BorderFactory.createEmptyBorder(8, 16, 8, 16)));
    }

    private static void estilizarBotao(JButton botao) {
        botao.setFont(new Font(Font.SERIF, Font.BOLD, 16));
        botao.setBackground(BOTAO_VINHO);
        botao.setForeground(TEXTO);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO), BorderFactory.createEmptyBorder(7, 16, 7, 16)));
    }

    private static void estilizarBotaoSecundario(JButton botao) {
        botao.setFont(new Font(Font.SERIF, Font.BOLD, 14));
        botao.setBackground(PAINEL_INTERNO);
        botao.setForeground(OURO);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO), BorderFactory.createEmptyBorder(7, 14, 7, 14)));
    }

    private static void estilizarBarra(JProgressBar barra) {
        barra.setBackground(PAINEL);
        barra.setFont(new Font(Font.SERIF, Font.BOLD, 14));
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OURO), BorderFactory.createEmptyBorder(3, 3, 3, 3)));
        barra.setUI(new BasicProgressBarUI() {
            @Override
            protected Color getSelectionBackground() {
                return TEXTO;
            }

            @Override
            protected Color getSelectionForeground() {
                return FUNDO;
            }
        });
    }
}
