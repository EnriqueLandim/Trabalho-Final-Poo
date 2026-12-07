package guardioes.dominio;

import java.io.Serializable;
import java.util.Random;

/**
 * Núcleo do jogo: controla encontro, turnos, estado e as ações do jogador.
 * <p>
 * Composição: a partida contém o {@link Personagem}, o {@link Inimigo} atual, o
 * {@link Inventario} e o sorteio ({@link Random}). Ela só conhece os tipos abstratos
 * Personagem e Inimigo; nunca pergunta "é guerreiro?" ou "é leão?".
 * <p>
 * Regra de toda ação: primeiro VALIDA (lança {@link AcaoInvalidaException} sem mudar nada),
 * depois executa. Cada ação válida de combate é um turno completo: ação do jogador e,
 * se o inimigo continuar vivo, a ação do inimigo. Não há laço esperando o jogador:
 * cada clique de botão chama UM método desta classe.
 * <p>
 * A partida não imprime nada: devolve textos para a tela exibir no histórico.
 */
public class Partida implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Herói do jogador (composição). */
	private final Personagem personagem;
	/** Inventário do jogador (composição). */
	private final Inventario inventario;
	/** Fonte de sorteio da partida; é salva junto para recarregar não mudar os sorteios. */
	private final Random sorteio;
	/** Inimigo do encontro atual (composição). */
	private Inimigo inimigo;
	/** Número do encontro atual, de 1 a 3. */
	private int encontro;
	/** Turnos completos jogados. */
	private int turnos;
	/** Estado atual da partida. */
	private EstadoPartida estado;

	/**
	 * Cria uma partida nova no encontro 1, com sorteio comum.
	 *
	 * @param personagem herói escolhido pelo jogador
	 */
	public Partida(Personagem personagem) {
		this(personagem, new Random());
	}

	/**
	 * Cria uma partida nova no encontro 1 usando o sorteio informado.
	 * Os testes passam um {@code new Random(semente)} para que o resultado seja sempre o mesmo.
	 *
	 * @param personagem herói escolhido pelo jogador
	 * @param sorteio    fonte de números aleatórios
	 */
	public Partida(Personagem personagem, Random sorteio) {
		if (personagem == null || sorteio == null) {
			throw new IllegalArgumentException("Personagem e sorteio são obrigatórios.");
		}
		this.personagem = personagem;
		this.sorteio = sorteio;
		this.inventario = new Inventario(Regras.POCOES_INICIAIS);
		this.encontro = 1;
		this.inimigo = criarInimigo(encontro);
		this.turnos = 0;
		this.estado = EstadoPartida.EM_COMBATE;
	}

	/** Dificuldade crescente: 1 = Lagarto, 2 = Urso, 3 = Leão. */
	private static Inimigo criarInimigo(int numeroEncontro) {
		switch (numeroEncontro) {
		case 1:
			return new Lagarto();
		case 2:
			return new Urso();
		default:
			return new Leao();
		}
	}

	// ----------------------------------------------------------------------------------------
	// Ações do jogador
	// ----------------------------------------------------------------------------------------

	/**
	 * Ataque básico do jogador, seguido da ação do inimigo.
	 *
	 * @return relato do turno
	 * @throws AcaoInvalidaException se não houver combate em andamento
	 */
	public String atacar() throws AcaoInvalidaException {
		exigirCombate();
		return concluirTurno(personagem.atacar(inimigo));
	}

	/**
	 * Ativa a defesa do jogador, seguida da ação do inimigo.
	 *
	 * @return relato do turno
	 * @throws AcaoInvalidaException se não houver combate em andamento
	 */
	public String defender() throws AcaoInvalidaException {
		exigirCombate();
		return concluirTurno(personagem.defender());
	}

	/**
	 * Usa a habilidade da classe (polimorfismo), seguida da ação do inimigo.
	 *
	 * @return relato do turno
	 * @throws AcaoInvalidaException se não houver combate ou se faltar recurso
	 */
	public String usarHabilidade() throws AcaoInvalidaException {
		exigirCombate();
		String relato = personagem.usarHabilidade(inimigo); // pode lançar antes de mudar algo
		return concluirTurno(relato);
	}

	/**
	 * Usa uma poção (+30 de vida, sem passar do máximo).
	 * Em combate, conta como turno e o inimigo age depois.
	 * Entre encontros, só cura: não há inimigo nem turno.
	 *
	 * @return relato da ação
	 * @throws AcaoInvalidaException se a partida terminou, se a vida já está cheia
	 *                               ou se não há poções
	 */
	public String usarPocao() throws AcaoInvalidaException {
		if (isEncerrada()) {
			throw new AcaoInvalidaException("A partida terminou. Inicie uma nova partida.");
		}
		if (personagem.estaComVidaCheia()) {
			throw new AcaoInvalidaException("Sua vida já está cheia.");
		}
		inventario.consumirPocao(); // se não houver poção, lança aqui e nada mudou
		int curado = personagem.curar(Regras.CURA_POCAO);
		String relato = personagem.getNome() + " bebe uma poção e recupera " + curado + " de vida.";
		if (estado == EstadoPartida.ENTRE_ENCONTROS) {
			return relato;
		}
		return concluirTurno(relato);
	}

	/**
	 * Começa o próximo encontro. A vida e as poções são mantidas; o herói recupera
	 * METADE do recurso máximo (não tudo: gastar a habilidade à toa tem custo no encontro seguinte).
	 *
	 * @return relato do início do encontro
	 * @throws AcaoInvalidaException se o encontro atual ainda não foi vencido
	 */
	public String avancarEncontro() throws AcaoInvalidaException {
		if (estado != EstadoPartida.ENTRE_ENCONTROS) {
			throw new AcaoInvalidaException("Só é possível avançar depois de vencer o encontro atual.");
		}
		encontro++;
		inimigo = criarInimigo(encontro);
		int recuperado = personagem.recuperarRecurso(personagem.getRecursoMaximo() / 2);
		estado = EstadoPartida.EM_COMBATE;
		return "Encontro " + encontro + " de " + Regras.TOTAL_ENCONTROS + ": " + inimigo.getNome()
				+ " aparece! Você recuperou " + recuperado + " de recurso.";
	}

	// ----------------------------------------------------------------------------------------
	// Fluxo do turno
	// ----------------------------------------------------------------------------------------

	private void exigirCombate() throws AcaoInvalidaException {
		if (estado == EstadoPartida.ENTRE_ENCONTROS) {
			throw new AcaoInvalidaException("Não há inimigo agora: avance para o próximo encontro.");
		}
		if (estado != EstadoPartida.EM_COMBATE) {
			throw new AcaoInvalidaException("A partida terminou. Inicie uma nova partida.");
		}
	}

	/**
	 * Fecha o turno depois da ação do jogador: conta o turno, verifica se o inimigo morreu
	 * (vitória do encontro ou da partida); se não morreu, o inimigo age e verifica a derrota.
	 */
	private String concluirTurno(String relatoJogador) {
		turnos++;
		String relato = relatoJogador;

		if (!inimigo.estaVivo()) {
			relato += "\n" + inimigo.getNome() + " foi derrotado!";
			if (encontro == Regras.TOTAL_ENCONTROS) {
				estado = EstadoPartida.VITORIA;
				relato += "\nVITÓRIA! A relíquia foi recuperada.";
			} else {
				estado = EstadoPartida.ENTRE_ENCONTROS;
				relato += "\n" + sortearRecompensa();
				relato += "\nUse poções se quiser e avance para o próximo encontro.";
			}
			return relato;
		}

		relato += "\n" + inimigo.agir(personagem, sorteio);
		if (!personagem.estaVivo()) {
			estado = EstadoPartida.DERROTA;
			relato += "\nDERROTA! " + personagem.getNome() + " caiu em combate.";
		}
		return relato;
	}

	/**
	 * Sorteio ao vencer o encontro 1 ou 2: 50% de chance de o inimigo deixar uma poção.
	 * <p>
	 * Como o {@code Random} é salvo junto com a partida, carregar o jogo e vencer de novo
	 * dá o MESMO resultado: não adianta recarregar até ganhar a poção.
	 */
	private String sortearRecompensa() {
		if (sorteio.nextInt(100) < Regras.CHANCE_POCAO_DE_RECOMPENSA) {
			inventario.adicionarPocao();
			return "O " + inimigo.getNome() + " deixou cair uma poção! (+1 poção)";
		}
		return "Você revira o lugar, mas não encontra nada.";
	}

	// ----------------------------------------------------------------------------------------
	// Resultado e pontuação
	// ----------------------------------------------------------------------------------------

	/**
	 * Informa se a partida terminou (vitória ou derrota).
	 *
	 * @return {@code true} se não aceita mais ações
	 */
	public boolean isEncerrada() {
		return estado == EstadoPartida.VITORIA || estado == EstadoPartida.DERROTA;
	}

	/**
	 * Quantos encontros já foram vencidos.
	 *
	 * @return de 0 a 3
	 */
	public int getEncontrosVencidos() {
		if (estado == EstadoPartida.VITORIA || estado == EstadoPartida.ENTRE_ENCONTROS) {
			return encontro;
		}
		return encontro - 1;
	}

	/**
	 * Pontuação: {@code 100 × encontros vencidos − 2 × turnos}; na vitória soma
	 * {@code 500 + vida restante + 50 × poções que sobraram}. Nunca é negativa: {@code max(0, total)}.
	 * O bônus das poções premia quem venceu sem depender delas.
	 *
	 * @return pontuação atual
	 */
	public int calcularPontuacao() {
		int pontos = 100 * getEncontrosVencidos() - 2 * turnos;
		if (estado == EstadoPartida.VITORIA) {
			pontos += 500 + personagem.getVida() + Regras.BONUS_POR_POCAO * inventario.getPocoes();
		}
		return Math.max(0, pontos);
	}

	/**
	 * Resultado em texto, para a tela e o ranking.
	 *
	 * @return "Vitória", "Derrota" ou "Em andamento"
	 */
	public String getResultado() {
		if (estado == EstadoPartida.VITORIA) {
			return "Vitória";
		}
		if (estado == EstadoPartida.DERROTA) {
			return "Derrota";
		}
		return "Em andamento";
	}

	/**
	 * Confere se os dados fazem sentido. Usado ao carregar um arquivo, para recusar
	 * salvamentos adulterados ou inconsistentes.
	 * <p>
	 * Além dos limites de cada valor, confere a coerência entre eles: só se salva partida em
	 * andamento; o herói está vivo; o inimigo tem os atributos do inimigo do encontro atual;
	 * em combate o inimigo está vivo; entre encontros ele foi derrotado e ainda falta um encontro.
	 *
	 * @return {@code true} se os valores estão dentro dos limites e são coerentes entre si
	 */
	public boolean estaConsistente() {
		boolean dentroDosLimites = personagem != null && inimigo != null && inventario != null && sorteio != null
				&& estado != null
				&& encontro >= 1 && encontro <= Regras.TOTAL_ENCONTROS
				&& turnos >= 0
				&& personagem.getVida() >= 0 && personagem.getVida() <= personagem.getVidaMaxima()
				&& personagem.getRecurso() >= 0 && personagem.getRecurso() <= personagem.getRecursoMaximo()
				&& inimigo.getVida() >= 0 && inimigo.getVida() <= inimigo.getVidaMaxima()
				&& inventario.getPocoes() >= 0;
		if (!dentroDosLimites || isEncerrada() || !personagem.estaVivo()) {
			return false;
		}
		// o inimigo salvo precisa ter os atributos do inimigo deste encontro (não pode "pular" encontros)
		Inimigo esperado = criarInimigo(encontro);
		if (inimigo.getVidaMaxima() != esperado.getVidaMaxima() || inimigo.getAtaque() != esperado.getAtaque()
				|| inimigo.getDefesa() != esperado.getDefesa()) {
			return false;
		}
		if (estado == EstadoPartida.EM_COMBATE) {
			return inimigo.estaVivo();
		}
		return !inimigo.estaVivo() && encontro < Regras.TOTAL_ENCONTROS; // ENTRE_ENCONTROS
	}

	// ----------------------------------------------------------------------------------------
	// Getters
	// ----------------------------------------------------------------------------------------

	/**
	 * Retorna herói do jogador.
	 *
	 * @return herói do jogador
	 */
	public Personagem getPersonagem() {
		return personagem;
	}

	/**
	 * Retorna inimigo do encontro atual (ou o último derrotado, se estiver entre encontros).
	 *
	 * @return inimigo do encontro atual (ou o último derrotado, se estiver entre encontros)
	 */
	public Inimigo getInimigo() {
		return inimigo;
	}

	/**
	 * Retorna inventário do jogador.
	 *
	 * @return inventário do jogador
	 */
	public Inventario getInventario() {
		return inventario;
	}

	/**
	 * Retorna número do encontro atual, de 1 a 3.
	 *
	 * @return número do encontro atual, de 1 a 3
	 */
	public int getEncontro() {
		return encontro;
	}

	/**
	 * Retorna quantidade de turnos completos jogados.
	 *
	 * @return quantidade de turnos completos jogados
	 */
	public int getTurnos() {
		return turnos;
	}

	/**
	 * Retorna estado atual da partida.
	 *
	 * @return estado atual da partida
	 */
	public EstadoPartida getEstado() {
		return estado;
	}
}
