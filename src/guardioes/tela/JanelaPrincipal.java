package guardioes.tela;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import guardioes.dominio.AcaoInvalidaException;
import guardioes.dominio.Arqueiro;
import guardioes.dominio.EntradaRanking;
import guardioes.dominio.EstadoPartida;
import guardioes.dominio.Guerreiro;
import guardioes.dominio.Inimigo;
import guardioes.dominio.Mago;
import guardioes.dominio.NomeInvalidoException;
import guardioes.dominio.Partida;
import guardioes.dominio.Personagem;
import guardioes.persistencia.ArquivoPartida;
import guardioes.persistencia.ArquivoRanking;
import guardioes.persistencia.Configuracao;
import guardioes.persistencia.PersistenciaException;

/**
 * Janela única do jogo, em Swing.
 * <p>
 * A tela não tem regra de jogo: cada botão chama UM método de {@link Partida} e, em seguida,
 * {@link #atualizarTela()} copia o estado da partida para os componentes e habilita só os
 * botões que fazem sentido no estado atual. O jogo avança apenas pelos cliques (eventos):
 * não há laços de espera, threads nem temporizadores.
 *
 * @serial exclude
 */
public class JanelaPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final Color VERDE = new Color(30, 130, 60);
	private static final Color VERMELHO = new Color(180, 40, 40);
	private static final Color AZUL = new Color(40, 90, 170);

	private final Configuracao configuracao;
	private File pastaDados;
	private Partida partida; // null até o jogador começar ou carregar uma partida

	// cartão do herói
	private final JLabel lblHeroi = new JLabel();
	private final JProgressBar barraVidaHeroi = new JProgressBar();
	private final JProgressBar barraRecurso = new JProgressBar();
	private final JLabel lblHeroiDetalhes = new JLabel();

	// centro: situação da partida
	private final JLabel lblEstado = new JLabel();
	private final JLabel lblEncontro = new JLabel();
	private final JLabel lblTurnos = new JLabel();
	private final JLabel lblPocoes = new JLabel();
	private final JLabel lblPontuacao = new JLabel();

	// cartão do inimigo
	private final JLabel lblInimigo = new JLabel();
	private final JProgressBar barraVidaInimigo = new JProgressBar();
	private final JLabel lblInimigoDetalhes = new JLabel();
	private final JLabel lblAviso = new JLabel();

	private final JTextArea historico = new JTextArea();

	private final JButton btnAtacar = new JButton("Atacar");
	private final JButton btnDefender = new JButton("Defender");
	private final JButton btnHabilidade = new JButton("Habilidade");
	private final JButton btnPocao = new JButton("Usar poção");
	private final JButton btnAvancar = new JButton("Próximo encontro");
	private final JButton btnNovaPartida = new JButton("Nova partida");

	private final JMenuItem itemSalvar = new JMenuItem("Salvar partida");

	/** Uma ação do jogo que devolve o relato do turno ou é recusada pelas regras. */
	private interface AcaoDoJogo {
		String executar() throws AcaoInvalidaException;
	}

	/** Monta a janela, lê a pasta de dados configurada e mostra a tela inicial. */
	public JanelaPrincipal() {
		super("Guardiões da Relíquia");
		usarAparenciaDoSistema();

		configuracao = new Configuracao();
		pastaDados = configuracao.lerPastaDados();

		setJMenuBar(criarMenu());
		JPanel conteudo = new JPanel(new BorderLayout(10, 10));
		conteudo.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		conteudo.add(criarPainelSuperior(), BorderLayout.NORTH);
		conteudo.add(criarHistorico(), BorderLayout.CENTER);
		conteudo.add(criarBotoes(), BorderLayout.SOUTH);
		setContentPane(conteudo);

		ligarEventos();
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(920, 620);
		setLocationRelativeTo(null);

		registrar("Bem-vindo, guardião! Vença 3 encontros seguidos para recuperar a relíquia.");
		registrar("Comece em Jogo > Nova partida (ou no botão abaixo). Pasta de dados: " + pastaDados.getAbsolutePath());
		try {
			Configuracao.prepararPasta(pastaDados);
		} catch (PersistenciaException e) {
			registrar("Atenção: " + e.getMessage() + " Escolha outra em Jogo > Pasta de dados.");
		}
		atualizarTela();
	}

	private void usarAparenciaDoSistema() {
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (ClassNotFoundException | InstantiationException | IllegalAccessException
				| UnsupportedLookAndFeelException e) {
			// sem a aparência do Windows o jogo continua com a aparência padrão do Java
			System.err.println("Aparência do sistema indisponível: " + e.getMessage());
		}
	}

	// ----------------------------------------------------------------------------------------
	// Montagem dos componentes
	// ----------------------------------------------------------------------------------------

	private JMenuBar criarMenu() {
		JMenu menu = new JMenu("Jogo");
		JMenuItem itemNova = new JMenuItem("Nova partida");
		JMenuItem itemCarregar = new JMenuItem("Carregar partida");
		JMenuItem itemRanking = new JMenuItem("Ranking");
		JMenuItem itemPasta = new JMenuItem("Pasta de dados...");
		JMenuItem itemSair = new JMenuItem("Sair");

		itemNova.addActionListener(e -> novaPartida());
		itemSalvar.addActionListener(e -> salvar());
		itemCarregar.addActionListener(e -> carregar());
		itemRanking.addActionListener(e -> mostrarRanking());
		itemPasta.addActionListener(e -> escolherPastaDados());
		itemSair.addActionListener(e -> dispose());

		menu.add(itemNova);
		menu.add(itemSalvar);
		menu.add(itemCarregar);
		menu.addSeparator();
		menu.add(itemRanking);
		menu.add(itemPasta);
		menu.addSeparator();
		menu.add(itemSair);

		JMenuBar barra = new JMenuBar();
		barra.add(menu);
		return barra;
	}

	private JPanel criarPainelSuperior() {
		JPanel painel = new JPanel(new GridLayout(1, 3, 10, 0));
		painel.add(criarCartao("Herói", lblHeroi, barraVidaHeroi, barraRecurso, lblHeroiDetalhes));
		painel.add(criarCartao("Partida", lblEstado, lblEncontro, lblTurnos, lblPocoes, lblPontuacao));
		painel.add(criarCartao("Inimigo", lblInimigo, barraVidaInimigo, lblInimigoDetalhes, lblAviso));

		Font titulo = lblHeroi.getFont().deriveFont(Font.BOLD, 16f);
		lblHeroi.setFont(titulo);
		lblInimigo.setFont(titulo);
		lblEstado.setFont(titulo);
		lblAviso.setForeground(VERMELHO);
		for (JProgressBar barra : new JProgressBar[] { barraVidaHeroi, barraRecurso, barraVidaInimigo }) {
			barra.setStringPainted(true);
		}
		return painel;
	}

	/** Cartão com título e componentes empilhados na vertical. */
	private JPanel criarCartao(String titulo, javax.swing.JComponent... itens) {
		JPanel cartao = new JPanel();
		cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
		cartao.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(titulo),
				BorderFactory.createEmptyBorder(6, 8, 8, 8)));
		for (javax.swing.JComponent item : itens) {
			item.setAlignmentX(LEFT_ALIGNMENT);
			cartao.add(item);
			cartao.add(Box.createVerticalStrut(6));
		}
		return cartao;
	}

	private JScrollPane criarHistorico() {
		historico.setEditable(false);
		historico.setLineWrap(true);
		historico.setWrapStyleWord(true);
		historico.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
		JScrollPane rolagem = new JScrollPane(historico);
		rolagem.setBorder(BorderFactory.createTitledBorder("Histórico"));
		return rolagem;
	}

	private JPanel criarBotoes() {
		JPanel painel = new JPanel(new GridLayout(1, 6, 8, 0));
		painel.add(btnAtacar);
		painel.add(btnDefender);
		painel.add(btnHabilidade);
		painel.add(btnPocao);
		painel.add(btnAvancar);
		painel.add(btnNovaPartida);
		return painel;
	}

	private void ligarEventos() {
		btnAtacar.addActionListener(e -> executar(() -> partida.atacar()));
		btnDefender.addActionListener(e -> executar(() -> partida.defender()));
		btnHabilidade.addActionListener(e -> executar(() -> partida.usarHabilidade()));
		btnPocao.addActionListener(e -> executar(() -> partida.usarPocao()));
		btnAvancar.addActionListener(e -> executar(() -> partida.avancarEncontro()));
		btnNovaPartida.addActionListener(e -> novaPartida());
	}

	// ----------------------------------------------------------------------------------------
	// Ações
	// ----------------------------------------------------------------------------------------

	/**
	 * Executa uma ação da partida: registra o relato no histórico ou, se a regra recusar,
	 * mostra a mensagem. Depois atualiza a tela. Se a ação encerrou a partida, grava no ranking.
	 */
	private void executar(AcaoDoJogo acao) {
		try {
			int turnosAntes = partida.getTurnos();
			String relato = acao.executar();
			if (partida.getTurnos() > turnosAntes) {
				relato = "── Turno " + partida.getTurnos() + " ──\n" + relato; // só ações que gastam turno
			}
			registrar(relato);
			if (partida.isEncerrada()) {
				finalizarPartida();
			}
		} catch (AcaoInvalidaException e) {
			registrar("Ação inválida: " + e.getMessage());
			JOptionPane.showMessageDialog(this, e.getMessage(), "Ação inválida", JOptionPane.WARNING_MESSAGE);
		}
		atualizarTela();
	}

	private void novaPartida() {
		if (partida != null && !partida.isEncerrada()) {
			int resposta = JOptionPane.showConfirmDialog(this,
					"A partida atual será abandonada (o que não foi salvo se perde). Continuar?",
					"Nova partida", JOptionPane.YES_NO_OPTION);
			if (resposta != JOptionPane.YES_OPTION) {
				return;
			}
		}
		JTextField campoNome = new JTextField(15);
		JComboBox<String> comboClasse = new JComboBox<>(new String[] {
				"Guerreiro (vida 120, Golpe Duplo)",
				"Arqueiro (vida 100, Tiro Certeiro)",
				"Mago (vida 90, Drenar Vida)" });
		JPanel formulario = new JPanel(new GridLayout(4, 1, 0, 4));
		formulario.add(new JLabel("Nome do guardião:"));
		formulario.add(campoNome);
		formulario.add(new JLabel("Classe:"));
		formulario.add(comboClasse);

		int opcao = JOptionPane.showConfirmDialog(this, formulario, "Nova partida",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (opcao != JOptionPane.OK_OPTION) {
			return;
		}
		try {
			Personagem personagem = criarPersonagem(comboClasse.getSelectedIndex(), campoNome.getText());
			partida = new Partida(personagem);
			historico.setText("");
			registrar("Nova partida: " + personagem.getNome() + " (" + personagem.getClasse() + ").");
			registrar("Encontro 1 de 3: " + partida.getInimigo().getNome() + " aparece!");
		} catch (NomeInvalidoException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Nome inválido", JOptionPane.WARNING_MESSAGE);
		}
		atualizarTela();
	}

	/** Cria o objeto da classe escolhida. Daqui em diante a partida só enxerga "Personagem". */
	private Personagem criarPersonagem(int indiceClasse, String nome) throws NomeInvalidoException {
		switch (indiceClasse) {
		case 0:
			return new Guerreiro(nome);
		case 1:
			return new Arqueiro(nome);
		default:
			return new Mago(nome);
		}
	}

	private void finalizarPartida() {
		String mensagem = (partida.getEstado() == EstadoPartida.VITORIA ? "VITÓRIA! A relíquia é sua." : "DERROTA.")
				+ "\nTurnos: " + partida.getTurnos() + "\nPontuação: " + partida.calcularPontuacao();
		try {
			new ArquivoRanking(pastaDados).adicionar(new EntradaRanking(partida));
			registrar("Resultado gravado no ranking.");
		} catch (PersistenciaException e) {
			mensagem += "\n\nNão foi possível gravar no ranking: " + e.getMessage();
		}
		JOptionPane.showMessageDialog(this, mensagem, "Fim da partida", JOptionPane.INFORMATION_MESSAGE);
	}

	private void salvar() {
		ArquivoPartida arquivo = new ArquivoPartida(pastaDados);
		if (arquivo.existe()) {
			int resposta = JOptionPane.showConfirmDialog(this, "Já existe um salvamento. Substituir?",
					"Salvar partida", JOptionPane.YES_NO_OPTION);
			if (resposta != JOptionPane.YES_OPTION) {
				return;
			}
		}
		try {
			Configuracao.prepararPasta(pastaDados);
			arquivo.salvar(partida);
			registrar("Partida salva em " + arquivo.getArquivo().getAbsolutePath());
		} catch (PersistenciaException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void carregar() {
		try {
			Partida carregada = new ArquivoPartida(pastaDados).carregar();
			partida = carregada; // só troca depois que a leitura deu certo
			historico.setText("");
			registrar("Partida carregada: " + partida.getPersonagem().getNome() + ", encontro "
					+ partida.getEncontro() + ", " + partida.getTurnos() + " turnos jogados.");
		} catch (PersistenciaException e) {
			JOptionPane.showMessageDialog(this, e.getMessage() + "\nA partida atual não foi alterada.",
					"Erro ao carregar", JOptionPane.ERROR_MESSAGE);
		}
		atualizarTela();
	}

	private void mostrarRanking() {
		try {
			List<EntradaRanking> entradas = new ArquivoRanking(pastaDados).listar();
			StringBuilder texto = new StringBuilder();
			texto.append(String.format("%-3s %-20s %-10s %6s %6s  %s%n", "#", "Nome", "Classe", "Pontos", "Turnos", "Resultado"));
			if (entradas.isEmpty()) {
				texto.append("\nNenhuma partida registrada ainda.");
			}
			for (int i = 0; i < entradas.size() && i < 10; i++) {
				EntradaRanking e = entradas.get(i);
				texto.append(String.format("%-3d %-20s %-10s %6d %6d  %s%n", i + 1, e.getNome(), e.getClasse(),
						e.getPontuacao(), e.getTurnos(), e.getResultado()));
			}
			JTextArea area = new JTextArea(texto.toString());
			area.setEditable(false);
			area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
			JOptionPane.showMessageDialog(this, new JScrollPane(area), "Ranking (top 10)", JOptionPane.PLAIN_MESSAGE);
		} catch (PersistenciaException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro no ranking", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void escolherPastaDados() {
		JFileChooser seletor = new JFileChooser(pastaDados);
		seletor.setDialogTitle("Escolha a pasta de dados do jogo");
		seletor.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
			return;
		}
		File escolhida = seletor.getSelectedFile();
		try {
			Configuracao.prepararPasta(escolhida);
			configuracao.gravarPastaDados(escolhida);
			pastaDados = escolhida;
			registrar("Pasta de dados alterada para " + pastaDados.getAbsolutePath());
		} catch (PersistenciaException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Pasta de dados", JOptionPane.ERROR_MESSAGE);
		}
	}

	// ----------------------------------------------------------------------------------------
	// Atualização da tela
	// ----------------------------------------------------------------------------------------

	private void registrar(String texto) {
		historico.append(texto + "\n\n");
		historico.setCaretPosition(historico.getDocument().getLength());
	}

	/** Copia o estado da partida para a tela e habilita os botões conforme o estado. */
	private void atualizarTela() {
		boolean temPartida = partida != null;
		EstadoPartida estado = temPartida ? partida.getEstado() : null;
		boolean emCombate = estado == EstadoPartida.EM_COMBATE;
		boolean entreEncontros = estado == EstadoPartida.ENTRE_ENCONTROS;

		btnAtacar.setEnabled(emCombate);
		btnDefender.setEnabled(emCombate);
		btnHabilidade.setEnabled(emCombate);
		btnPocao.setEnabled(emCombate || entreEncontros);
		btnAvancar.setEnabled(entreEncontros);
		itemSalvar.setEnabled(temPartida && !partida.isEncerrada());
		btnNovaPartida.setText(temPartida && partida.isEncerrada() ? "Jogar novamente" : "Nova partida");

		if (!temPartida) {
			lblHeroi.setText("Nenhuma partida");
			lblEstado.setText("Aguardando");
			lblInimigo.setText("—");
			for (JLabel l : new JLabel[] { lblHeroiDetalhes, lblEncontro, lblTurnos, lblPocoes, lblPontuacao,
					lblInimigoDetalhes, lblAviso }) {
				l.setText(" ");
			}
			preencherBarra(barraVidaHeroi, "Vida", 0, 1);
			preencherBarra(barraRecurso, "Recurso", 0, 1);
			preencherBarra(barraVidaInimigo, "Vida", 0, 1);
			return;
		}

		Personagem p = partida.getPersonagem();
		lblHeroi.setText(p.getNome() + " — " + p.getClasse());
		preencherBarra(barraVidaHeroi, "Vida", p.getVida(), p.getVidaMaxima());
		preencherBarra(barraRecurso, "Recurso", p.getRecurso(), p.getRecursoMaximo());
		String selos = "";
		if (p.isDefendendo()) {
			selos += "   [defesa ativa]";
		}
		if (p.estaVivo() && p.estaFraco()) {
			selos += "   [FRACO]";
		}
		lblHeroiDetalhes.setText("ATQ " + p.getAtaque() + "  DEF " + p.getDefesa() + selos);
		lblHeroiDetalhes.setForeground(p.estaFraco() ? VERMELHO : lblEncontro.getForeground());
		btnHabilidade.setText(p.getNomeHabilidade() + " (" + p.getCustoHabilidade() + ")");

		Inimigo i = partida.getInimigo();
		lblInimigo.setText(i.getNome());
		preencherBarra(barraVidaInimigo, "Vida", i.getVida(), i.getVidaMaxima());
		lblInimigoDetalhes.setText("ATQ " + i.getAtaque() + "  DEF " + i.getDefesa());
		lblAviso.setText(emCombate && !i.getAviso().isEmpty() ? "Dica: " + i.getAviso() : " ");

		lblEncontro.setText("Encontro " + partida.getEncontro() + " de 3");
		lblTurnos.setText("Turnos jogados: " + partida.getTurnos());
		lblPocoes.setText("Poções: " + partida.getInventario().getPocoes());
		lblPontuacao.setText("Pontuação: " + partida.calcularPontuacao());

		switch (estado) {
		case EM_COMBATE:
			lblEstado.setText("Em combate");
			lblEstado.setForeground(AZUL);
			break;
		case ENTRE_ENCONTROS:
			lblEstado.setText("Encontro vencido!");
			lblEstado.setForeground(AZUL);
			break;
		case VITORIA:
			lblEstado.setText("VITÓRIA!");
			lblEstado.setForeground(VERDE);
			break;
		default:
			lblEstado.setText("DERROTA");
			lblEstado.setForeground(VERMELHO);
		}
	}

	private void preencherBarra(JProgressBar barra, String rotulo, int valor, int maximo) {
		barra.setMaximum(maximo);
		barra.setValue(valor);
		barra.setString(rotulo + ": " + valor + " / " + maximo);
	}
}
