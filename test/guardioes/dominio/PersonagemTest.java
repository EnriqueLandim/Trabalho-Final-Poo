package guardioes.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Testes do personagem: construção, dano, defesa, habilidade e limites de vida. */
class PersonagemTest {

	@Test
	@DisplayName("Caso 3 (+): defesa reduz só o próximo dano e depois expira")
	void defesaReduzProximoDanoEDepoisExpira() throws Exception {
		Personagem heroi = new Guerreiro("Ana");

		heroi.defender();
		int primeiro = heroi.receberDano(20);
		int segundo = heroi.receberDano(20);

		assertEquals(10, primeiro);          // metade
		assertEquals(20, segundo);           // defesa já expirou
		assertFalse(heroi.isDefendendo());
		assertEquals(120 - 10 - 20, heroi.getVida());
	}

	@Test
	@DisplayName("Caso 4 (+): habilidade chamada pela referência abstrata executa a da subclasse e gasta recurso")
	void habilidadePelaReferenciaAbstrataUsaComportamentoDaSubclasse() throws Exception {
		Personagem arqueiro = new Arqueiro("Bia");   // variável do tipo abstrato
		Personagem guerreiro = new Guerreiro("Caio");
		Inimigo alvo1 = new Lagarto();                // vida 50, defesa 2 (Lagarto)
		Inimigo alvo2 = new Lagarto();

		arqueiro.usarHabilidade(alvo1);   // Tiro Certeiro: ataque 18 + 10, ignora defesa
		guerreiro.usarHabilidade(alvo2);  // Golpe Duplo: 2 x (16 - 2)

		assertEquals(50 - 28, alvo1.getVida());
		assertEquals(50 - 28, alvo2.getVida());
		assertEquals(30 - 10, arqueiro.getRecurso());
		assertEquals(30 - 10, guerreiro.getRecurso());
	}

	@Test
	@DisplayName("Caso 4b (+): Drenar Vida do mago causa dano e cura metade do dano")
	void drenarVidaCausaDanoECura() throws Exception {
		Personagem mago = new Mago("Duda");
		Inimigo alvo = new Lagarto();
		mago.receberDano(40);                 // vida 90 -> 50

		mago.usarHabilidade(alvo);            // dano = 20 + 10 - 2 = 28; cura 14

		assertEquals(50 - 28, alvo.getVida());
		assertEquals(50 + 14, mago.getVida());
		assertEquals(40 - 15, mago.getRecurso());
	}

	@Test
	@DisplayName("Caso 6 (−): construtor rejeita nome vazio, nulo, longo ou com ponto e vírgula")
	void construtorRejeitaNomeInvalido() {
		assertThrows(NomeInvalidoException.class, () -> new Guerreiro(""));
		assertThrows(NomeInvalidoException.class, () -> new Arqueiro("   "));
		assertThrows(NomeInvalidoException.class, () -> new Mago(null));
		assertThrows(NomeInvalidoException.class, () -> new Mago("NomeComMaisDeVinteLetras"));
		assertThrows(NomeInvalidoException.class, () -> new Guerreiro("Ana;Maria"));
	}

	@Test
	@DisplayName("Limite (+): cura não passa da vida máxima")
	void curaNaoPassaDoMaximo() throws Exception {
		Personagem heroi = new Arqueiro("Eva");
		heroi.receberDano(10);                // vida 100 -> 90

		int curado = heroi.curar(30);

		assertEquals(10, curado);
		assertEquals(heroi.getVidaMaxima(), heroi.getVida());
	}

	@Test
	@DisplayName("Limite (+): vida não fica negativa e o personagem derrotado não está vivo")
	void vidaNaoFicaNegativa() throws Exception {
		Personagem heroi = new Mago("Fábio");

		heroi.receberDano(999);

		assertEquals(0, heroi.getVida());
		assertFalse(heroi.estaVivo());
	}

	@Test
	@DisplayName("Limite (+): herói fica fraco com exatamente 1/3 da vida, não antes")
	void limiteDeHeroiFraco() throws Exception {
		Personagem heroi = new Guerreiro("Gil"); // vida máxima 120: fraco com 40 ou menos

		heroi.receberDano(79);                   // vida 41
		boolean fracoCom41 = heroi.estaFraco();
		heroi.receberDano(1);                    // vida 40

		assertFalse(fracoCom41);
		assertTrue(heroi.estaFraco());
	}

	@Test
	@DisplayName("Limite (+): dano mínimo é 1 mesmo com defesa maior que o ataque")
	void danoMinimoEhUm() {
		assertEquals(1, Regras.calcularDano(5, 50));
		assertTrue(Regras.calcularDano(30, 10) == 20);
	}
}
