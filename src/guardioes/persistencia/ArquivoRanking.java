package guardioes.persistencia;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

import guardioes.dominio.EntradaRanking;

// Fluxo: Listar() lê o ranking atual que foi salvo
// ele acrescenta a partida que finalizou
// collection.sort(entradas) vai ordenar as listas. A variável de outra.pontuacao serve pra essa comparação, ele faz a subtração da pontuação atual com a outra pontuação que tem no ranking, e se o resultado for negativo, ele decide quem fica mais para cima na classificação e quem fica mais para baixo. E caso tenha empate nos pontos, quem teve menos turnos fica na frente, e caso tenha empate nos turnos e nos pontos, ele ordena por ordem alfabética 
// é usado um arquivo temporário antes de substituir o atual porque o new printWriter apaga o conteúdo antigo na hora, e caso tenha algum erro na hora dessa gravação, o resultado é gravado primeiro em um arquivo temporário, e depois as suas alterações são gravadas no arquivo original 

/**
 * Guarda o ranking no arquivo texto {@code ranking.txt}, em UTF-8 (aceita acentos).
 * <p>
 * Formato (versão 1): a primeira linha é o cabeçalho {@code RANKING-GUARDIOES;1};
 * cada linha seguinte é {@code nome;classe;pontuacao;turnos;resultado}.
 * O arquivo é sempre regravado inteiro e já ordenado.
 */
public class ArquivoRanking {

	/** Primeira linha do arquivo: identifica o formato e a versão. */
	public static final String CABECALHO = "RANKING-GUARDIOES;1";

	private final File arquivo;

	/**
	 * Prepara o acesso ao ranking dentro da pasta de dados.
	 *
	 * @param pastaDados pasta onde fica {@code ranking.txt}
	 */
	public ArquivoRanking(File pastaDados) {
		this.arquivo = new File(pastaDados, "ranking.txt");
	}

	/**
	 * Lê o ranking ordenado. Se o arquivo ainda não existe, o ranking está vazio.
	 *
	 * @return entradas da melhor para a pior
	 * @throws PersistenciaException se o arquivo não puder ser lido ou estiver fora do formato
	 */
	public List<EntradaRanking> listar() throws PersistenciaException {
		List<EntradaRanking> entradas = new ArrayList<>();
		if (!arquivo.exists()) {
			return entradas;
		}
		try (Scanner leitor = new Scanner(arquivo, "UTF-8")) {
			if (!leitor.hasNextLine() || !leitor.nextLine().equals(CABECALHO)) {
				throw new PersistenciaException("O arquivo ranking.txt não está no formato esperado.");
			}
			int numeroLinha = 1;
			while (leitor.hasNextLine()) {
				numeroLinha++;
				String linha = leitor.nextLine();
				if (linha.isBlank()) {
					continue;
				}
				String[] partes = linha.split(";");
				if (partes.length != 5) {
					throw new PersistenciaException("Linha " + numeroLinha + " do ranking está inválida.");
				}
				try {
					entradas.add(new EntradaRanking(partes[0], partes[1], Integer.parseInt(partes[2]),
							Integer.parseInt(partes[3]), partes[4]));
				} catch (IllegalArgumentException e) {
					// NumberFormatException é filha de IllegalArgumentException: cobre número inválido
					// e também os dados recusados pelo construtor de EntradaRanking
					throw new PersistenciaException("Linha " + numeroLinha + " do ranking está inválida.");
				}
			}
		} catch (FileNotFoundException e) {
			throw new PersistenciaException("Não foi possível abrir o ranking: " + e.getMessage());
		}
		Collections.sort(entradas); // usa o compareTo de EntradaRanking
		return entradas;
	}

	/**
	 * Acrescenta uma entrada: lê o ranking, adiciona, ordena e regrava tudo
	 * (primeiro num temporário, depois substitui o arquivo).
	 *
	 * @param entrada resultado de uma partida encerrada
	 * @throws PersistenciaException se a leitura ou a gravação falhar
	 */
	public void adicionar(EntradaRanking entrada) throws PersistenciaException {
		List<EntradaRanking> entradas = listar();
		entradas.add(entrada);
		Collections.sort(entradas);

		File temporario = new File(arquivo.getParentFile(), arquivo.getName() + ".tmp");
		try (PrintWriter escritor = new PrintWriter(temporario, "UTF-8")) {
			escritor.println(CABECALHO);
			for (EntradaRanking e : entradas) {
				escritor.println(e.paraLinhaDeArquivo());
			}
			// PrintWriter não lança exceção ao falhar: é preciso perguntar com checkError()
			if (escritor.checkError()) {
				throw new PersistenciaException("Falha ao gravar o ranking.");
			}
		} catch (IOException e) {
			throw new PersistenciaException("Não foi possível gravar o ranking: " + e.getMessage());
		}

		try {
			Files.move(temporario.toPath(), arquivo.toPath(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new PersistenciaException("Não foi possível substituir o ranking: " + e.getMessage());
		}
	}

	/**
	 * Retorna arquivo do ranking.
	 *
	 * @return arquivo do ranking
	 */
	public File getArquivo() {
		return arquivo;
	}
}
