package guardioes.persistencia;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Scanner;

/**
 * Guarda qual é a pasta de dados escolhida pelo jogador (onde ficam o salvamento e o ranking).
 * <p>
 * A escolha fica num arquivo texto de uma linha, {@code guardioes-config.txt}, na pasta do
 * usuário do Windows ({@code C:\Users\<usuário>}). Se o arquivo não existir ou estiver vazio,
 * vale a pasta padrão {@code C:\Users\<usuário>\GuardioesDaReliquia}.
 */
public class Configuracao {

	private final File arquivoConfiguracao;
	private final File pastaPadrao;

	/** Usa os locais padrão dentro da pasta do usuário ({@code user.home}). */
	public Configuracao() {
		this(new File(System.getProperty("user.home"), "guardioes-config.txt"),
				new File(System.getProperty("user.home"), "GuardioesDaReliquia"));
	}

	/**
	 * Permite escolher os locais (usado nos testes, com pastas temporárias).
	 *
	 * @param arquivoConfiguracao arquivo que guarda o caminho escolhido
	 * @param pastaPadrao         pasta usada quando não há escolha gravada
	 */
	public Configuracao(File arquivoConfiguracao, File pastaPadrao) {
		this.arquivoConfiguracao = arquivoConfiguracao;
		this.pastaPadrao = pastaPadrao;
	}

	/**
	 * Lê a pasta de dados escolhida. Nunca falha: em qualquer problema, devolve a pasta padrão.
	 *
	 * @return pasta de dados
	 */
	public File lerPastaDados() {
		if (!arquivoConfiguracao.exists()) {
			return pastaPadrao;
		}
		try (Scanner leitor = new Scanner(arquivoConfiguracao, "UTF-8")) {
			if (leitor.hasNextLine()) {
				String caminho = leitor.nextLine().trim();
				if (!caminho.isEmpty()) {
					return new File(caminho);
				}
			}
		} catch (FileNotFoundException e) {
			return pastaPadrao; // arquivo sumiu ou sem permissão: usa a padrão
		}
		return pastaPadrao;
	}

	/**
	 * Grava a pasta escolhida (em UTF-8, para aceitar acentos no caminho), com gravação segura:
	 * primeiro num arquivo temporário; só se tudo der certo o temporário substitui a configuração
	 * antiga. Se a gravação falhar, a configuração anterior continua intacta.
	 *
	 * @param pasta pasta de dados escolhida
	 * @throws PersistenciaException se não for possível gravar
	 */
	public void gravarPastaDados(File pasta) throws PersistenciaException {
		File temporario = new File(arquivoConfiguracao.getAbsoluteFile().getParentFile(),
				arquivoConfiguracao.getName() + ".tmp");
		String erro = null;
		try (PrintWriter escritor = new PrintWriter(temporario, "UTF-8")) {
			escritor.println(pasta.getAbsolutePath());
			// PrintWriter não lança exceção ao falhar: é preciso perguntar com checkError()
			if (escritor.checkError()) {
				erro = "falha ao gravar";
			}
		} catch (IOException e) {
			erro = e.getMessage();
		}
		if (erro != null) {
			temporario.delete();
			throw new PersistenciaException("Não foi possível gravar a configuração (" + erro
					+ "). A configuração anterior foi preservada.");
		}
		try {
			// troca o arquivo antigo pelo novo numa única operação
			Files.move(temporario.toPath(), arquivoConfiguracao.toPath(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			temporario.delete();
			throw new PersistenciaException("Não foi possível substituir a configuração (" + e.getMessage()
					+ "). A configuração anterior foi preservada.");
		}
	}

	/**
	 * Garante que a pasta de dados existe, criando-a (e as pastas acima dela) se preciso.
	 *
	 * @param pasta pasta de dados
	 * @throws PersistenciaException se o caminho for um arquivo ou se a pasta não puder ser criada
	 */
	public static void prepararPasta(File pasta) throws PersistenciaException {
		if (pasta.exists() && !pasta.isDirectory()) {
			throw new PersistenciaException("O caminho é um arquivo, não uma pasta: " + pasta.getAbsolutePath());
		}
		if (!pasta.exists() && !pasta.mkdirs()) {
			throw new PersistenciaException("Não foi possível criar a pasta: " + pasta.getAbsolutePath());
		}
	}

	/**
	 * Retorna pasta usada quando não há escolha gravada.
	 *
	 * @return pasta usada quando não há escolha gravada
	 */
	public File getPastaPadrao() {
		return pastaPadrao;
	}
}
