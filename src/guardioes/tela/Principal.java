package guardioes.tela;

import javax.swing.SwingUtilities;

/**
 * Ponto de entrada do jogo (classe principal do .jar).
 */
public class Principal {

	private Principal() {
		// só tem o main: não se cria objeto desta classe
	}

	/**
	 * Abre a janela do jogo.
	 * <p>
	 * {@code SwingUtilities.invokeLater} não cria thread: só pede que a janela seja montada
	 * pela thread de eventos do próprio Swing, que é a recomendação da documentação do Java.
	 *
	 * @param args não usado
	 */
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
	}
}
