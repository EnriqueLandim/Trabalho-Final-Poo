package guardioes.dominio;

/**
 * Constantes e fórmula de dano do jogo, reunidas num lugar só para que
 * os valores fiquem fáceis de achar, documentar e testar.
 * <p>
 * A classe não tem objetos: o construtor é privado e tudo é {@code static}.
 */
public final class Regras {

	/** Menor dano possível de qualquer golpe. Evita que um ataque cause 0 ou dano negativo. */
	public static final int DANO_MINIMO = 1;

	/** Quantidade de vida que uma poção recupera. */
	public static final int CURA_POCAO = 30;

	/** Quantidade de poções com que o jogador começa a partida. */
	public static final int POCOES_INICIAIS = 2;

	/** Quantidade de encontros que o jogador precisa vencer. */
	public static final int TOTAL_ENCONTROS = 3;

	/** Chance, em porcentagem, de o inimigo derrotado deixar uma poção (sorteio ao vencer o encontro 1 ou 2). */
	public static final int CHANCE_POCAO_DE_RECOMPENSA = 50;

	/** Pontos extras, na vitória, por poção que sobrou no inventário. */
	public static final int BONUS_POR_POCAO = 50;

	private Regras() {
		// não se cria objeto desta classe
	}

	/**
	 * Calcula o dano básico de um golpe: {@code max(DANO_MINIMO, ataque - defesa)}.
	 *
	 * @param ataque força do golpe
	 * @param defesa defesa de quem recebe o golpe
	 * @return dano a aplicar, nunca menor que {@link #DANO_MINIMO}
	 */
	public static int calcularDano(int ataque, int defesa) {
		return Math.max(DANO_MINIMO, ataque - defesa);
	}
}
