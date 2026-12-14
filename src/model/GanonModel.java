package model;

import java.awt.Rectangle;
import java.util.Collections;
import java.util.Observable;
import java.util.Observer;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Rappresenta il boss finale del gioco (Ganon): gestisce l'attivazione dello scontro
 * al possesso della Triforza, il movimento diagonale con fasi di invisibilità,
 * gli attacchi multipli con sfere di fuoco, la ricezione dei danni e la sequenza di sconfitta.
 *
 * @author Valerio Ciucci
 */
public class GanonModel extends MobModel {

	int castCoolDown = 0;
	boolean introTriggered = false;
	int GanonCoolDown = 0;
	int GanonCoolDown2 = 0;
	int GanonCoolDown3 = 0;
	boolean[] directions = { true, false, false, false };

	/**
	 * Costruttore del boss Ganon: inizializza i punti vita, i timer di cooldown
	 * per gli attacchi e la visibilità, la velocità di spostamento, l'area solida
	 * di collisione e il danno inflitto.
	 *
	 * @param t    tipologia dell'entità ({@link EntityType})
	 * @param x    coordinata orizzontale iniziale nella mappa
	 * @param y    coordinata verticale iniziale nella mappa
	 * @param gm   il modello principale del gioco
	 * @param sz   etichetta della mappa di appartenenza ({@link MapLabel})
	 * @param type identificativo numerico della variante dell'entità
	 */
	public GanonModel(EntityType t, int x, int y, GameModel gm, MapLabel sz, int type) {
		super(t, x, y, gm, sz);
		currentHealth = 12;
		GanonCoolDown = 50;
		GanonCoolDown2 = 500;

		down = true;

		setCollisionOn(true);

		speed = 3;

			
		solidArea = new Rectangle(14, 16, 60, 62);		damage = (float) 0.5;

	}

	/**
	 * Genera e lancia una sfera di fuoco speciale di Ganon lungo una specifica
	 * traiettoria, aggiungendola alle entità della mappa attiva e notificandola agli observer.
	 *
	 * @param num indice numerico che determina la direzione del proiettile
	 */
	public void throwGanonProjectile(int num) {
		GanonProjectile projectile = new GanonProjectile(EntityType.GANON_FIREBALL, x + 10, y + 10, gm, damage, num);

		gm.getMapModel().addEntity(projectile);

		gm.notifyNewEntity(projectile);
	}

	/**
	 * Gestisce i danni subiti da Ganon: notifica l'evento {@code GANON_DAMAGED}
	 * rispettando il timer di invulnerabilità, sottrae i punti vita e, in caso di
	 * sconfitta, rimuove gli oggetti della mappa, notifica
	 * {@code GANON_KILLED}, assegna 500 punti al giocatore e sostituisce il tile
	 * per sbloccare l'accesso alla sala successiva.
	 *
	 * @param amount quantità di danno inflitta al boss
	 */
	@Override
	public void takeDamage(float amount) {

		if (amount > 0) {

			Random rand = new Random();

			if (GanonCoolDown <= 0) {
				gm.startEvent(GameEvent.GANON_DAMAGED);
				GanonCoolDown = 10;
			}
			super.takeDamage(amount);

			if (!isAlive()) {
				gm.getMapItems().clear();
				gm.startEvent(GameEvent.GANON_KILLED);
				gm.getPlayerM().score += 500;

				gm.getTileManager().replaceTile(11, 125, 7);

			}

		}

	}

	/**
	 * Gestisce il movimento diagonale di Ganon lungo una delle quattro direzioni
	 * possibili: verifica le collisioni con i tile su entrambi gli assi e, in caso
	 * di ostacolo, seleziona casualmente una nuova direzione diagonale.
	 */
	public void move() {
		setCollisionOn(false);

		if (directions[0]) {
			direction = "up";
			c.checkTile(this);
			direction = "left";
			c.checkTile(this);
		} else if (directions[1]) {
			direction = "down";
			c.checkTile(this);
			direction = "right";
			c.checkTile(this);
		} else if (directions[2]) {
			direction = "down";
			c.checkTile(this);
			direction = "left";
			c.checkTile(this);
		} else if (directions[3]) {
			direction = "up";
			c.checkTile(this);
			direction = "right";
			c.checkTile(this);
		}

		if (!isCollisionOn()) {
			if (directions[0]) {
				y -= speed;
				x -= speed;
			}
			if (directions[1]) {
				y += speed;
				x += speed;
			}
			if (directions[2]) {
				y += speed;
				x -= speed;
			}
			if (directions[3]) {
				y -= speed;
				x += speed;
			}
		} else {

			// A ogni urto sceglie a caso una nuova diagonale: è la base
			// dell'IA di movimento di Ganon.
			int num = new Random().nextInt(4);
			for (int i = 0; i < directions.length; i++) {
				if (i == num) {
					directions[i] = true;
				} else {
					directions[i] = false;
				}
			}
			setCollisionOn(false);
		}

		direction = "down";
		down = true;
	}
	
	

	/**
	 * Aggiorna lo stato e il comportamento di Ganon ad ogni frame: avvia lo scontro
	 * quando il giocatore possiede la Triforza, alterna fasi di movimento invisibile
	 * accompagnate dal lancio  di quattro sfere di fuoco e gestisce i rispettivi timer di cooldown,usati per renderlo visibile e invisibile a fasi di gioco.
	 */
	@Override
	public void update() {
		if (gm.getPlayerM().isTriforce()) {
			if (!introTriggered) {
				setVisible(true);
				introTriggered = true;
				gm.startEvent(GameEvent.GANON_SPAWNED);
				setCollisionOn(false);

				GanonCoolDown = 100;

			} else {

				if (GanonCoolDown <= 0) {

					if (castCoolDown <= 0) {
						throwGanonProjectile(0);
						throwGanonProjectile(1);
						throwGanonProjectile(2);
						throwGanonProjectile(3);
						castCoolDown = 30;

					}

					up = false;
					down = false;
					left = false;
					right = false;
					setCollisionOn(false);
					super.update();
					
					// Fasi alternate: invisibile mentre si sposta, poi visibile
					// e fermo nella finestra successiva.
					if (GanonCoolDown2 >= 0) {
						setVisible(false);
						move();
						GanonCoolDown2--;
						GanonCoolDown3 = 100;
					} else if (GanonCoolDown3 >= 0) {

						setVisible(true);
						setCollisionOn(true);

						GanonCoolDown3--;
					} else if (GanonCoolDown3 < 0) {
						GanonCoolDown2 = 500;
					}

					castCoolDown--;

				} else {
					if (damaged)
						setVisible(true);
						
				}
				GanonCoolDown--;
			}
		}

	}
}