package model;

import java.awt.Rectangle;

/**
 * Rappresenta un proiettile generico scagliato nel mondo di gioco (come frecce,
 * boomerang, sfere di fuoco o fendenti energetici della spada): gestisce la
 * traiettoria ortogonale, la velocità di spostamento, il controllo delle
 * collisioni con i tile, le entità e i bordi della schermata, nonché la
 * disattivazione del proiettile in caso di impatto o uscita dall'inquadratura.
 *
 * @author Valerio Ciucci
 */
public class Projectile extends EntityModel {

	/**
	 * Costruttore del proiettile: inizializza la tipologia, le coordinate iniziali,
	 * il riferimento al modello principale del gioco, il danno inflitto all'impatto,
	 * la velocità di movimento e l'area solida di collisione.
	 *
	 * @param t      tipologia dell'entità ({@link EntityType})
	 * @param x      coordinata orizzontale iniziale nella mappa
	 * @param y      coordinata verticale iniziale nella mappa
	 * @param gm     il modello principale del gioco
	 * @param damage punti danno inflitti dal proiettile al bersaglio
	 */
	public Projectile(EntityType t, int x, int y, GameModel gm, float damage) {

		super(t, x, y, gm);

		this.damage = damage;
		speed = 5;

	
		setSolidArea(new Rectangle(15, 14, 12, 12));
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
	 * il proiettile immune agli attacchi diretti.
	 *
	 * @param amount quantità di danno ricevuta (ignorata)
	 */
	public void takeDamage(float amount) {

	}

	/**
	 * Aggiorna lo stato del proiettile ad ogni ciclo di gioco: lo disattiva se ha
	 * colpito un ostacolo o raggiunto i margini dell'inquadratura della telecamera,
	 * determina la direzione attiva, verifica le collisioni con i tile e con le
	 * entità bersaglio e, in assenza di impatti, lo muove.
	 */
	@Override
	public void update() {
		// Con alive a false sarà lo stream in MapModel.checkEntities
		// a rimuovere il proiettile dalla lista delle entità.
		if (isCollisionOn()) {
			alive = false;

		}
		if (gm.getCameraManager().borderChecker(this) >= 1 && gm.getCameraManager().borderChecker(this) <= 4) {
			alive = false;
		}

		if (up || down || left || right) {
			if (up)
				direction = "up";
			else if (down)
				direction = "down";
			else if (left)
				direction = "left";
			else if (right)
				direction = "right";

			setCollisionOn(false);
			c.checkTile(this);
			c.checkProjectile(this, type, damage);

			if (!isCollisionOn()) {
				switch (direction) {
				case "up":
					y -= speed;

					break;
				case "down":
					y += speed;

					break;
				case "left":
					x -= speed;

					break;
				case "right":
					x += speed;

					break;
				}
			}

		}

	}
}