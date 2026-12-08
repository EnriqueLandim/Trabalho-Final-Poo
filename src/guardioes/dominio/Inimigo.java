package guardioes.dominio;

import java.io.Serializable;
import java.util.Random;

/**
 * Classe abstrata dos adversários controlados pelo computador.
 * Guarda o que todo inimigo tem (nome, vida, ataque, defesa) e deixa para cada subclasse
 * a DECISÃO do que fazer no turno, pelo método abstrato {@link #agir(Personagem, Random)}.
 */
public abstract class Inimigo implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Nome exibido na tela. */
	private final String nome;
	/** Vida máxima. */
	private final int vidaMaxima;
	/** Vida atual, sempre entre 0 e a vida máxima. */
	private int vida;
	/** Força de ataque. */
	private final int ataque;
	/** Defesa, descontada do ataque recebido. */
	private final int defesa;

	/**
	 * Cria um inimigo com a vida cheia.
	 *
	 * @param nome       nome exibido na tela
	 * @param vidaMaxima vida máxima (maior que zero)
	 * @param ataque     força de ataque (maior que zero)
	 * @param defesa     defesa (zero ou mais)
	 */
	protected Inimigo(String nome, int vidaMaxima, int ataque, int defesa) {
		if (nome == null || nome.isBlank() || vidaMaxima <= 0 || ataque <= 0 || defesa < 0) {
			throw new IllegalArgumentException("Atributos do inimigo fora do permitido.");
		}
		this.nome = nome;
		this.vidaMaxima = vidaMaxima;
		this.vida = vidaMaxima;
		this.ataque = ataque;
		this.defesa = defesa;
	}

	/**
	 * Decide e executa a ação do inimigo no turno. Cada subclasse tem a sua regra de decisão.
	 *
	 * @param alvo    personagem do jogador
	 * @param sorteio fonte de números aleatórios da partida (nos testes, controlada)
	 * @return descrição do que o inimigo fez, para o histórico
	 */
	public abstract String agir(Personagem alvo, Random sorteio);

	/**
	 * Golpe comum a todos os inimigos: aplica {@code max(1, forca - defesa do alvo)} no personagem.
	 * A defesa ativa do personagem (metade do dano) é aplicada dentro de {@link Personagem#receberDano(int)}.
	 *
	 * @param alvo     personagem atingido
	 * @param forca    força deste golpe
	 * @param nomeGolpe nome do golpe para o histórico
	 * @return descrição do golpe
	 */
	protected String golpear(Personagem alvo, int forca, String nomeGolpe) {
		int dano = alvo.receberDano(Regras.calcularDano(forca, alvo.getDefesa()));
		return nome + " usa " + nomeGolpe + " e causa " + dano + " de dano.";
	}

	/**
	 * Dica sobre a próxima ação, exibida no cartão do inimigo na tela. A dica é só calculada a partir
	 * do estado atual (não guarda nenhuma decisão): o inimigo decide de fato dentro de
	 * {@link #agir(Personagem, Random)}, no mesmo turno em que age.
	 * Por padrão não há dica; subclasses podem sobrescrever (o Lagarto avisa a cauda e o Leão, o bote).
	 * Assim a tela chama {@code inimigo.getAviso()} sem precisar saber qual inimigo é.
	 * @return texto do aviso, ou texto vazio
	 */
	public String getAviso() {
		return "";
	}

	/**
	 * Recupera vida sem passar do máximo. Só as subclasses usam (o Lagarto, ao soltar a cauda).
	 * @param quantidade quanto de vida tentar recuperar
	 * @return quanto foi realmente recuperado
	 */
	protected int curar(int quantidade) {
		int vidaAntes = vida;
		// recebe o valor mínimo entre a vida máxima e o cálculo a ser realizado
		// Impede que passe de um limite (que aqui é a vida máxima)
		vida = Math.min(vidaMaxima, vida + quantidade);
		return vida - vidaAntes;
	}

	/**
	 * Recebe um dano. A vida nunca fica abaixo de zero.
	 * @param dano dano calculado por quem atacou
	 * @return o dano aplicado
	 */
	public int receberDano(int dano) {
		// calcula e recebe o maior dos 2 números aqui dentro, se o segundo parâmetro der menor que 0, 0 vai ser o maior número e vai ser retornado ao invés do número negativo
		// impede que fique abaixo do limite (que é 0)
		vida = Math.max(0, vida - dano);
		return dano;
	}

	/**
	 * Retorna true se a vida for maior que zero.
	 * @return {@code true} se a vida for maior que zero
	 */
	public boolean estaVivo() {
		return vida > 0;
	}

	/**
	 * Retorna nome do inimigo.
	 * @return nome do inimigo
	 */
	public String getNome() {
		return nome;
	}

	/**
	 * Retorna vida atual.
	 * @return vida atual
	 */
	public int getVida() {
		return vida;
	}

	/**
	 * Retorna vida máxima.
	 * @return vida máxima
	 */
	public int getVidaMaxima() {
		return vidaMaxima;
	}

	/**
	 * Retorna força de ataque.
	 * @return força de ataque
	 */
	public int getAtaque() {
		return ataque;
	}

	/**
	 * Retorna defesa.
	 * @return defesa
	 */
	public int getDefesa() {
		return defesa;
	}
}
