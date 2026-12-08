package guardioes.dominio;

/**
 * Arqueiro: equilíbrio entre vida e ataque.
 * Habilidade "Tiro Certeiro": um disparo que ignora a defesa do inimigo.
 */
public class Arqueiro extends Personagem {

	private static final long serialVersionUID = 1L;

	/**
	 * Cria um arqueiro com vida 100, ataque 18, defesa 5 e foco 30 (habilidade custa 10).
	 *
	 * @param nome nome informado pelo jogador
	 * @throws NomeInvalidoException se o nome não respeitar as regras
	 */
	public Arqueiro(String nome) throws NomeInvalidoException {
		super(nome, 100, 18, 5, 30, 10);
	}

	@Override
	public String getClasse() {
		return "Arqueiro";
	}

	@Override
	public String getNomeHabilidade() {
		return "Tiro Certeiro";
	}

	/** Dano = ataque + 10, sem descontar a defesa do inimigo. */
	@Override
	protected String aplicarHabilidade(Inimigo alvo) {
		int dano = alvo.receberDano(getAtaque() + 10);
		return getNome() + " usa Tiro Certeiro, ignora a defesa e causa " + dano + " de dano em "
				+ alvo.getNome() + ".";
	}
}
