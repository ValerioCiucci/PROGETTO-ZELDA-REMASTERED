package model;

import java.awt.Rectangle;
import java.util.Observable;
import java.util.Observer;

/**
 * Rappresenta il nemico Octorok del modello di gioco: gestisce due varianti
 * comportamentali (mobile con tiro su allineamento oppure stazionario con tiro
 * continuo), i parametri di salute, velocità, area di collisione e danno,
 * nonché il cooldown per il lancio di sfere di fuoco.
 *
 * @author Valerio Ciucci
 */
public class OctorokModel extends MobModel {

	int castCoolDown = 0;
	int octoType = 1;

	/**
	 * Costruttore dell'Octorok: inizializza la tipologia, le coordinate nella mappa,
	 * il modello principale del gioco, la zona di spawn e imposta i parametri
	 * specifici della variante (punti vita, direzione iniziale, velocità, area
	 * solida di collisione e danno inflitto)
	 *
	 * @param t    tipologia dell'entità ({@link EntityType})
	 * @param x    coordinata orizzontale iniziale nella mappa
	 * @param y    coordinata verticale iniziale nella mappa
	 * @param gm   il modello principale del gioco
	 * @param sz   etichetta della mappa di spawn ({@link MapLabel})
	 * @param type identificativo numerico della variante dell'Octorok ({@code 1} mobile, altro stazionario)
	 */
	public OctorokModel(EntityType t, int x, int y, GameModel gm, MapLabel sz, int type) {
		super(t, x, y, gm, sz);
		currentHealth = 2;
		octoType = type;
		left = true;
		if (type == 1)
			direction = "left";
		else {
			direction = "up";
		}
		speed = 2;
	
		solidArea = new Rectangle(4, 8, 40, 36);		
		damage = (float) 0.5;

	}

	/**
	 * Verifica le condizioni di attacco a distanza e lancia un proiettile {@code FIREBALL}:
	 * per la variante {@code 1} scaglia la sfera di fuoco solo quando il giocatore si trova
	 * allineato sulla stessa riga o colonna di tile, mentre per le altre varianti
	 * attacca indipendentemente dalla posizione del giocatore.
	 */
	public void checkCast() {

		// Confronto in coordinate tile, non in pixel: per la variante
		// mobile basta che Link sia sulla stessa riga o colonna.
		int player_x_row = gm.getPlayerM().getX() / TileManagerModel.tileSize;
		int player_y_col = gm.getPlayerM().getY() / TileManagerModel.tileSize;

		int octorok_x_row = x / TileManagerModel.tileSize;
		int octorok_y_col = y / TileManagerModel.tileSize;
		if (octoType == 1) {
			if ((player_x_row == octorok_x_row) || (octorok_y_col == player_y_col)) {
				throwProjectile(EntityType.FIREBALL, 1);
			}
		} else {
			throwProjectile(EntityType.FIREBALL, 1);

		}

	}

	/**
	 * Aggiorna lo stato dell'Octorok ad ogni ciclo di gioco: applica il movimento
	 * tramite {@link MobModel#update()} solo per la variante mobile ({@code octoType == 1})
	 * e gestisce il timer di cooldown per l'esecuzione degli attacchi a distanza.
	 */
	@Override
	public void update() {
		if (octoType == 1)
			super.update();

		if (castCoolDown == 0) {
			checkCast();
			castCoolDown = 30;
		}
		castCoolDown--;

	}

}