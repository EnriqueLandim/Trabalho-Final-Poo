package guardioes.dominio;

public class NomeInvalidoException extends Exception {

	private static final long serialVersionUID = 1L;

	/** Cria a exceção com a mensagem fixa que explica a regra do nome. */
	public NomeInvalidoException() {
		super("Nome inválido: informe de 1 a 20 caracteres, sem ponto e vírgula (;).");
	}
}
