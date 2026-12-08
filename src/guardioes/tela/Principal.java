package guardioes.tela;

import javax.swing.SwingUtilities;

public class Principal {

	private Principal() {
		// não tem criação de objeto nessa classe 
	}

	/**
	 * Abre a janela do jogo.
	 * {@code SwingUtilities.invokeLater} não cria thread: só pede que a janela seja montada
	 * pela thread de eventos do próprio Swing, que é a recomendação da documentação do Java.
	 */
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
	}
}
