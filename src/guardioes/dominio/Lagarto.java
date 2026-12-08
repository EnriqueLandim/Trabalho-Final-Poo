package guardioes.dominio;

import java.util.Random;

/**
 * Encontro 1 (fácil). Morde sempre, mas tem um truque: quando fica com 20 de vida ou menos,
 * solta a cauda e recupera 15 de vida. Isso acontece uma única vez por combate.
 * <p>
 * Ideia: o primeiro inimigo ensina o jogador a ler os avisos do cartão do inimigo
 * ("vai soltar a cauda") e a guardar um golpe forte para depois do truque.
 */
public class Lagarto extends Inimigo {

	private static final long serialVersionUID = 1L;

	/** Vida em que o lagarto usa o truque da cauda. */
	private static final int VIDA_PARA_SOLTAR_CAUDA = 20;

	/** Quanto de vida o lagarto recupera ao soltar a cauda. */
	private static final int CURA_DA_CAUDA = 15;

	/** Se o lagarto já usou o truque (só pode uma vez). */
	private boolean caudaSolta;

	/** Cria um lagarto com vida 50, ataque 12 e defesa 2. */
	public Lagarto() {
		super("Lagarto", 50, 12, 2);
		caudaSolta = false;
	}

	/** Se estiver ferido e ainda tiver a cauda, solta a cauda e se cura; senão, morde. */
	@Override
	public String agir(Personagem alvo, Random sorteio) {
		if (!caudaSolta && getVida() <= VIDA_PARA_SOLTAR_CAUDA) {
			caudaSolta = true;
			int curado = curar(CURA_DA_CAUDA);
			return "O Lagarto solta a cauda para escapar e recupera " + curado + " de vida!";
		}
		return golpear(alvo, getAtaque(), "Mordida");
	}

	@Override
	public String getAviso() {
		if (!caudaSolta && getVida() <= VIDA_PARA_SOLTAR_CAUDA) {
			return "Ferido: vai soltar a cauda!";
		}
		return "";
	}
}
