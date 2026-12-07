package guardioes.dominio;

import java.io.Serializable;

/**
 * Inventário do jogador. Faz parte da {@link Partida} (composição): é criado por ela
 * e não existe sem ela.
 */
public class Inventario implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Quantidade de poções disponíveis. */
	private int pocoes;

	/**
	 * Cria o inventário com uma quantidade inicial de poções.
	 *
	 * @param pocoesIniciais quantidade inicial (zero ou mais)
	 */
	public Inventario(int pocoesIniciais) {
		if (pocoesIniciais < 0) {
			throw new IllegalArgumentException("Quantidade de poções não pode ser negativa.");
		}
		this.pocoes = pocoesIniciais;
	}

	/**
	 * Consome uma poção. Confere o estoque antes de descontar.
	 *
	 * @throws AcaoInvalidaException se não houver poção
	 */
	public void consumirPocao() throws AcaoInvalidaException {
		if (pocoes == 0) {
			throw new AcaoInvalidaException("Não há poções no inventário.");
		}
		pocoes--;
	}

	/** Acrescenta uma poção (recompensa sorteada ao vencer um encontro). */
	public void adicionarPocao() {
		pocoes++;
	}

	/**
	 * Retorna quantidade de poções disponíveis.
	 *
	 * @return quantidade de poções disponíveis
	 */
	public int getPocoes() {
		return pocoes;
	}
}
