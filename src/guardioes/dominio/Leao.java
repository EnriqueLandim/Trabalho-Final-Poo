package guardioes.dominio;

import java.util.Random;

/**
 * Encontro 3 (difícil). Segue um ciclo de 4 ações que o jogador consegue prever:
 * Mordida, Mordida, Bote (ataque + 15) e, cansado depois do bote, fica ofegante e não ataca.
 * <p>
 * Ideia: o chefe é forte, mas dá janelas. Quem lê o aviso se defende antes do bote e
 * ataca com tudo enquanto ele está ofegante.
 */
public class Leao extends Inimigo {

	private static final long serialVersionUID = 1L;

	/** Quantas ações o leão já fez; o resto da divisão por 4 diz em que ponto do ciclo ele está. */
	private int acoesRealizadas;

	/** Cria um leão com vida 100, ataque 18 e defesa 5. */
	public Leao() {
		super("Leão", 100, 18, 5);
		acoesRealizadas = 0;
	}

	/** Ação 1 e 2 do ciclo: Mordida. Ação 3: Bote. Ação 4: ofegante (sem dano). */
	@Override
	public String agir(Personagem alvo, Random sorteio) {
		acoesRealizadas++;
		int posicaoNoCiclo = acoesRealizadas % 4;
		if (posicaoNoCiclo == 3) {
			return golpear(alvo, getAtaque() + 15, "Bote");
		}
		if (posicaoNoCiclo == 0) {
			return "O Leão está ofegante depois do bote e não ataca.";
		}
		return golpear(alvo, getAtaque(), "Mordida");
	}

	/** Avisa o que vem na próxima ação: o bote ou a pausa para recuperar o fôlego. */
	@Override
	public String getAviso() {
		int proxima = (acoesRealizadas + 1) % 4;
		if (proxima == 3) {
			return "Vai dar o bote!";
		}
		if (proxima == 0) {
			return "Ofegante: não vai atacar.";
		}
		return "";
	}
}
