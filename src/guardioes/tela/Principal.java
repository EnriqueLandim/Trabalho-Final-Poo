package guardioes.tela;

import javax.swing.SwingUtilities;

/* Criação do .Jar

- Eclipse - 

Selecione o projeto e vá em Project > Generate Javadoc…

Em Javadoc command, aponte para o javadoc.exe do JDK (algo como C:\Program Files\Java\jdk-17\bin\javadoc.exe). Se o campo estiver vazio, é aí que se resolve.

Marque só a pasta src com os 3 pacotes (deixe test desmarcado). Visibilidade: Public. Em Destination, escolha a pasta de teste. Clique em Next.

Em Document title, coloque por exemplo "Guardiões da Relíquia". Clique em Next.

Em Extra Javadoc options, digite: -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 (para os acentos saírem certos). Clique em Finish.

Abra o index.html da pasta gerada no navegador.
*/

public class Principal {

	private Principal() {
		// não tem criação de objeto nessa classe
	}

	/**
	 * Abre a janela do jogo.
	 * {@code SwingUtilities.invokeLater} não cria thread: só pede que a janela seja
	 * montada
	 * pela thread de eventos do próprio Swing, que é a recomendação da documentação
	 * do Java.
	 */
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
	}
}
