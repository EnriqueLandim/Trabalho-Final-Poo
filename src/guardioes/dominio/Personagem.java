package guardioes.dominio;

import java.io.Serializable;

/**
 * Classe abstrata do herói controlado pelo jogador.
 * <p>
 * Guarda o que TODA classe de personagem tem em comum (vida, ataque, defesa, recurso,
 * defesa ativa) e o fluxo comum de ataque, defesa, habilidade e cura.
 * O que muda de uma classe para outra é só o efeito da habilidade especial,
 * por isso {@link #aplicarHabilidade(Inimigo)} é abstrato e cada subclasse o sobrescreve.
 * <p>
 * É {@link Serializable} porque o salvamento grava o objeto inteiro no arquivo.
 */
public abstract class Personagem implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Nome exibido na tela. */
	private String nome;
	/** Vida máxima. */
	private final int vidaMaxima;
	/** Vida atual, sempre entre 0 e a vida máxima. */
	private int vida;
	/** Força de ataque. */
	private final int ataque;
	/** Defesa, descontada do ataque recebido. */
	private final int defesa;
	/** Recurso máximo (vigor, foco ou mana). */
	private final int recursoMaximo;
	/** Recurso atual, gasto pela habilidade. */
	private int recurso;
	/** Quanto de recurso a habilidade gasta. */
	private final int custoHabilidade;
	/** Se a defesa está ativa para o próximo dano. */
	private boolean defendendo;

	/**
	 * Cria um personagem já válido, com vida e recurso cheios.
	 * Só as subclasses chamam este construtor, cada uma com os seus valores fixos.
	 *
	 * @param nome            nome informado pelo jogador
	 * @param vidaMaxima      vida máxima (maior que zero)
	 * @param ataque          força de ataque (maior que zero)
	 * @param defesa          defesa (zero ou mais)
	 * @param recursoMaximo   recurso máximo para a habilidade (maior que zero)
	 * @param custoHabilidade quanto de recurso a habilidade gasta (maior que zero)
	 * @throws NomeInvalidoException se o nome não respeitar as regras
	 */
	protected Personagem(String nome, int vidaMaxima, int ataque, int defesa, int recursoMaximo,
			int custoHabilidade) throws NomeInvalidoException {
		if (vidaMaxima <= 0 || ataque <= 0 || defesa < 0 || recursoMaximo <= 0 || custoHabilidade <= 0) {
			throw new IllegalArgumentException("Atributos do personagem fora do permitido.");
		}
		setNome(nome);
		this.vidaMaxima = vidaMaxima;
		this.vida = vidaMaxima;
		this.ataque = ataque;
		this.defesa = defesa;
		this.recursoMaximo = recursoMaximo;
		this.recurso = recursoMaximo;
		this.custoHabilidade = custoHabilidade;
		this.defendendo = false;
	}

	private void setNome(String nome) throws NomeInvalidoException {
		if (nome == null) {
			throw new NomeInvalidoException();
		}
		String limpo = nome.trim();
		if (limpo.isEmpty() || limpo.length() > 20 || limpo.contains(";")) {
			throw new NomeInvalidoException();
		}
		this.nome = limpo;
	}

	// ----------------------------------------------------------------------------------------
	// Métodos abstratos: cada subclasse é obrigada a implementar
	// ----------------------------------------------------------------------------------------

	/**
	 * Nome da classe do personagem, para exibir na tela e gravar no ranking.
	 *
	 * @return por exemplo "Guerreiro"
	 */
	public abstract String getClasse();

	/**
	 * Nome da habilidade especial desta classe.
	 *
	 * @return por exemplo "Golpe Duplo"
	 */
	public abstract String getNomeHabilidade();

	/**
	 * Efeito da habilidade especial. Só é chamado por {@link #usarHabilidade(Inimigo)}
	 * depois que o recurso já foi conferido e descontado.
	 *
	 * @param alvo inimigo que recebe a habilidade
	 * @return descrição do que aconteceu, para o histórico
	 */
	protected abstract String aplicarHabilidade(Inimigo alvo);

	// ----------------------------------------------------------------------------------------
	// Ações do personagem
	// ----------------------------------------------------------------------------------------

	/**
	 * Ataque básico: causa {@code max(1, ataque - defesa do alvo)} de dano.
	 *
	 * @param alvo inimigo atacado
	 * @return descrição do ataque, para o histórico
	 */
	public String atacar(Inimigo alvo) {
		int dano = alvo.receberDano(Regras.calcularDano(ataque, alvo.getDefesa()));
		return nome + " ataca " + alvo.getNome() + " e causa " + dano + " de dano.";
	}

	/**
	 * Ativa a defesa: o PRÓXIMO dano recebido cai pela metade e a defesa se desfaz.
	 *
	 * @return descrição da ação, para o histórico
	 */
	public String defender() {
		defendendo = true;
		return nome + " se defende: o próximo dano recebido cai pela metade.";
	}

	/**
	 * Usa a habilidade especial. Primeiro confere o recurso (sem mudar nada);
	 * só depois desconta o custo e chama o efeito da subclasse.
	 * <p>
	 * Este é o ponto do polimorfismo: a variável é do tipo {@code Personagem},
	 * mas o Java executa o {@code aplicarHabilidade} do objeto real
	 * (Guerreiro, Arqueiro ou Mago).
	 *
	 * @param alvo inimigo que recebe a habilidade
	 * @return descrição do que aconteceu, para o histórico
	 * @throws AcaoInvalidaException se o recurso for menor que o custo da habilidade
	 */
	public String usarHabilidade(Inimigo alvo) throws AcaoInvalidaException {
		if (recurso < custoHabilidade) {
			throw new AcaoInvalidaException("Recurso insuficiente para " + getNomeHabilidade()
					+ ": precisa de " + custoHabilidade + " e você tem " + recurso + ".");
		}
		recurso -= custoHabilidade;
		return aplicarHabilidade(alvo);
	}

	/**
	 * Recebe um dano. Se a defesa estiver ativa, o dano cai pela metade (mínimo 1)
	 * e a defesa se desfaz. A vida nunca fica abaixo de zero.
	 *
	 * @param dano dano calculado por quem atacou
	 * @return dano realmente aplicado (já considerando a defesa)
	 */
	public int receberDano(int dano) {
		if (defendendo) {
			dano = Math.max(Regras.DANO_MINIMO, dano / 2);
			defendendo = false;
		}
		vida = Math.max(0, vida - dano);
		return dano;
	}

	/**
	 * Recupera vida sem passar do máximo.
	 *
	 * @param quantidade quanto de vida tentar recuperar
	 * @return quanto de vida foi realmente recuperado
	 */
	public int curar(int quantidade) {
		int vidaAntes = vida;
		vida = Math.min(vidaMaxima, vida + quantidade);
		return vida - vidaAntes;
	}

	/**
	 * Recupera recurso sem passar do máximo. A partida chama ao começar um novo encontro.
	 *
	 * @param quantidade quanto de recurso tentar recuperar
	 * @return quanto foi realmente recuperado
	 */
	public int recuperarRecurso(int quantidade) {
		int recursoAntes = recurso;
		recurso = Math.min(recursoMaximo, recurso + quantidade);
		return recurso - recursoAntes;
	}

	/**
	 * Informa se o personagem está fraco: com 1/3 da vida máxima ou menos.
	 * A conta é feita com inteiros ({@code vida * 3 <= vidaMaxima}) para não depender de divisão.
	 * Inimigos como o Urso mudam de comportamento quando o herói está fraco.
	 *
	 * @return {@code true} se a vida for no máximo 1/3 da vida máxima
	 */
	public boolean estaFraco() {
		return vida * 3 <= vidaMaxima;
	}

	/**
	 * Informa se o personagem ainda pode agir.
	 *
	 * @return {@code true} se a vida for maior que zero
	 */
	public boolean estaVivo() {
		return vida > 0;
	}

	/**
	 * Informa se a vida está no máximo (usado para recusar poção inútil).
	 *
	 * @return {@code true} se a vida for igual à vida máxima
	 */
	public boolean estaComVidaCheia() {
		return vida == vidaMaxima;
	}

	// ----------------------------------------------------------------------------------------
	// Getters (não há setters para o estado de combate: ele só muda pelas ações acima)
	// ----------------------------------------------------------------------------------------

	/**
	 * Retorna nome do personagem.
	 *
	 * @return nome do personagem
	 */
	public String getNome() {
		return nome;
	}

	/**
	 * Retorna vida atual.
	 *
	 * @return vida atual
	 */
	public int getVida() {
		return vida;
	}

	/**
	 * Retorna vida máxima.
	 *
	 * @return vida máxima
	 */
	public int getVidaMaxima() {
		return vidaMaxima;
	}

	/**
	 * Retorna força de ataque.
	 *
	 * @return força de ataque
	 */
	public int getAtaque() {
		return ataque;
	}

	/**
	 * Retorna defesa.
	 *
	 * @return defesa
	 */
	public int getDefesa() {
		return defesa;
	}

	/**
	 * Retorna recurso atual.
	 *
	 * @return recurso atual
	 */
	public int getRecurso() {
		return recurso;
	}

	/**
	 * Retorna recurso máximo.
	 *
	 * @return recurso máximo
	 */
	public int getRecursoMaximo() {
		return recursoMaximo;
	}

	/**
	 * Retorna quanto de recurso a habilidade gasta.
	 *
	 * @return quanto de recurso a habilidade gasta
	 */
	public int getCustoHabilidade() {
		return custoHabilidade;
	}

	/**
	 * Retorna true se a defesa estiver ativa para o próximo dano.
	 *
	 * @return {@code true} se a defesa estiver ativa para o próximo dano
	 */
	public boolean isDefendendo() {
		return defendendo;
	}
}
