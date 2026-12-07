package guardioes.dominio;

import java.util.Random;

/**
 * Sorteio "de mentira" para os testes: {@code nextInt} devolve sempre o mesmo número.
 * Com 0 todo sorteio "dá certo" (Patada Pesada, poção de recompensa);
 * com 99 todo sorteio "dá errado". Assim cada teste escolhe o ramo que quer verificar.
 */
class SorteioFixo extends Random {

	private static final long serialVersionUID = 1L;

	private final int valor;

	SorteioFixo(int valor) {
		this.valor = valor;
	}

	@Override
	public int nextInt(int limite) {
		return valor;
	}
}
