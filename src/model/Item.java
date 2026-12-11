package model;

import java.awt.Rectangle;

/**
 * Rappresenta un oggetto raccoglibile o acquistabile all'interno del gioco:
 * gestisce la tipologia dell'item, le coordinate nella mappa, l'area di
 * collisione e l'eventuale descrizione del prezzo in rupie per gli articoli del negozio
 *
 * @author Valerio Ciucci
 */
public class Item {
	private ItemType type;

	private String description = null;
	private Rectangle solidArea;
	private int x;
	private int y;

	/**
	 * Costruttore dell'oggetto: inizializza la tipologia, le coordinate nella mappa,
	 * l'area predefinita e configura le proprietà specifiche in base al tipo.
	 *
	 * @param it tipologia dell'oggetto ({@link ItemType})
	 * @param x  coordinata orizzontale iniziale nella mappa
	 * @param y  coordinata verticale iniziale nella mappa
	 */
	public Item(ItemType it, int x, int y) {
		this.type = it;
		this.x = x;
		this.y = y;
		setSolidArea(new Rectangle(8, 8, 32, 32));		checkType();

	}

	/**
	 * Configura l'area di collisione personalizzata o la descrizione del costo
	 * in rupie in base alla tipologia specifica dell'oggetto ({@link ItemType}).
	 */
	public void checkType() {

		switch (getType()) {

		case RUPEE:

			setSolidArea(new Rectangle(12, 8, 24, 34));			break;
		case HEART:

			setSolidArea(new Rectangle(9, 10, 30, 32));			break;
		case POTION:

			description = "2 RUPIE";

			break;
		case BOW:

			description = "12 RUPIE";
			break;
		case ARROW:

			description = "1 RUPIA";
			break;
		case BOOMERANG:

			description = "8 RUPIE";
			break;

		case HEART2:
			description = "12 RUPIE";
			break;

		}

	}

	/**
	 * Restituisce la coordinata orizzontale corrente dell'oggetto nella mappa.
	 *
	 * @return la posizione sull'asse X
	 */
	public int getX() {
		return x;

	}

	/**
	 * Restituisce la coordinata verticale corrente dell'oggetto nella mappa.
	 *
	 * @return la posizione sull'asse Y
	 */
	public int getY() {
		return y;

	}

	/**
	 * Imposta la coordinata orizzontale dell'oggetto nella mappa.
	 *
	 * @param x la nuova posizione sull'asse X
	 */
	public void setX(int x) {
		this.x = x;

	}

	/**
	 * Imposta la coordinata verticale dell'oggetto nella mappa.
	 *
	 * @param y la nuova posizione sull'asse Y
	 */
	public void setY(int y) {
		this.y = y;

	}

	/**
	 * Restituisce la tipologia identificativa dell'oggetto.
	 *
	 * @return il tipo {@link ItemType} dell'oggetto
	 */
	public ItemType getType() {
		return type;
	}

	/**
	 * Restituisce la descrizione testuale associata all'oggetto (ad esempio
	 * il prezzo in rupie mostrato nel negozio)
	 *
	 * @return la descrizione dell'oggetto, oppure {@code null} se non prevista
	 */
	public String getDesc() {
		return description;
	}

	/**
	 * Restituisce il rettangolo che definisce l'area di collisione dell'oggetto
	 *
	 * @return il rettangolo {@code solidArea} dell'item
	 */
	public Rectangle getSolidArea() {
		return solidArea;
	}

	/**
	 * Imposta il rettangolo che definisce l'area di collisione dell'oggetto
	 *
	 * @param solidArea il nuovo rettangolo di collisione
	 */
	public void setSolidArea(Rectangle solidArea) {
		this.solidArea = solidArea;
	}

}