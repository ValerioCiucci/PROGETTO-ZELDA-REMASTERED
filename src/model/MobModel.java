package model;

import java.awt.Rectangle;
import java.util.Random;

/**
 * Rappresenta un nemico generico (mob) del modello di gioco: gestisce le coordinate
 * e la zona di spawn, la configurazione dei parametri in base alla tipologia,
 * la ricezione dei danni con il rilascio casuale di oggetti e il movimento
 *  all'interno dell'inquadratura della telecamera.
 *
 * @author Valerio Ciucci
 */
public class MobModel extends EntityModel {
	MapLabel spawnZone;
	int spawnX;
	int spawnY;
	

	/**
	 * Costruttore del nemico: inizializza la tipologia, le coordinate iniziali,
	 * il modello principale del gioco, la zona di spawn e imposta le statistiche
	 * specifiche tramite {@link #checkType()}
	 *
	 * @param t  tipologia dell'entità ({@link EntityType})
	 * @param x  coordinata orizzontale iniziale nella mappa
	 * @param y  coordinata verticale iniziale nella mappa
	 * @param gm il modello principale del gioco
	 * @param sz etichetta della mappa di spawn ({@link MapLabel})
	 */
	public MobModel(EntityType t, int x, int y, GameModel gm, MapLabel sz) {

		super(t, x, y, gm);
		spawnX = x;
		spawnY = y;
		spawnZone = sz;
		checkType();

	}

	/**
	 * Configura i parametri specifici del nemico (punti vita, direzione iniziale,
	 * velocità, area solida di collisione e danno inflitto) in base alla sua
	 * tipologia ({@link EntityType})(lo fa solamente per il MOB2, perché essendo un mob semplice,non ha bisogno di comportamenti aggiuntivi)
	 */
	public void checkType() {

		switch (type) {

		case MOB2:
			currentHealth = 3;

			left = true;
			direction = "left";
			speed = 3;
			
			solidArea = new Rectangle(6, 12, 36, 32);
			damage = (float) 1;

		}
	}

	/**
	 * Restituisce l'etichetta della mappa in cui il nemico è stato generato
	 *
	 * @return la zona di spawn {@link MapLabel}
	 */
	public MapLabel getSpawnZone() {
		return spawnZone;
	}

	/**
	 * Rilascia una rupia nella posizione corrente del nemico
	 * qualora il nemico sia stato sconfitto.
	 */
	public void dropRupee() {
		if (!isAlive()) {

			gm.getMapModel().addItem(new Item(ItemType.RUPEE, x, y));
			

		}

	}

	/**
	 * Gestisce i danni subiti dal nemico: notifica l'evento {@code HIT_ENEMY}
	 * rispettando il timer di cooldown, sottrae i punti vita e, in caso di
	 * sconfitta, registra l'uccisione nel modello di gioco e genera casualmente
	 * una rupia o un cuore nella posizione corrente.
	 *
	 * @param amount quantità di danno inflitta al nemico
	 */
	@Override
	public void takeDamage(float amount) {
		if (amount > 0) {
			
			Random rand = new Random();
			int num = rand.nextInt(100);
			
				gm.startEvent(GameEvent.HIT_ENEMY);
				
				
			
			super.takeDamage(amount);
		
			if (!isAlive()) {
				// Identificativo tipo+spawn: impedisce che lo stesso mob
				// ricompaia al ricaricamento della mappa.
				gm.addJustKilled(String.valueOf(getType()) + String.valueOf(spawnX) + String.valueOf(spawnY));
				gm.startEvent(GameEvent.KILL_ENEMY);

				gm.getPlayerM().score += 20;
			}
			if (!isAlive() && num <= 50) {

				gm.getMapModel().addItem(new Item(ItemType.RUPEE, x, y));

			} else if (!isAlive() && num <= 100 && num >= 70) {

				gm.getMapModel().addItem(new Item(ItemType.HEART, x+20, y+20));

			}

		}
	}

	/**
	 * Aggiorna lo stato e il movimento del nemico ad ogni ciclo di gioco:
	 * decrementa il cooldown, inverte la direzione se raggiunge i margini della
	 * telecamera, sceglie una direzione casuale in caso di collisione con un
	 * ostacolo e applica lo spostamento tramite {@link EntityModel#update()}.
	 */
	@Override
	public void update() {
		// IA semplice: ai bordi della camera inverte direzione;
		// dopo un urto ne sceglie una casuale.
		
		if (gm.getCameraManager().borderChecker(this) == 1) {

			right = false;
			down = false;
			up = false;
			left = true;

		} else if (gm.getCameraManager().borderChecker(this) == 2) {
			right = true;
			down = false;
			up = false;
			left = false;
		} else if (gm.getCameraManager().borderChecker(this) == 4) {
			right = false;
			down = true;
			up = false;
			left = false;
		} else if (gm.getCameraManager().borderChecker(this) == 3) {
			right = false;
			down = false;
			up = true;
			left = false;
		} else

		if (isCollisionOn()) {
			Random rand = new Random();
			if(!damaged) {
			int num = rand.nextInt(4);

			if (num == 0) {
				left = false;
				down = false;
				up = false;
				right = true;
			} else if (num == 1) {
				right = false;
				down = false;
				up = false;
				left = true;
			} else if (num == 2) {

				right = false;
				down = true;
				up = false;
				left = false;
			} else {

				right = false;
				down = false;
				up = true;
				left = false;
			}

		}
		}


		super.update();
	}

}