package model;

import java.awt.Rectangle;

/**
 * Rappresenta un personaggio non giocante (NPC) del modello di gioco:
 * gestisce la mappa di appartenenza, la configurazione dell'area di collisione
 * e dei dialoghi in base alla tipologia specifica ({@link EntityType}),
 * l'immunità ai danni e l'aggiornamento del proprio stato ad ogni ciclo.
 *
 * @author Valerio Ciucci
 */
public class NpcModel extends EntityModel {
	private String dialogue;
	MapLabel label;

	/**
	 * Costruttore dell'NPC: inizializza la tipologia, le coordinate nella mappa,
	 * il riferimento al modello principale del gioco, l'etichetta della zona di
	 * appartenenza, l'area solida predefinita e configura i parametri specifici
	 * tramite {@link #checkType()}.
	 *
	 * @param t     tipologia dell'entità ({@link EntityType})
	 * @param x     coordinata orizzontale iniziale nella mappa
	 * @param y     coordinata verticale iniziale nella mappa
	 * @param gm    il modello principale del gioco
	 * @param label etichetta della mappa in cui si trova l'NPC ({@link MapLabel})
	 */
	public NpcModel(EntityType t, int x, int y, GameModel gm, MapLabel label) {

		super(t, x, y, gm);
		this.label = label;
		solidArea = new Rectangle(8, 16, 32, 28);
		checkType();
	}

	/**
	 * Configura la direzione, le proprietà di collisione, l'eventuale area solida
	 * personalizzata e la frase di dialogo in base alla tipologia specifica
	 * dell'NPC ({@link EntityType}).
	 */
	public void checkType() {
		switch (type) {

		case OLD_MAN:

			direction = "down";
			setDialogue("E'PERICOLOSO LI'FUORI,PRENDI QUESTO ");
			break;
		case MERCHANT:

			direction = "down";
			setDialogue("COMPRA QUALCOSA,FORZA");

			break;
		case ASGORE:
			solidArea = new Rectangle(20, 20, 48, 75);
			down = true;
			setCollisionOn(true);
			direction = "down";
			setDialogue("PRENDI QUELLO CHE VUOI");

			break;
		case ZELDA:
			down = true;
			setCollisionOn(true);
			direction = "down";
			setDialogue("GRAZIE LINK,SEI L'EROE DI HYRULE");
			break;

		default:
			dialogue = null;
		}

	}

	/**
	 * Sovrascrive il metodo di ricezione dei danni lasciandolo vuoto, rendendo
	 * i personaggi non giocanti immuni agli attacchi.
	 *
	 * @param amount quantità di danno ricevuta (ignorata)
	 */
	public void takeDamage(float amount) {

	}

	/**
	 * Restituisce la frase di dialogo associata all'NPC.
	 *
	 * @return il testo del dialogo, oppure {@code null} se non impostato
	 */
	public String getDialogue() {
		return dialogue;
	}

	/**
	 * Imposta la frase di dialogo associata all'NPC.
	 *
	 * @param dialogue il nuovo testo di dialogo da assegnare
	 */
	public void setDialogue(String dialogue) {
		this.dialogue = dialogue;
	}

	/**
	 * Aggiorna lo stato del personaggio non giocante ad ogni ciclo di gioco
	 * richiamando {@link EntityModel#update()}
	 */
	@Override
	public void update() {
		super.update();

	}

}