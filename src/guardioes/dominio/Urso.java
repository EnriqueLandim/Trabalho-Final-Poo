package guardioes.dominio;

import java.util.Random;

/**
 * Encontro 2 (médio). Decide por sorteio: 30% de chance de "Patada Pesada" (ataque + 10).
 * Mas se o herói estiver fraco (1/3 da vida ou menos), o urso sente o cheiro de sangue
 * e usa a Patada Pesada sempre.
 * <p>
 * Ideia: o jogador que deixa a vida cair demais é punido; vale usar a poção antes.
 */
public class Urso extends Inimigo {

	private static final long serialVersionUID = 1L;

	/** Chance, em porcentagem, de o urso usar a Patada Pesada quando o herói não está fraco. */
	public static final int CHANCE_PATADA_PESADA = 30;

	/** Cria um urso com vida 70, ataque 15 e defesa 4. */
	public Urso() {
		super("Urso", 70, 15, 4);
	}

	/** Herói fraco: Patada Pesada garantida. Senão, sorteia de 0 a 99 e abaixo de 30 usa a Patada Pesada. */
	@Override
	public String agir(Personagem alvo, Random sorteio) {
		if (alvo.estaFraco()) {
			return "O Urso percebe que você está fraco e avança! " + golpear(alvo, getAtaque() + 10, "Patada Pesada");
		}
		if (sorteio.nextInt(100) < CHANCE_PATADA_PESADA) {
			return golpear(alvo, getAtaque() + 10, "Patada Pesada");
		}
		return golpear(alvo, getAtaque(), "Patada");
	}
}
