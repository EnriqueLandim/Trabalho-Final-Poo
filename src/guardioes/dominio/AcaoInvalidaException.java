package guardioes.dominio;

/**
 * Exceção de domínio lançada quando o jogador tenta uma ação que as regras não permitem,
 * como usar poção sem estoque, usar a habilidade sem recurso ou agir depois do fim da partida.
 * <p>
 * Regra de projeto: quem lança esta exceção faz a verificação ANTES de alterar qualquer dado.
 * Por isso, quando ela acontece, o estado da partida continua igual e o turno não é consumido.
 */
public class AcaoInvalidaException extends Exception {

	private static final long serialVersionUID = 1L;

	/**
	 * Cria a exceção com a explicação que será mostrada ao jogador.
	 *
	 * @param mensagem motivo pelo qual a ação foi recusada
	 */
	public AcaoInvalidaException(String mensagem) {
		super(mensagem);
	}
}
