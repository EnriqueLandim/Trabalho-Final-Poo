package guardioes.persistencia;

/**
 * Exceção da camada de arquivos. Converte os erros técnicos de entrada e saída
 * (IOException, ClassNotFoundException...) numa mensagem clara para o jogador.
 */
public class PersistenciaException extends Exception {

	private static final long serialVersionUID = 1L;

	/**
	 * Cria a exceção com a explicação do problema.
	 *
	 * @param mensagem texto exibido ao jogador
	 */
	public PersistenciaException(String mensagem) {
		super(mensagem);
	}
}
