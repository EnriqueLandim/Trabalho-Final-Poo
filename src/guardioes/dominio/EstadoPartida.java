package guardioes.dominio;

/**
 * Situações possíveis de uma partida. Os botões da tela são habilitados conforme o estado.
 */
public enum EstadoPartida {
	/** Há um inimigo vivo: valem atacar, defender, habilidade e poção. */
	EM_COMBATE,
	/** O inimigo do encontro foi derrotado: vale poção e avançar para o próximo encontro. */
	ENTRE_ENCONTROS,
	/** O inimigo do 3º encontro foi derrotado. Nenhuma ação é mais aceita. */
	VITORIA,
	/** A vida do jogador chegou a zero. Nenhuma ação é mais aceita. */
	DERROTA
}
