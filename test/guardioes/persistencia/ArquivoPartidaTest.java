package guardioes.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import guardioes.dominio.Arqueiro;
import guardioes.dominio.Partida;

/**
 * Testes do salvamento. {@code @TempDir} cria uma pasta temporária nova para cada teste,
 * então os dados reais do jogador nunca são tocados.
 */
class ArquivoPartidaTest {

	/** Partida no encontro 2, com dano, recurso gasto e uma poção usada. */
	private Partida partidaEmAndamento() throws Exception {
		Partida partida = new Partida(new Arqueiro("Ana Lúcia"), new Random(7));
		partida.usarHabilidade();
		partida.getInimigo().receberDano(partida.getInimigo().getVida() - 1);
		partida.atacar();              // vence o Lagarto
		partida.avancarEncontro();     // encontro 2: Urso
		partida.atacar();
		partida.defender();
		partida.usarPocao();
		return partida;
	}

	@Test
	@DisplayName("Caso 5 (+): salvar e carregar preserva o estado completo e os próximos sorteios")
	void salvarECarregarPreservaEstadoCompleto(@TempDir Path pasta) throws Exception {
		File pastaComAcento = new File(pasta.toFile(), "Meus Jogos ção");
		Configuracao.prepararPasta(pastaComAcento);
		ArquivoPartida arquivo = new ArquivoPartida(pastaComAcento);
		Partida original = partidaEmAndamento();

		arquivo.salvar(original);
		Partida carregada = arquivo.carregar();

		assertEquals(original.getPersonagem().getNome(), carregada.getPersonagem().getNome());
		assertEquals(original.getPersonagem().getClasse(), carregada.getPersonagem().getClasse());
		assertEquals(original.getPersonagem().getVida(), carregada.getPersonagem().getVida());
		assertEquals(original.getPersonagem().getRecurso(), carregada.getPersonagem().getRecurso());
		assertEquals(original.getPersonagem().isDefendendo(), carregada.getPersonagem().isDefendendo());
		assertEquals(original.getInventario().getPocoes(), carregada.getInventario().getPocoes());
		assertEquals(original.getEncontro(), carregada.getEncontro());
		assertEquals(original.getTurnos(), carregada.getTurnos());
		assertEquals(original.getEstado(), carregada.getEstado());
		assertEquals(original.getInimigo().getNome(), carregada.getInimigo().getNome());
		assertEquals(original.getInimigo().getVida(), carregada.getInimigo().getVida());
		// o Random também foi salvo: as duas partidas continuam exatamente iguais
		assertEquals(original.atacar(), carregada.atacar());
		assertEquals(original.atacar(), carregada.atacar());
		assertFalse(new File(pastaComAcento, "partida.sav.tmp").exists());
	}

	@Test
	@DisplayName("Caso 9 (−): arquivo corrompido é recusado e a partida atual continua intacta")
	void arquivoCorrompidoEhRecusadoEPreservaPartidaAtual(@TempDir Path pasta) throws Exception {
		ArquivoPartida arquivo = new ArquivoPartida(pasta.toFile());
		try (PrintWriter lixo = new PrintWriter(arquivo.getArquivo(), "UTF-8")) {
			lixo.println("isto não é um salvamento");
		}
		Partida atual = partidaEmAndamento();
		int vida = atual.getPersonagem().getVida();
		int turnos = atual.getTurnos();

		Partida emUso = atual;
		try {
			emUso = arquivo.carregar(); // a tela faz exatamente assim
		} catch (PersistenciaException e) {
			assertTrue(e.getMessage().contains("corrompido"));
		}

		assertTrue(emUso == atual); // continua o MESMO objeto
		assertEquals(vida, emUso.getPersonagem().getVida());
		assertEquals(turnos, emUso.getTurnos());
	}

	@Test
	@DisplayName("Negativo (−): versão incompatível e arquivo inexistente são recusados com mensagem")
	void versaoIncompativelEArquivoInexistente(@TempDir Path pasta) throws Exception {
		ArquivoPartida arquivo = new ArquivoPartida(pasta.toFile());
		assertThrows(PersistenciaException.class, () -> arquivo.carregar()); // não existe

		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(arquivo.getArquivo()))) {
			oos.writeUTF(ArquivoPartida.IDENTIFICADOR);
			oos.writeInt(99);
		}
		PersistenciaException erro = assertThrows(PersistenciaException.class, () -> arquivo.carregar());
		assertTrue(erro.getMessage().contains("versão"));
	}

	@Test
	@DisplayName("Negativo (−): partida encerrada não é salva e o salvamento anterior fica intacto")
	void partidaEncerradaNaoEhSalva(@TempDir Path pasta) throws Exception {
		ArquivoPartida arquivo = new ArquivoPartida(pasta.toFile());
		Partida valida = partidaEmAndamento();
		arquivo.salvar(valida);
		long tamanhoAntes = arquivo.getArquivo().length();

		Partida perdida = new Partida(new Arqueiro("Bia"), new Random(1));
		perdida.getPersonagem().receberDano(99);
		perdida.atacar(); // derrota

		assertThrows(PersistenciaException.class, () -> arquivo.salvar(perdida));
		assertEquals(tamanhoAntes, arquivo.getArquivo().length());
		assertEquals("Ana Lúcia", arquivo.carregar().getPersonagem().getNome());
	}

	@Test
	@DisplayName("Negativo (−): salvamento com dados incoerentes é recusado (herói sem vida ou inimigo morto em combate)")
	void salvamentoComDadosIncoerentesEhRecusado(@TempDir Path pasta) throws Exception {
		ArquivoPartida arquivo = new ArquivoPartida(pasta.toFile());

		Partida heroiSemVida = partidaEmAndamento();
		heroiSemVida.getPersonagem().receberDano(1000); // vida 0, mas a partida continua "em combate"
		arquivo.salvar(heroiSemVida);
		assertThrows(PersistenciaException.class, () -> arquivo.carregar());

		Partida inimigoSemVida = partidaEmAndamento();
		inimigoSemVida.getInimigo().receberDano(1000); // inimigo com vida 0 "em combate"
		arquivo.salvar(inimigoSemVida);
		assertThrows(PersistenciaException.class, () -> arquivo.carregar());

		arquivo.salvar(partidaEmAndamento()); // um salvamento coerente continua sendo aceito
		assertEquals("Ana Lúcia", arquivo.carregar().getPersonagem().getNome());
	}
}
