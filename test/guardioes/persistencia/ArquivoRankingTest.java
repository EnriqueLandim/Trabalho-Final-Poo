package guardioes.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import guardioes.dominio.EntradaRanking;

/** Testes do ranking em arquivo texto e da configuração da pasta de dados. */
class ArquivoRankingTest {

	@Test
	@DisplayName("Ranking (+): grava e relê em ordem, com acentos e espaços no caminho")
	void gravaERelEmOrdem(@TempDir Path pasta) throws Exception {
		File pastaDados = new File(pasta.toFile(), "Área de Dados");
		Configuracao.prepararPasta(pastaDados);
		ArquivoRanking ranking = new ArquivoRanking(pastaDados);

		ranking.adicionar(new EntradaRanking("João", "Mago", 300, 20, "Derrota"));
		ranking.adicionar(new EntradaRanking("Lúcia", "Arqueiro", 900, 14, "Vitória"));
		List<EntradaRanking> lidas = new ArquivoRanking(pastaDados).listar(); // objeto novo: veio do disco

		assertEquals(2, lidas.size());
		assertEquals("Lúcia", lidas.get(0).getNome());
		assertEquals("João", lidas.get(1).getNome());
		assertEquals("Vitória", lidas.get(0).getResultado());
	}

	@Test
	@DisplayName("Ranking (−): arquivo sem cabeçalho ou com linha inválida é recusado")
	void rankingInvalidoEhRecusado(@TempDir Path pasta) throws Exception {
		ArquivoRanking ranking = new ArquivoRanking(pasta.toFile());
		try (PrintWriter escritor = new PrintWriter(ranking.getArquivo(), "UTF-8")) {
			escritor.println(ArquivoRanking.CABECALHO);
			escritor.println("Ana;Mago;muitos;10;Vitória");
		}

		PersistenciaException erro = assertThrows(PersistenciaException.class, () -> ranking.listar());
		assertTrue(erro.getMessage().contains("Linha 2"));
	}

	@Test
	@DisplayName("Configuração (+): a pasta escolhida é gravada e lida de volta; sem arquivo vale a padrão")
	void configuracaoGuardaPastaEscolhida(@TempDir Path pasta) throws Exception {
		File arquivoConfig = new File(pasta.toFile(), "config.txt");
		File padrao = new File(pasta.toFile(), "padrão");
		File escolhida = new File(pasta.toFile(), "Minha Pasta Ção");
		Configuracao configuracao = new Configuracao(arquivoConfig, padrao);

		assertEquals(padrao, configuracao.lerPastaDados());
		configuracao.gravarPastaDados(escolhida);

		assertEquals(escolhida.getAbsoluteFile(), new Configuracao(arquivoConfig, padrao).lerPastaDados());
	}
}
