package guardioes.dominio;

/**
 * Uma linha do ranking: nome, classe, pontuação, turnos e resultado.
 * <p>
 * Implementa {@link Comparable} para que {@code Collections.sort} saiba ordenar:
 * maior pontuação primeiro; empate → menos turnos; novo empate → nome em ordem alfabética.
 */
public class EntradaRanking implements Comparable<EntradaRanking> {

	private final String nome;
	private final String classe;
	private final int pontuacao;
	private final int turnos;
	private final String resultado;

	/**
	 * Cria uma linha do ranking com dados já conferidos.
	 *
	 * @param nome      nome do jogador (sem ponto e vírgula)
	 * @param classe    classe do personagem
	 * @param pontuacao pontuação final (zero ou mais)
	 * @param turnos    turnos jogados (zero ou mais)
	 * @param resultado "Vitória" ou "Derrota"
	 */
	public EntradaRanking(String nome, String classe, int pontuacao, int turnos, String resultado) {
		if (nome == null || nome.isBlank() || nome.contains(";") || classe == null || classe.isBlank()
				|| resultado == null || resultado.isBlank() || pontuacao < 0 || turnos < 0) {
			throw new IllegalArgumentException("Dados do ranking inválidos.");
		}
		this.nome = nome;
		this.classe = classe;
		this.pontuacao = pontuacao;
		this.turnos = turnos;
		this.resultado = resultado;
	}

	/**
	 * Cria a linha do ranking a partir de uma partida encerrada.
	 *
	 * @param partida partida que terminou
	 */
	public EntradaRanking(Partida partida) {
		this(partida.getPersonagem().getNome(), partida.getPersonagem().getClasse(),
				partida.calcularPontuacao(), partida.getTurnos(), partida.getResultado());
	}

	/**
	 * Regra de ordenação do ranking. Valor negativo = esta entrada vem antes da outra.
	 *
	 * @param outra entrada comparada
	 * @return negativo, zero ou positivo
	 */
	@Override
	public int compareTo(EntradaRanking outra) {
		if (pontuacao != outra.pontuacao) {
			return outra.pontuacao - pontuacao; // decrescente
		}
		if (turnos != outra.turnos) {
			return turnos - outra.turnos; // crescente: menos turnos vem antes
		}
		return nome.compareToIgnoreCase(outra.nome);
	}

	/**
	 * Monta a linha do arquivo texto no formato {@code nome;classe;pontuacao;turnos;resultado}.
	 *
	 * @return linha para gravar em ranking.txt
	 */
	public String paraLinhaDeArquivo() {
		return nome + ";" + classe + ";" + pontuacao + ";" + turnos + ";" + resultado;
	}

	/**
	 * Retorna nome do jogador.
	 *
	 * @return nome do jogador
	 */
	public String getNome() {
		return nome;
	}

	/**
	 * Retorna classe do personagem.
	 *
	 * @return classe do personagem
	 */
	public String getClasse() {
		return classe;
	}

	/**
	 * Retorna pontuação final.
	 *
	 * @return pontuação final
	 */
	public int getPontuacao() {
		return pontuacao;
	}

	/**
	 * Retorna turnos jogados.
	 *
	 * @return turnos jogados
	 */
	public int getTurnos() {
		return turnos;
	}

	/**
	 * Retorna "Vitória" ou "Derrota".
	 *
	 * @return "Vitória" ou "Derrota"
	 */
	public String getResultado() {
		return resultado;
	}
}
