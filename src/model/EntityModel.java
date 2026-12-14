package model;

import java.awt.Rectangle;

/**
 * Rappresenta un'entità generica del modello di gioco (giocatore, nemico, NPC o proiettile):
 * gestisce posizione, direzione, velocità, punti vita, area di collisione, ricezione dei danni,
 * contraccolpo, lancio di proiettili e aggiornamento dello stato ad ogni frame.
 *
 * @author Valerio Ciucci
 */
public class EntityModel {

	protected EntityType type;
	protected int x, y;
	protected int speed;
	protected String direction = "down";
	protected boolean visible = false;
	protected boolean up, down, right, left, attack;

	public Rectangle solidArea;
	private boolean collisionOn = false;
	protected CollisionChecker c;
	GameModel gm;
	boolean alive = true;
	protected int fullHealth = 6;
	protected boolean damaged;
	protected float currentHealth = 2323232;
	protected int coolDown = 0;
	protected float damage = 0;
	protected String knockbackDir = null;

	/**
	 * Costruttore dell'entità: imposta il tipo, le coordinate iniziali, il riferimento
	 * al modello  del gioco, il gestore delle collisioni e l'area.
	 *
	 * @param t  tipologia dell'entità ({@link EntityType})
	 * @param x  coordinata orizzontale iniziale nella mappa
	 * @param y  coordinata verticale iniziale nella mappa
	 * @param gm il modello principale del gioco
	 */
	public EntityModel(EntityType t, int x, int y, GameModel gm) {
		c = new CollisionChecker(gm);
		this.gm = gm;
		solidArea = new Rectangle(0, 0, 32, 32);
		this.type = t;
		this.x = x;
		this.y = y;
	}

	/**
	 * Azzera il timer di invulnerabilità, lo stato di danneggiamento
	 * e la direzione del contraccolpo.
	 */
	public void resetCoolDown() {
		coolDown = 0;
		damaged = false;
		knockbackDir = null;
	}

	/**
	 * Restituisce lo stato di visibilità dell'entità rispetto all'inquadratura della telecamera.
	 *
	 * @return {@code true} se l'entità è visibile, {@code false} altrimenti
	 */
	public boolean isVisible() {
		return visible;
	}

	/**
	 * Imposta lo stato di visibilità dell'entità nella schermata corrente.
	 *
	 * @param v {@code true} per rendere visibile l'entità, {@code false} per nasconderla
	 */
	public void setVisible(boolean v) {
		visible = v;
	}

	/**
	 * Imposta la coordinata x dell'entità
	 *
	 * @param x coordinata x da impostare
	 */
	public void setX(int x) {
		this.x = x;
	}

	/**
	 * Imposta la coordinata y dell'entità
	 *
	 * @param y coordinata y da impostare
	 */
	public void setY(int y) {
		this.y = y;
	}

	/**
	 * Imposta lo stato di vita dell'entità
	 *
	 * @param a true se l'entità è in vita, false altrimenti
	 */
	public void setAlive(boolean a) {
		alive = a;
	}

	/**
	 * Imposta la vita corrente dell'entità
	 *
	 * @param f vita da inserire
	 */
	public void setCurrentHealth(float f) {
		currentHealth = f;
	}

	/**
	 * Imposta lo stato di danneggiamento dell'entità
	 *
	 * @param d stato da inserire
	 */
	public void setDamaged(boolean d) {
		damaged = d;
		if (!d) {
			knockbackDir = null;
		}
	}

	/**
	 * Restituisce il valore del danno inflitto dall'entità
	 *
	 * @return i punti danno dell'entità
	 */
	public float getDamage() {
		return damage;
	}

	/**
	 * Indica se l'entità si trova attualmente nello stato di danneggiamento
	 *
	 * @return {@code true} se l'entità è stata appena colpita, {@code false} altrimenti
	 */
	public boolean gotDamaged() {
		return damaged;
	}

	/**
	 * Restituisce la tipologia identificativa dell'entità.
	 *
	 * @return il tipo {@link EntityType} dell'entità
	 */
	public EntityType getType() {
		return type;
	}

	/**
	 * Restituisce la coordinata orizzontale corrente dell'entità nella mappa.
	 *
	 * @return la posizione sull'asse X
	 */
	public int getX() {
		return x;
	}

	/**
	 * Restituisce la coordinata verticale corrente dell'entità nella mappa.
	 *
	 * @return la posizione sull'asse Y
	 */
	public int getY() {
		return y;
	}

	/**
	 * Restituisce la velocità di movimento dell'entità.
	 *
	 * @return il valore della velocità in pixel per aggiornamento
	 */
	public int getSpeed() {
		return speed;
	}

	/**
	 * Restituisce la direzione corrente verso cui è rivolta l'entità.
	 *
	 * @return una stringa tra {@code "up"}, {@code "down"}, {@code "left"} e {@code "right"}
	 */
	public String getDirection() {
		return direction;
	}

	/**
	 * Restituisce i punti vita attuali dell'entità.
	 *
	 * @return la salute corrente
	 */
	public float getCurrentHealth() {
		return currentHealth;
	}

	/**
	 * Restituisce il valore massimo dei punti vita dell'entità.
	 *
	 * @return la salute massima
	 */
	public int getFullHealth() {
		return fullHealth;
	}

	/**
	 * Imposta il flag di movimento verso l'alto.
	 *
	 * @param up {@code true} per attivare lo spostamento verso l'alto
	 */
	public void setUp(boolean up) {
		this.up = up;
	}

	/**
	 * Imposta il flag di movimento verso destra.
	 *
	 * @param right {@code true} per attivare lo spostamento verso destra
	 */
	public void setRight(boolean right) {
		this.right = right;
	}

	/**
	 * Imposta il flag di movimento verso sinistra.
	 *
	 * @param left {@code true} per attivare lo spostamento verso sinistra
	 */
	public void setLeft(boolean left) {
		this.left = left;
	}

	/**
	 * Imposta il flag di movimento verso il basso.
	 *
	 * @param down {@code true} per attivare lo spostamento verso il basso
	 */
	public void setDown(boolean down) {
		this.down = down;
	}

	/**
	 * Imposta il flag di azione d'attacco dell'entità.
	 *
	 * @param attack {@code true} se l'entità sta attaccando
	 */
	public void setAttack(boolean attack) {
		this.attack = attack;
	}

	/**
	 * Restituisce lo stato del flag di movimento verso l'alto.
	 *
	 * @return {@code true} se il movimento verso l'alto è attivo
	 */
	public boolean getUp() {
		return up;
	}

	/**
	 * Restituisce lo stato del flag di movimento verso destra.
	 *
	 * @return {@code true} se il movimento verso destra è attivo
	 */
	public boolean getRight() {
		return right;
	}

	/**
	 * Restituisce lo stato del flag di movimento verso sinistra.
	 *
	 * @return {@code true} se il movimento verso sinistra è attivo
	 */
	public boolean getLeft() {
		return left;
	}

	/**
	 * Restituisce lo stato del flag di movimento verso il basso.
	 *
	 * @return {@code true} se il movimento verso il basso è attivo
	 */
	public boolean getDown() {
		return down;
	}

	/**
	 * Restituisce lo stato del flag d'attacco dell'entità.
	 *
	 * @return {@code true} se l'attacco è attivo
	 */
	public boolean getAttack() {
		return attack;
	}

	/**
	 * Imposta la direzione del contraccolpo dell'entità se il timer
	 * di invulnerabilità è scaduto.
	 *
	 * @param knockDir la direzione in cui l'entità viene spinta
	 */
	public void startKnockback(String knockDir) {
		if (coolDown <= 0) {
			this.knockbackDir = knockDir;
		}
	}

	/**
	 * Applica una quantità di danno all'entità se il tempo di invulnerabilità è scaduto:
	 * decrementa i punti vita, imposta lo stato di morte se la salute scende
	 * a zero o meno, e attiva il cooldown di danneggiamento.
	 *
	 * @param amount quantità di danno da sottrarre ai punti vita
	 */
	public void takeDamage(float amount) {
		if (amount > 0 && coolDown <= 0) {
			this.currentHealth -= amount;
			if (this.currentHealth <= 0) {
				alive = false;
			}
			damaged = true;
			coolDown = 6;
		}
	}

	/**
	 * Imposta la direzione corrente verso cui è rivolta l'entità.
	 *
	 * @param direction una stringa tra {@code "up"}, {@code "down"}, {@code "left"} e {@code "right"}
	 */
	public void setDirection(String direction) {
		this.direction = direction;
	}

	/**
	 * Genera e lancia un proiettile nella direzione corrente dell'entità,
	 * aggiungendolo alla mappa attiva e notificandone la creazione agli observer.
	 *
	 * @param entitytype tipologia del proiettile da creare ({@link EntityType})
	 * @param damage     danno inflitto dal proiettile all'impatto
	 */
	public void throwProjectile(EntityType entitytype, int damage) {
		int x = this.x;

		if (direction.equals("up")) {
			x -= 15;
		}
		if (direction.equals("down")) {
			x -= 5;
		}

		Projectile projectile = new Projectile(entitytype,
				(entitytype == EntityType.FIREBALL) ? this.x - 10 : x + TileManagerModel.tileSize / 4,
				(entitytype == EntityType.FIREBALL) ? this.y : y + TileManagerModel.tileSize / 4, gm, damage);

		if (direction.equals("left")) {
			projectile.left = true;
			projectile.right = false;
			projectile.up = false;
			projectile.down = false;
		} else if (direction.equals("right")) {
			projectile.left = false;
			projectile.right = true;
			projectile.up = false;
			projectile.down = false;
		} else if (direction.equals("up")) {
			projectile.left = false;
			projectile.right = false;
			projectile.up = true;
			projectile.down = false;
		} else if (direction.equals("down")) {
			projectile.left = false;
			projectile.right = false;
			projectile.up = false;
			projectile.down = true;
		}
		gm.getMapModel().addEntity(projectile);
		// Notifica agli Observer: la view può così rappresentare il nuovo proiettile.
		gm.notifyNewEntity(projectile);
	}

	/**
	 * Verifica se l'entità è ancora in vita.
	 *
	 * @return {@code true} se l'entità è viva, {@code false} se è stata sconfitta
	 */
	public boolean isAlive() {
		return alive;
	}

	/**
	 * Aggiorna lo stato dell'entità ad ogni ciclo di gioco: gestisce il rinculo
	 * e il timer di invulnerabilità in caso di danno subito, aggiorna la direzione,
	 * verifica le collisioni con i tile e con le altre entità e applica lo spostamento.
	 */
	public void update() {
		if (coolDown > 0) {
			coolDown--;
			if (coolDown <= 0) {
				
				if(knockbackDir!=null) {
					left=false;
					right=false;
					down=false;
					up=false;
				direction=switch(knockbackDir) {
				case"right"->"left";
				case"left"->"right";
				case"up"->"down";
				case"down"->"up";
				default -> knockbackDir;
				
				};
				
				}
			
						
				damaged = false;
				knockbackDir = null;
				
			}
		}

	
		if (damaged && knockbackDir != null) {
			
			
			setCollisionOn(false);
			c.checkTile(this);
			

			if (!isCollisionOn()) {
				
				switch (knockbackDir) {
				case "up" -> y -= 4;
				case "down" -> y += 4;
				case "left" -> x -= 4;
				case "right" -> x += 4;
				}
			}
			return;
		}

		// Lo spostamento avviene solo dopo i controlli di collisione:
		// se un tile o un'entità blocca, la posizione resta invariata.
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
			c.checkPlayerWithEnemies(this);

			if (!isCollisionOn()) {
				switch (direction) {
				case "up" -> y -= speed;
				case "down" -> y += speed;
				case "left" -> x -= speed;
				case "right" -> x += speed;
				}
			}
		}
	}

	/**
	 * Imposta il valore massimo dei punti vita dell'entità.
	 *
	 * @param h la salute massima
	 */
	public void setFullHealth(int h) {
		fullHealth = h;
	}

	/**
	 * Restituisce lo stato del flag di collisione dell'entità.
	 *
	 * @return {@code true} se è stata rilevata una collisione, {@code false} altrimenti
	 */
	public boolean isCollisionOn() {
		return collisionOn;
	}

	/**
	 * Imposta il flag che indica se l'entità ha incontrato un ostacolo durante il movimento.
	 *
	 * @param collisionOn {@code true} in caso di collisione rilevata, {@code false} altrimenti
	 */
	public void setCollisionOn(boolean collisionOn) {
		this.collisionOn = collisionOn;
	}
}