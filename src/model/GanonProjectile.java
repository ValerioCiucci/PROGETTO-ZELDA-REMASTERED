package model;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import view.ImageTools;

/**
 * Rappresenta un proiettile speciale (sfera di fuoco) scagliato dal boss Ganon:
 * gestisce il movimento diagonale lungo quattro possibili traiettorie
 *
 * @author Valerio Ciucci
 */
public class GanonProjectile extends Projectile {

	int projectileNum = 0;

	/**
	 * Costruttore del proiettile di Ganon: inizializza la tipologia, le coordinate
	 * iniziali, il modello di gioco, il danno inflitto, l'indice della direzione
	 * diagonale, la velocità e l'area di collisione.
	 *
	 * @param t      tipologia dell'entità ({@link EntityType})
	 * @param x      coordinata orizzontale iniziale nella mappa
	 * @param y      coordinata verticale iniziale nella mappa
	 * @param gm     il modello principale del gioco
	 * @param damage punti danno inflitti dal proiettile all'impatto
	 * @param num    indice numerico (da 0 a 3) che determina la traiettoria diagonale
	 */
	public GanonProjectile(EntityType t, int x, int y, GameModel gm, float damage, int num) {

		super(t, x, y, gm, damage);
		down = true;

		projectileNum = num;
		this.damage = damage;
		speed = 6;

		setSolidArea(new Rectangle(15, -6, 12, 12));

	}

	/**
	 * Imposta il rettangolo che definisce l'area solida di collisione del proiettile.
	 *
	 * @param rectangle il nuovo rettangolo di collisione
	 */
	private void setSolidArea(Rectangle rectangle) {
		solidArea = rectangle;

	}

	/**
	 * Restituisce il rettangolo che definisce l'area solida di collisione del proiettile.
	 *
	 * @param rectangle parametro di riferimento
	 * @return il rettangolo {@code solidArea} dell'entità
	 */
	private Rectangle getSolidArea(Rectangle rectangle) {
		return solidArea;

	}

	/**
	 * Restituisce la coordinata orizzontale corrente del proiettile nella mappa.
	 *
	 * @return la posizione sull'asse X
	 */
	public int getX() {
		return x;
	}

	/**
	 * Imposta la coordinata orizzontale del proiettile nella mappa.
	 *
	 * @param x la nuova posizione sull'asse X
	 */
	public void setX(int x) {
		this.x = x;
	}

	/**
	 * Restituisce la coordinata verticale corrente del proiettile nella mappa.
	 *
	 * @return la posizione sull'asse Y
	 */
	public int getY() {
		return y;
	}

	/**
	 * Imposta la coordinata verticale del proiettile nella mappa.
	 *
	 * @param y la nuova posizione sull'asse Y
	 */
	public void setY(int y) {
		this.y = y;
	}

	/**
	 * Sovrascrive il metodo di ricezione dei danni lasciandolo vuoto, rendendo
	 * il proiettile immune agli attacchi diretti
	 *
	 * @param amount quantità di danno ricevuta 
	 */
	public void takeDamage(float amount) {

	}

	/**
	 * Aggiorna lo stato del proiettile ad ogni ciclo di gioco: lo disattiva se ha
	 * colpito un ostacolo o raggiunto i margini della telecamera, verifica le collisioni
	 * con i tile e con il giocatore e, in assenza di impatti, lo sposta lungo la
	 * traiettoria diagonale associata a {@code projectileNum}.
	 */
	@Override
	public void update() {
		if (isCollisionOn()) {
			alive = false;

		}
		if (gm.getCameraManager().borderChecker(this) >= 1 && gm.getCameraManager().borderChecker(this) <= 4) {
			alive = false;
		}
		if (down) {

			setCollisionOn(false);
			c.checkTile(this);
			c.checkProjectile(this, type, 1);

		}

		if (!isCollisionOn()) {
			// Le quattro traiettorie diagonali differiscono solo per
			// il segno degli spostamenti su x e y.
			switch (projectileNum) {

			case 0:
				y -= speed;
				x -= speed;

				break;
			case 1:
				y += speed;
				x += speed;
				break;
			case 2:
				x -= speed;
				y += speed;
				break;
			case 3:
				x += speed;
				y -= speed;
				break;

			}
		}

	}

}