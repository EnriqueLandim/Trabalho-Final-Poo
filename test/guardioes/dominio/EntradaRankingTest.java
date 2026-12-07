package guardioes.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Testes da ordenação do ranking. */
class EntradaRankingTest {

	@Test
	@DisplayName("Ranking (+): ordena por pontuação decrescente; empate por menos turnos; depois nome")
	void ordenaComDesempate() {
		List<EntradaRanking> lista = new ArrayList<>();
		lista.add(new EntradaRanking("Caio", "Mago", 500, 20, "Vitória"));
		lista.add(new EntradaRanking("Bia", "Arqueiro", 800, 15, "Vitória"));
		lista.add(new EntradaRanking("Ana", "Guerreiro", 500, 12, "Vitória"));
		lista.add(new EntradaRanking("Abel", "Guerreiro", 500, 12, "Vitória"));

		Collections.sort(lista);

		assertEquals("Bia", lista.get(0).getNome());  // maior pontuação
		assertEquals("Abel", lista.get(1).getNome()); // 500 e 12 turnos, nome antes de "Ana"
		assertEquals("Ana", lista.get(2).getNome());
		assertEquals("Caio", lista.get(3).getNome()); // 500 mas 20 turnos
	}

	@Test
	@DisplayName("Ranking (−): rejeita pontuação negativa e nome com ponto e vírgula")
	void rejeitaDadosInvalidos() {
		assertThrows(IllegalArgumentException.class, () -> new EntradaRanking("Ana", "Mago", -1, 3, "Derrota"));
		assertThrows(IllegalArgumentException.class, () -> new EntradaRanking("A;B", "Mago", 10, 3, "Derrota"));
	}
}
