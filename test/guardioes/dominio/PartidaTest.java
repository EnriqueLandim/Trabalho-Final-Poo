package guardioes.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes da partida e das decisões dos inimigos. Usam {@code new Random(42)} (semente fixa:
 * sempre os mesmos números) ou {@link SorteioFixo} (força um ramo do sorteio).
 */
class PartidaTest {

	private Partida novaPartida(Personagem heroi) {
		return new Partida(heroi, new Random(42));
	}

	/** Deixa o inimigo atual com 1 de vida e ataca: o encontro termina neste turno. */
	static void vencerEncontroAtual(Partida partida) throws AcaoInvalidaException {
		Inimigo inimigo = partida.getInimigo();
		inimigo.receberDano(inimigo.getVida() - 1);
		partida.atacar();
	}

	// ----------------------------------------------------------------------------------------
	// Matriz do enunciado
	// ----------------------------------------------------------------------------------------

	@Test
	@DisplayName("Caso 1 (+): partida nova começa válida, com personagem, inimigo e 2 poções")
	void construcaoValidaInicializaAtributosEInventario() throws Exception {
		Partida partida = novaPartida(new Guerreiro("  Ana  "));
		Personagem heroi = partida.getPersonagem();

		assertEquals("Ana", heroi.getNome());   // espaços das pontas removidos
		assertEquals("Guerreiro", heroi.getClasse());
		assertEquals(120, heroi.getVida());
		assertEquals(30, heroi.getRecurso());
		assertEquals(2, partida.getInventario().getPocoes());
		assertEquals(1, partida.getEncontro());
		assertEquals(0, partida.getTurnos());
		assertEquals("Lagarto", partida.getInimigo().getNome());
		assertEquals(EstadoPartida.EM_COMBATE, partida.getEstado());
	}

	@Test
	@DisplayName("Caso 2 (+): ataque calcula o dano pela fórmula e o inimigo responde no mesmo turno")
	void ataqueCalculaDanoEAtualizaVida() throws Exception {
		Partida partida = novaPartida(new Guerreiro("Ana"));

		partida.atacar();

		assertEquals(50 - (16 - 2), partida.getInimigo().getVida());     // dano do herói
		assertEquals(120 - (12 - 8), partida.getPersonagem().getVida()); // mordida do lagarto
		assertEquals(1, partida.getTurnos());
	}

	@Test
	@DisplayName("Caso 7 (−): habilidade sem recurso é recusada sem mudar nada nem gastar turno")
	void habilidadeSemRecursoEhRecusada() throws Exception {
		Partida partida = novaPartida(new Guerreiro("Ana"));
		vencerEncontroAtual(partida);
		partida.avancarEncontro();
		vencerEncontroAtual(partida);
		partida.avancarEncontro(); // Leão: vida 100, aguenta 3 Golpes Duplos
		partida.usarHabilidade();
		partida.usarHabilidade();
		partida.usarHabilidade(); // 30 de vigor, 10 por uso: acabou
		int turnos = partida.getTurnos();
		int vidaHeroi = partida.getPersonagem().getVida();
		int vidaInimigo = partida.getInimigo().getVida();

		assertThrows(AcaoInvalidaException.class, () -> partida.usarHabilidade());

		assertEquals(turnos, partida.getTurnos());
		assertEquals(vidaHeroi, partida.getPersonagem().getVida());
		assertEquals(vidaInimigo, partida.getInimigo().getVida());
		assertEquals(0, partida.getPersonagem().getRecurso());
	}

	@Test
	@DisplayName("Caso 8 (−): poção com estoque vazio é recusada sem mudar nada")
	void pocaoSemEstoqueEhRecusada() throws Exception {
		Partida partida = novaPartida(new Guerreiro("Ana"));
		partida.getPersonagem().receberDano(100); // vida 20: espaço para curar
		partida.usarPocao();
		partida.usarPocao();
		int turnos = partida.getTurnos();
		int vida = partida.getPersonagem().getVida();

		assertThrows(AcaoInvalidaException.class, () -> partida.usarPocao());

		assertEquals(0, partida.getInventario().getPocoes());
		assertEquals(turnos, partida.getTurnos());
		assertEquals(vida, partida.getPersonagem().getVida());
	}

	@Test
	@DisplayName("Caso 10 (−): depois da derrota toda ação é bloqueada e o estado final se mantém")
	void acaoAposFimDaPartidaEhBloqueada() throws Exception {
		Partida partida = novaPartida(new Mago("Duda"));
		partida.getPersonagem().receberDano(89); // fica com 1 de vida
		partida.atacar();                         // lagarto sobrevive e derruba o mago
		assertEquals(EstadoPartida.DERROTA, partida.getEstado());
		int turnos = partida.getTurnos();
		int pontos = partida.calcularPontuacao();

		assertThrows(AcaoInvalidaException.class, () -> partida.atacar());
		assertThrows(AcaoInvalidaException.class, () -> partida.defender());
		assertThrows(AcaoInvalidaException.class, () -> partida.usarHabilidade());
		assertThrows(AcaoInvalidaException.class, () -> partida.usarPocao());
		assertThrows(AcaoInvalidaException.class, () -> partida.avancarEncontro());

		assertEquals(EstadoPartida.DERROTA, partida.getEstado());
		assertEquals(turnos, partida.getTurnos());
		assertEquals(pontos, partida.calcularPontuacao());
	}

	// ----------------------------------------------------------------------------------------
	// Encontros, recompensa e pontuação
	// ----------------------------------------------------------------------------------------

	@Test
	@DisplayName("Transição (+): vida mantida, metade do recurso recuperada, poção sorteada e inimigo mais forte")
	void transicaoDeEncontro() throws Exception {
		Partida partida = new Partida(new Guerreiro("Eva"), new SorteioFixo(0)); // sorteio sempre favorável
		partida.usarHabilidade(); // Lagarto 50 -> 22; vigor 30 -> 20
		partida.usarHabilidade(); // derrota o Lagarto; vigor 20 -> 10
		assertEquals(EstadoPartida.ENTRE_ENCONTROS, partida.getEstado());
		assertEquals(3, partida.getInventario().getPocoes()); // ganhou a poção sorteada
		int vida = partida.getPersonagem().getVida();

		assertThrows(AcaoInvalidaException.class, () -> partida.atacar()); // não há inimigo
		String relato = partida.avancarEncontro();

		assertEquals(2, partida.getEncontro());
		assertEquals("Urso", partida.getInimigo().getNome());
		assertEquals(vida, partida.getPersonagem().getVida());
		assertEquals(10 + 30 / 2, partida.getPersonagem().getRecurso());
		assertTrue(relato.contains("recuperou 15"));
	}

	@Test
	@DisplayName("Recompensa (−): quando o sorteio não favorece, nenhuma poção é acrescentada")
	void recompensaPodeNaoVir() throws Exception {
		Partida partida = new Partida(new Guerreiro("Eva"), new SorteioFixo(99));

		vencerEncontroAtual(partida);

		assertEquals(2, partida.getInventario().getPocoes());
	}

	@Test
	@DisplayName("Vitória (+): vencer o 3º encontro encerra a partida e soma o bônus das poções")
	void vitoriaNoTerceiroEncontro() throws Exception {
		Partida partida = new Partida(new Guerreiro("Ana"), new SorteioFixo(99)); // sem poções extras
		vencerEncontroAtual(partida);
		partida.avancarEncontro();
		vencerEncontroAtual(partida);
		partida.avancarEncontro();
		vencerEncontroAtual(partida);

		assertEquals(EstadoPartida.VITORIA, partida.getEstado());
		assertTrue(partida.isEncerrada());
		// 100 x 3 encontros - 2 x 3 turnos + 500 + vida 120 + 50 x 2 poções
		assertEquals(300 - 6 + 500 + 120 + 100, partida.calcularPontuacao());
	}

	@Test
	@DisplayName("Limite (+): pontuação nunca é negativa")
	void pontuacaoNuncaNegativa() throws Exception {
		Partida partida = novaPartida(new Guerreiro("Ana"));
		partida.defender();
		partida.defender(); // 2 turnos sem vencer nada: 0 - 4 viraria negativo

		assertEquals(0, partida.calcularPontuacao());
	}

	// ----------------------------------------------------------------------------------------
	// Decisões de cada inimigo
	// ----------------------------------------------------------------------------------------

	@Test
	@DisplayName("Lagarto (+): com 20 de vida ou menos solta a cauda e se cura, uma única vez")
	void lagartoSoltaCaudaUmaVez() throws Exception {
		Personagem heroi = new Guerreiro("Ana");
		Inimigo lagarto = new Lagarto();
		lagarto.receberDano(30); // vida 20

		assertEquals("Ferido: vai soltar a cauda!", lagarto.getAviso());
		lagarto.agir(heroi, new Random(42));
		assertEquals(35, lagarto.getVida());
		lagarto.receberDano(20); // vida 15
		lagarto.agir(heroi, new Random(42)); // não tem mais cauda: morde

		assertEquals(15, lagarto.getVida());
		assertEquals(120 - (12 - 8), heroi.getVida());
	}

	@Test
	@DisplayName("Urso (+): usa Patada Pesada quando o sorteio dá menos de 30")
	void ursoDecidePeloSorteio() throws Exception {
		Personagem heroi = new Guerreiro("Ana"); // defesa 8

		String relato = new Urso().agir(heroi, new SorteioFixo(0));

		assertTrue(relato.contains("Patada Pesada"));
		assertEquals(120 - (15 + 10 - 8), heroi.getVida());
	}

	@Test
	@DisplayName("Urso (+): com o herói fraco usa Patada Pesada mesmo com sorteio desfavorável")
	void ursoAtacaHeroiFraco() throws Exception {
		Personagem heroi = new Guerreiro("Ana");
		heroi.receberDano(80); // vida 40 = 1/3 de 120: fraco

		String relato = new Urso().agir(heroi, new SorteioFixo(99));

		assertTrue(relato.contains("fraco"));
		assertEquals(40 - (15 + 10 - 8), heroi.getVida());
	}

	@Test
	@DisplayName("Leão (+): ciclo Mordida, Mordida, Bote e ofegante, com aviso antes")
	void leaoSegueOCicloDoBote() throws Exception {
		Personagem heroi = new Guerreiro("Ana");
		Inimigo leao = new Leao();
		Random sorteio = new Random(42);

		leao.agir(heroi, sorteio);
		leao.agir(heroi, sorteio);                     // 2 mordidas: 120 - 10 - 10
		assertEquals("Vai dar o bote!", leao.getAviso());
		String bote = leao.agir(heroi, sorteio);       // 18 + 15 - 8 = 25
		assertEquals("Ofegante: não vai atacar.", leao.getAviso());
		String pausa = leao.agir(heroi, sorteio);

		assertTrue(bote.contains("Bote"));
		assertTrue(pausa.contains("ofegante"));
		assertEquals(120 - 10 - 10 - 25, heroi.getVida());
	}
}
