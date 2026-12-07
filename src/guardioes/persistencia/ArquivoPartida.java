package guardioes.persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import guardioes.dominio.Partida;

/**
 * Salva e carrega a partida no arquivo {@code partida.sav}, por serialização.
 * <p>
 * Formato (versão 1), gravado nesta ordem com {@link ObjectOutputStream}:
 * <ol>
 * <li>{@code writeUTF(IDENTIFICADOR)}: prova de que o arquivo é deste jogo;</li>
 * <li>{@code writeInt(VERSAO)}: versão do formato;</li>
 * <li>{@code writeObject(partida)}: o objeto Partida inteiro, com personagem, inimigo,
 * inventário e o sorteio (por isso recarregar não muda os próximos sorteios).</li>
 * </ol>
 * A leitura é feita na MESMA ordem da gravação.
 */
public class ArquivoPartida {

	/** Texto gravado no início do arquivo para identificar o salvamento. */
	public static final String IDENTIFICADOR = "GUARDIOES-DA-RELIQUIA";

	/** Versão do formato do arquivo. */
	public static final int VERSAO = 1;

	private final File arquivo;

	/**
	 * Prepara o acesso ao salvamento dentro da pasta de dados.
	 * Como em qualquer {@code new File}, nada é criado no disco aqui.
	 *
	 * @param pastaDados pasta onde fica {@code partida.sav}
	 */
	public ArquivoPartida(File pastaDados) {
		this.arquivo = new File(pastaDados, "partida.sav");
	}

	/**
	 * Grava a partida com segurança: primeiro num arquivo temporário; só se tudo der certo
	 * o temporário substitui o salvamento antigo. Se a gravação falhar no meio,
	 * o salvamento antigo continua intacto.
	 *
	 * @param partida partida em andamento
	 * @throws PersistenciaException se a partida já terminou ou se a gravação falhar
	 */
	public void salvar(Partida partida) throws PersistenciaException {
		if (partida.isEncerrada()) {
			throw new PersistenciaException("Partidas encerradas não são salvas.");
		}
		File temporario = new File(arquivo.getParentFile(), arquivo.getName() + ".tmp");

		try (FileOutputStream fos = new FileOutputStream(temporario);
				ObjectOutputStream oos = new ObjectOutputStream(fos)) {
			oos.writeUTF(IDENTIFICADOR);
			oos.writeInt(VERSAO);
			oos.writeObject(partida);
		} catch (IOException e) {
			temporario.delete();
			throw new PersistenciaException("Não foi possível gravar o salvamento ("
					+ e.getMessage() + "). O salvamento anterior foi preservado.");
		}

		try {
			// troca o arquivo antigo pelo novo numa única operação
			Files.move(temporario.toPath(), arquivo.toPath(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new PersistenciaException("Não foi possível substituir o salvamento ("
					+ e.getMessage() + "). O salvamento anterior foi preservado.");
		}
	}

	/**
	 * Lê o salvamento e devolve uma partida NOVA. Quem chama só troca a partida atual
	 * se este método terminar sem exceção, então um arquivo inválido nunca estraga
	 * a partida que está na tela.
	 *
	 * @return partida lida do arquivo
	 * @throws PersistenciaException se o arquivo não existir, for de outro programa,
	 *                               de outra versão, estiver corrompido ou inconsistente
	 */
	public Partida carregar() throws PersistenciaException {
		if (!arquivo.exists()) {
			throw new PersistenciaException("Não há salvamento em: " + arquivo.getAbsolutePath());
		}
		try (FileInputStream fis = new FileInputStream(arquivo);
				ObjectInputStream ois = new ObjectInputStream(fis)) {
			String identificador = ois.readUTF();
			if (!IDENTIFICADOR.equals(identificador)) {
				throw new PersistenciaException("O arquivo não é um salvamento deste jogo.");
			}
			int versao = ois.readInt();
			if (versao != VERSAO) {
				throw new PersistenciaException("Salvamento de versão incompatível (" + versao + ").");
			}
			Object lido = ois.readObject();
			if (!(lido instanceof Partida)) {
				throw new PersistenciaException("O arquivo não contém uma partida.");
			}
			Partida partida = (Partida) lido;
			if (!partida.estaConsistente()) {
				throw new PersistenciaException("O salvamento tem dados inconsistentes.");
			}
			return partida;
		} catch (IOException | ClassNotFoundException e) {
			// arquivo cortado (EOFException), lixo (StreamCorruptedException),
			// classe de outra versão (InvalidClassException), falha de leitura...
			throw new PersistenciaException("Salvamento inválido ou corrompido (" + e.getClass().getSimpleName() + ").");
		}
	}

	/**
	 * Retorna true se já existe um salvamento.
	 *
	 * @return {@code true} se já existe um salvamento
	 */
	public boolean existe() {
		return arquivo.exists();
	}

	/**
	 * Retorna arquivo do salvamento.
	 *
	 * @return arquivo do salvamento
	 */
	public File getArquivo() {
		return arquivo;
	}
}
