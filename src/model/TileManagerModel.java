package model;

import java.util.Collections;
/**
 * Modello per la gestione dei tile delle mappe di gioco: memorizza le
 * dimensioni della griglia, fornisce i metodi
 * per verificare la solidità dei tile e per sostituirli dinamicamente in gioco
 *
 * @author Valerio Ciucci
 */
public class TileManagerModel {

	//private ArrayList <ArrayList >mapTile;
	
	
	private GameModel gm;
	final static int originalTileSize = 16;
	final static int scale = 3;
	public static int tileSize = originalTileSize * scale;

	
	/**
	 * Costruttore del gestore dei tile
	 *
	 * @param gm il modello  del gioco
	 */
	
	
	
	public TileManagerModel(GameModel gm) {
	
		this.gm=gm;
		
		
		
		
		
		
		
	}
	
	/**
	 * Determina se il tile indicato è solido in base al suo intervallo numerico;
	 * consente ai proiettili di attraversare determinati tile speciali
	 * (come acqua o ostacoli bassi).
	 *
	 * @param num identificativo numerico del tile
	 * @param entity l'entità che effettua il controllo di collisione
	 * @return {@code true} se il tile blocca il movimento, {@code false} altrimenti
	 */

	
public boolean isTileSolid(int num,EntityModel entity) {
		
	// Eccezioni per i proiettili: alcuni tile bloccano Link ma non i colpi.
	if(entity instanceof Projectile) {
		
		
		if(num==84 || num==39 ||num==33 ||num==29 || num==123) {
			
			return false;
		}
		
	}
		
	
		if ((num>=20 && num<85) || (num>110) ) {
			
			
			
			return true;
			
		}
		

		else {
			return false;
		}
		
		
	}
/**
 * Sostituisce tutte le occorrenze di un tile con un altro nella riga
 * specificata della mappa attiva
 *
 * @param row indice della riga nella matrice della mappa
 * @param tile1 identificativo del tile da sostituire
 * @param tile2 identificativo del nuovo tile da inserire
*/
public void replaceTile(int row,int tile1,int tile2) {
	
	Collections.replaceAll(gm.getMapModel().getMap().get(row), tile1, tile2);
	
}







}
