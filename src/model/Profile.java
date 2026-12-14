package model;

import java.io.Serializable;
import java.util.List;
import java.util.Set;
/**
 * Rappresenta il profilo utente serializzabile del gioco.
 * Memorizza i dati  (nickname e indice avatar), le statistiche delle
 * partite (giocate, vinte, perse e punteggio massimo) e lo stato completo
 * dell'ultimo salvataggio (posizione, vita, inventario, mappa e progressi).
 * Essendo serializzato da SaveManager, contiene solo dati di salvataggio.
 *
 * @author Valerio Ciucci
 */
public class Profile implements Serializable{
	private String nickname;
	private int avatarIndex;
	private int gamesPlayed;
	private int gamesWon;
	private int highestScore;
	private float currentHealth;
	private int fullHealth;
	private int x;
	private int y;
	private int rupees;
	private int gamesLose;
	private String direction;
	private MapLabel label;
	private List<ItemType> inventory;
private Set<String> justCollected;
private Set<String> justKilled;
private boolean key;
private int arrows;
private int potions;


	private int cameraX;
	private int cameraY;
	/**
	 * Costruttore del profilo: inizializza il nickname, l'avatar scelto e azzera
	 * i contatori delle partite e del punteggio massimo.
	 *
	 * @param nick nickname del giocatore
	 * @param index indice dell'avatar selezionato
	 */

	public Profile(String nick,int  index) {
		nickname=nick;
		avatarIndex=index;
		setGamesPlayed(0);
		gamesWon=0;
		setHighestScore(0);
		
		
		
	}
	/**
	 * Aggiorna tutti i dati  e le statistiche del profilo corrente
	 *
	 * @param currentHealth vita attuale del giocatore
	 * @param FullHealth vita massima del giocatore
	 * @param x coordinata X del giocatore nella mappa
	 * @param y coordinata Y del giocatore nella mappa
	 * @param rupees numero di rupie possedute
	 * @param direction direzione verso cui è rivolto il giocatore
	 * @param cameraX coordinata X della telecamera
	 * @param cameraY coordinata Y della telecamera
	 * @param label etichetta della mappa corrente
	 * @param inventory lista dei tipi di oggetti nell'inventario
	 * @param justC insieme degli identificativi degli oggetti già raccolti
	 * @param justK insieme degli identificativi delle entità già eliminate
	 * @param gamesPlayed numero totale di partite giocate
	 * @param gamesWon numero di partite vinte
	 * @param gamesLose numero di partite perse
	 * @param hscore punteggio più alto registrato
	 * @param key {@code true} se il giocatore possiede la chiave, {@code false} altrimenti
	 * @param potions numero di pozioni possedute
	 * @param arrows numero di frecce possedute
	 */
	public void saveProgress(float currentHealth,int FullHealth,int x,int y,int rupees,String direction,int cameraX,int cameraY,MapLabel label,List<ItemType> inventory,Set<String> justC,Set<String> justK,int gamesPlayed,int gamesWon,int gamesLose,int hscore,boolean key,int potions,int arrows) {
		
		this.currentHealth=currentHealth;
		this.fullHealth=FullHealth;
		this.x=x;
		this.y=y;
		this.rupees=rupees;
		this.direction=direction;
		this.cameraX=cameraX;
		this.cameraY=cameraY;
		this.label=label;
		this.inventory=inventory;
		this.setJustCollected(justC);
		this.setGamesPlayed(gamesPlayed);
		this.gamesWon=gamesWon;
		this.setHighestScore(hscore);
		this.setJustKilled(justK);
		this.gamesLose=gamesLose;
		this.key=key;
		this.potions=potions;
		this.arrows=arrows;
		
		
		
		System.out.println("Progressi salvati");
		
	}
	/** Restituisce la lista dei tipo di oggetto presenti nell'inventario
	 * @return lista di tipi di oggetto*/

	public List<ItemType> getInventory(){
		return inventory;
	}
	/**Restituisce l'etichetta della mappa salvata
	 *
	 *  @return l'etichetta della mappa salvata */

	public MapLabel getLabel() {
		return label;
	}/**Restituisce la coordinata x della telecamera
	 *
	 * @return la coordinata X della telecamera salvata */

	public int getCameraX() {
		return cameraX;
	}/**Restituisce la coordinata y della telecamera
	 *@return la coordinata Y della telecamera salvata */

	public int getCameraY() {
		return cameraY;
	}/** Restituisce l'ultima direzione del giocatore
	*@return l'ultima direzione del giocatore */

	public String getDirection() {
		
		return direction;
	}/** Restituisce la coordinata x del giocatore
	*@return la coordinata X del giocatore */

	public int getX() {
		return x;
	}/** Restituisce la coordinata y del giocatore
	 * @return la coordinata Y del giocatore */

	public int getY() {
		return y;
	}/** Restituisce i punti vita correnti salvati
	 * @return punti vita correnti salvati */

	public float getCurrentHealth() {
		return currentHealth;
	}/** Restituisce i punti vita massimi salvati
	 * @return punti vita massimi salvati */

	public int getFullHealth() {
		return fullHealth;
	}/**Restituisce il numero di rupie possedute
	*@return il numero di rupie possedute */

	public int getRupees() {
		return rupees;
	}
	/**Restituisce il nickname del profilo
	*@return nickname del profilo  */
	public String getNick() {
		return nickname;
		
	}
	/**
	 * Restituisce il numero di partite vinte
	 *
	 * @return il numero di partite vinte
	 */
	public int getGamesWon() {
		return gamesWon;
		
	}
	/** Incrementa di uno il contatore delle partite giocate. */

	
	public void incrementGamesPlayed() {
		setGamesPlayed(getGamesPlayed() + 1);
		
		
		
	}
	
	/** Incrementa di uno il contatore delle partite vinte. */
	public void incrementGamesWon() {
		gamesWon++;
		
		
		
	}
	/** Incrementa di uno il contatore delle partite perse. */
	public void incrementGamesLose() {
		setGamesLose(getGamesLose() + 1);
		
		
		
	}
	/**
	 * Imposta il punteggio associato al profilo
	 *
	 * @param Score punteggio da impostare sul profilo
	 */

	public void setScore(int Score) {
		this.highestScore=Score;
	}
	/**
	 * Restituisce il punteggio associato al profilo
	 *
	 * @return il punteggio associato al profilo
	 */

	public int getScore() {
		return highestScore;
	}
	/**
	 * Restituisce l'insieme degli oggetti già raccolti
	 *
	 * @return l'insieme degli oggetti già raccolti
	 */

	public Set<String> getJustCollected() {
		return justCollected;
	}
	/**
	 * Imposta l'insieme degli oggetti già raccolti
	 *
	 * @param justCollected insieme degli oggetti già raccolti da impostare
	 */

	public void setJustCollected(Set<String> justCollected) {
		this.justCollected = justCollected;
	}
	/**
	 * Restituisce il numero di partite giocate
	 *
	 * @return il numero di partite giocate
	 */

	public int getGamesPlayed() {
		return gamesPlayed;
	}
	/**
	 * Imposta il numero di partite giocate
	 *
	 * @param gamesPlayed numero di partite giocate da impostare
	 */

	public void setGamesPlayed(int gamesPlayed) {
		this.gamesPlayed = gamesPlayed;
	}
	/**
	 * Restituisce il punteggio massimo registrato
	 *
	 * @return il punteggio massimo registrato
	 */

	public int getHighestScore() {
		return highestScore;
	}
	/**
	 * Imposta il punteggio massimo registrato
	 *
	 * @param highestScore punteggio massimo da impostare
	 */

	public void setHighestScore(int highestScore) {
		this.highestScore = highestScore;
	}
	/**
	 * Restituisce l'insieme delle entità da non rigenerare
	 *
	 * @return l'insieme delle entità da non rigenerare
	 */

	public Set<String> getJustKilled() {
		return justKilled;
	}
	/**
	 * Imposta l'insieme delle entità da non rigenerare
	 *
	 * @param justKilled insieme delle entità da non rigenerare da impostare
	 */

	public void setJustKilled(Set<String> justKilled) {
		this.justKilled = justKilled;
	}
	/**
	 * Restituisce il numero di partite perse
	 *
	 * @return il numero di partite perse
	 */

	public int getGamesLose() {
		return gamesLose;
	}
	/**
	 * Imposta il numero di partite perse
	 *
	 * @param gameLose numero di partite perse da impostare
	 */

	public void setGamesLose(int gameLose) {
		this.gamesLose = gameLose;
	}
	/**
	 * Verifica se il giocatore possiede la chiave
	 *
	 * @return {@code true} se il giocatore possiede la chiave, {@code false} altrimenti
	 */

	public boolean isKey() {
		return key;
	}/**
	 * Imposta lo stato di possesso della chiave
	 *
	 * @param key per impostare la chiave
	 */

	public void setKey(boolean key) {
		this.key = key;
	}
	/**
	 * Restituisce il numero di frecce possedute
	 *
	 * @return il numero di frecce possedute
	 */

	public int getArrows() {
		return arrows;
	}
	/**
	 * Imposta il numero di frecce possedute
	 *
	 * @param arrows numero di frecce da impostare
	 */

	public void setArrows(int arrows) {
		this.arrows = arrows;
	}
	/**
	 * Restituisce il numero di pozioni possedute
	 *
	 * @return il numero di pozioni possedute
	 */

	public int getPotions() {
		return potions;
	}
	/**
	 * Imposta il numero di pozioni possedute
	 *
	 * @param potions numero di pozioni da impostare
	 */

	public void setPotions(int potions) {
		this.potions = potions;
	}
	/**
	 * Restituisce l'indice dell'avatar associato al profilo
	 *
	 * @return l'indice dell'avatar associato al profilo
	 */
	public int getAvatarIndex() {
		return avatarIndex;
	}

	/**
	 * Imposta l'indice dell'avatar associato al profilo
	 *
	 * @param avatarIndex il nuovo indice dell'avatar
	 */
	public void setAvatarIndex(int avatarIndex) {
		this.avatarIndex = avatarIndex;
	}
}