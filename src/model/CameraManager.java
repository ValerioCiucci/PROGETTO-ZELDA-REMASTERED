package model;
/**
 * Gestisce la posizione della telecamera di gioco e le transizioni fluide
 * tra schermate adiacenti quando il giocatore raggiunge i bordi della vista corrente.
 *
 * @author Valerio Ciucci
 */
public class CameraManager {
	private int cameraX = 0;
	private int cameraY =0;
	GameModel gm;
	
	int nextScreen = 0;
	int mapDirection=0;
	public static boolean isLoading = false;
	/**
	 * Costruttore del gestore della telecamera: associa il modello principale
	 * e imposta la posizione verticale iniziale della camera.
	 *
	 * @param gm il modello principale del gioco
	 */
	public CameraManager(GameModel gm) {
		this.gm=gm;
		cameraY=gm.screenHeight+TileManagerModel.tileSize;
	}
	/**
	 * Verifica se l'entità specificata ha superato i bordi della schermata
	 * visibile e se nella direzione di uscita è presente una porzione valida di mappa.
	 *
	 * @param entity l'entità di cui controllare la posizione rispetto alla camera
	 * @return {@code 1} per uscita a destra, {@code 2} a sinistra, {@code 3} in basso,
	 *         {@code 4} in alto, oppure {@code 6} se non avviene alcun cambio schermata
	 */
	public int borderChecker(EntityModel entity) {
	    int vx = entity.x - cameraX;
	    int vy = entity.y - cameraY;
//DESTRA
	    if (vx > gm.screenWidth && hasTile(cameraX + gm.screenWidth, cameraY)) {
	        return 1;
	    } else if (vx < 0 && hasTile(cameraX - gm.screenWidth, cameraY)) { //SINISTRA
	        return 2;
	    } else if (vy > gm.screenHeight && hasTile(cameraX, cameraY + gm.screenHeight)) {//GIU
	        return 3;
	    } else if (vy < 0 && hasTile(cameraX, cameraY - gm.screenHeight)) { //SU
	        return 4;
	    }

	    return 6;
	}

	/**
	 * Controlla se la schermata candidata contiene almeno il tile centrale:
	 * serve a non far scorrere la camera verso una zona fuori dalla mappa.
	 *
	 * @param nextCamX coordinata X candidata della camera in pixel
	 * @param nextCamY coordinata Y candidata della camera in pixel
	 * @return {@code true} se il tile centrale esiste nella griglia, {@code false} altrimenti
	 */
	private boolean hasTile(int nextCamX, int nextCamY) {
	    int col = (nextCamX + gm.screenWidth / 2) / TileManagerModel.tileSize;
	    int row = (nextCamY + gm.screenHeight / 2) / TileManagerModel.tileSize;
	    var map = gm.getMapModel().getMap();
	    return row >= 0 && row < map.size()
	        && col >= 0 && col < map.get(row).size()
	        && map.get(row).get(col) != null;
	}
	
	/**
	 * Restituisce la coordinata X corrente della telecamera.
	 *
	 * @return la coordinata X della camera in pixel
	 */
	public int getCameraX() {
		return cameraX;
	}
	/**
	 * Restituisce la coordinata Y corrente della telecamera.
	 *
	 * @return la coordinata Y della camera in pixel
	 */
	public int getCameraY() {
		return cameraY;
	}
	/**
	 * Imposta la coordinata X della telecamera.
	 *
	 * @param camX la nuova coordinata X della camera in pixel
	 */
	public void setCameraX(int camX) {
		
		cameraX=camX;
		
	}
	/**
	 * Imposta la coordinata Y della telecamera.
	 *
	 * @param camY la nuova coordinata Y della camera in pixel
	 */
public void setCameraY(int camY) {
		
		cameraY=camY;
		
	}
/**
 * Aggiorna la posizione della telecamera in base alla posizione del giocatore:
 * avvia una transizione scorrevole quando il giocatore oltrepassa un bordo
 * e sposta gradualmente la visuale fino alla schermata successiva.
 *
 * @param player il modello del giocatore da seguire
 */
public void checkCamera(PlayerModel player) {

	// La direzione si ricalcola solo a transizione ferma, così lo scorrimento
	// non cambia obiettivo a metà percorso.
	if (!isLoading()) {
		mapDirection = borderChecker(player);
	}

	
	if (mapDirection == 1) {
		if (!isLoading()) {
			nextScreen = cameraX + gm.screenWidth;
			setLoading(true);
		} else {
			if (cameraX < nextScreen) {
				cameraX += 16;
			} else {
				cameraX = nextScreen;
				setLoading(false);
			}
		}
	}
	// VERSO SINISTRA
	else if (mapDirection == 2) {
		if (!isLoading()) {
			nextScreen = cameraX - gm.screenWidth;
			setLoading(true);
		} else {
			if (cameraX > nextScreen) {
				cameraX -= 16;
			} else {
				cameraX = nextScreen;
				setLoading(false);
			}
		}
	}
	// VERSO GIÙ
	else if (mapDirection == 3) {
		if (!isLoading()) {
			nextScreen = cameraY + gm.screenHeight;
			setLoading(true);
		} else {
			if (cameraY < nextScreen) {
				cameraY += 16;
			} else {
				cameraY = nextScreen;
				setLoading(false);
			}
		}
	}
	// VERSO SU
	else if (mapDirection == 4) {
		if (!isLoading()) {
			nextScreen = cameraY - gm.screenHeight;
			setLoading(true);
		} else {
			if (cameraY > nextScreen) {
				cameraY -= 16;
			} else {
				cameraY = nextScreen;
				setLoading(false);
			}
		}
	}
}
/**
 * Indica se è attualmente in corso una transizione della telecamera.
 *
 * @return {@code true} se la camera sta effettuando lo scorrimento, {@code false} altrimenti
 */
public boolean isLoading() {
	return isLoading;
}
/**
 * Imposta lo stato di transizione della telecamera.
 *
 * @param isLoading {@code true} per segnalare uno scorrimento in corso, {@code false} altrimenti
 */
public void setLoading(boolean isLoading) {
	this.isLoading = isLoading;
}
		
}
