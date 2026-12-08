package guardioes.dominio;

public class Guerreiro extends Personagem {

	private static final long serialVersionUID = 1L;

	/**
	 * Cria um guerreiro com vida 120, ataque 16, defesa 8 e vigor 30 (habilidade custa 10).
	 *
	 * @param nome nome informado pelo jogador
	 * @throws NomeInvalidoException se o nome não respeitar as regras
	 */
	public Guerreiro(String nome) throws NomeInvalidoException {
		super(nome, 120, 16, 8, 30, 10);
	}

	@Override
	public String getClasse() {
		return "Guerreiro";
	}

	@Override
	public String getNomeHabilidade() {
		return "Golpe Duplo";
	}

	/** Dois ataques básicos seguidos: cada um causa {@code max(1, ataque - defesa)}. */
	@Override
	protected String aplicarHabilidade(Inimigo alvo) {
		int primeiro = alvo.receberDano(Regras.calcularDano(getAtaque(), alvo.getDefesa()));
		int segundo = alvo.receberDano(Regras.calcularDano(getAtaque(), alvo.getDefesa()));
		return getNome() + " usa Golpe Duplo: " + primeiro + " + " + segundo + " de dano em "
				+ alvo.getNome() + ".";
	}
}
