package guardioes.dominio;

/**
 * Mago: pouca vida e defesa, ataque alto.
 * Habilidade "Drenar Vida": causa dano e recupera metade desse dano como vida.
 */
public class Mago extends Personagem {

	private static final long serialVersionUID = 1L;

	/**
	 * Cria um mago com vida 90, ataque 20, defesa 3 e mana 40 (habilidade custa 15).
	 *
	 * @param nome nome informado pelo jogador
	 * @throws NomeInvalidoException se o nome não respeitar as regras
	 */
	public Mago(String nome) throws NomeInvalidoException {
		super(nome, 90, 20, 3, 40, 15);
	}

	@Override
	public String getClasse() {
		return "Mago";
	}

	@Override
	public String getNomeHabilidade() {
		return "Drenar Vida";
	}

	/** Dano = {@code max(1, ataque + 10 - defesa)}; cura metade do dano causado (sem passar do máximo). */
	@Override
	protected String aplicarHabilidade(Inimigo alvo) {
		int dano = alvo.receberDano(Regras.calcularDano(getAtaque() + 10, alvo.getDefesa()));
		int curado = curar(dano / 2);
		return getNome() + " usa Drenar Vida: causa " + dano + " de dano em " + alvo.getNome()
				+ " e recupera " + curado + " de vida.";
	}
}
