package model;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Set;
import java.util.stream.Collectors;

import controller.KeyHandler;
import view.ProfilePanel;

/**
 * Nucleo logico dell'intero gioco: estende Observable e coordina lo stato
 * dell'applicazione, la logica di aggiornamento e le notifiche verso le View.
 * Gestisce in particolare:
 * <ul>
 *   <li>Notifiche agli Observer per cambi di stato, eventi di gioco, nuove entità e musica</li>
 *   <li>Mappa delle zone di gioco, transizioni tra aree, oggetti raccolti e nemici sconfitti</li>
 *   <li>Profilo attivo, lista profili e meccaniche di caricamento e salvataggio</li>
 *   <li>Riferimenti principali a giocatore, gestore del TileManagerModel e CameraManager</li>
 * </ul>
 *
 * @author Valerio Ciucci
 */
@SuppressWarnings("deprecation")
public class GameModel extends Observable {
	/**
	 * state è una variabile di tipo GameState(enum) utilizzata per il cambio di stato
	 * che viene letta tramite notifica degli observer dalle classi view, che si occuperanno in base allo stato di disegnare schermate o far partire audio
	 */
	private GameState state = GameState.TITLESCREEN;
	
	/**
	 * Riferimento al model del giocatore
	 */
	
	private PlayerModel player;
	 /** Riferimento al TileManagerModel, utilizzato per fornire la dimensione dei tile,
	 * sostituire tile in momenti chiave del gioco e controllare se un tile è solido.
	 */
	private TileManagerModel tm;
	 /** 
		 * Set utilizzato per segnare gli item già raccolti, in modo da non doverli rigenerare al ricaricamento della mappa
		 */
	private Set<String> justCollected;
	/** 
	 * Set utilizzato per non far rispawnare mob e npc in determinate situazioni
	 */
	private Set<String> justKilled= new HashSet<>();
	/** 
	 * CameraManager si occupa della telecamera di gioco, che segue il giocatore al cambio di livello
	 */
	private CameraManager camera;
	/** 
	 * Questa stringa è stata utilizzata per memorizzare i caratteri inseriti dall'utente nel momento di inserimento del nome
	 */
	private String typed = "";
	/** 
	 * Dimensioni dello schermo
	 */
	
	public final int screenWidth = tm.tileSize * 16;
	public final int screenHeight = tm.tileSize * 10;
	/** 
	 * Indice di selezione utilizzato per scorrere i pulsanti del ProfilePanel,PauseView e GameoverView
	 */
	private int selectedIndex = 0;
	/** 
	 * Lista di profili salvati nella memoria
	 */
	
	private List<Profile> profileList;
	/**
	 * Mappa delle aree di gioco caricate, ciascuna associata alla propria etichetta
	 * (MapLabel) per gestire più facilmente il passaggio da una zona all'altra.
	 */
	private Map<MapLabel, MapModel> maps;
	/**
	 * 
	 * Etichetta della mappa in funzione
	 */
	private MapLabel mapLoaded;
	
	/**
	 * CoolDown di attesa utilizzato per ritardare l'accesso alla boss battle
	 * dopo lo sblocco della porta con la chiave, evitando il teletrasporto immediato.
	 */
	

	int coolDown = 0;
	/**
	Utilizzata per alternare la visualizzazione della classifica ,alla pressione del tasto C
	 */
	private boolean viewLeaderboard=false;
	
	/**
	Profilo attivo durante il gioco
	 */

	private Profile profile;
	/**
	 * Costruttore del modello: inizializza le strutture dati, i gestori
	 * principali (giocatore, tile, camera) e carica i profili salvati.
	 */
	public GameModel() {
		justCollected = new HashSet<>();
		justKilled = new HashSet<>();
		loadAllProfiles();
		this.player = new PlayerModel(this);
		this.tm = new TileManagerModel(this);
		this.camera = new CameraManager(this);
		maps = new HashMap();

	}
	/**
	 * Restituisce il profilo attivo nella partita corrente.
	 *
	 * @return il profilo attivo, oppure {@code null} se non è ancora stato scelto
	 */
	public Profile getProfile() {
		return profile;
		
		
	}
	/**
	 * inserisce i MapModel dentro la Mappa
	 * 
	 */
	public void setupMaps() {
		maps.clear();
		maps.put(MapLabel.OVERWORLD, new MapModel(MapLabel.OVERWORLD, this));
		maps.put(MapLabel.DUNGEON, new MapModel(MapLabel.DUNGEON, this));
		maps.put(MapLabel.SHOPMAP, new MapModel(MapLabel.SHOPMAP, this));
		maps.put(MapLabel.TREASUREMAP, new MapModel(MapLabel.TREASUREMAP, this));
		maps.put(MapLabel.BOSSBATTLEMAP, new MapModel(MapLabel.BOSSBATTLEMAP, this));

	}
	
	/**
	 * Restituisce le mappe
	 * @return mappe caricate
	 */
	public Map<MapLabel, MapModel> getMaps() {
		return maps;
	}
	/**
	 * Restituisce l'etichetta della mappa caricata
	 * @return etichetta della mappa
	 */
	public MapLabel getMapLoaded() {
		return mapLoaded;
	}
	/**Cambia la mappa caricata
	 * @param label etichetta della mappa
	 * 
	 */
	public void changeMap(MapLabel label) {
		mapLoaded = label;

	}
	/**
	 * Restituisce il modello della mappa attiva, individuata da {@code mapLoaded}.
	 *
	 * @return la mappa attiva tra quelle caricate in {@code maps}
	 */
	public MapModel getMapModel() {
		return maps.get(mapLoaded);

	}
	/**
	 * Restituisce i mob da non far rigenerare
	 * @return lista di entity da non far rigenerare
	 */
	public Set<String> getJustKilled(){
		return justKilled;
		
	}
	/**
	 * Carica tutti i profili trovati dal SaveManager
	 * 
	 */
	public void loadAllProfiles() {

		profileList = SaveManager.getAllProfiles();

	}
	/**
	 * Restituisce la lista delle entità della mappa attiva
	 * @return Lista di entità
	 */
	public List<EntityModel> getMapEntities() {
		return maps.get(mapLoaded).getEntities();
	}
	/**Cambia la lista delle entità di una mappa
	 * @param list lista di entità
	 * 
	 */
	public void setMapEntities(List<EntityModel> list) {
		maps.get(mapLoaded).setEntities(list);
	}
	/**
	 * Pulisce la lista delle entità di una mappa
	 */
	public void clearMapEntities() {
		maps.get(mapLoaded).clearEntities();
	}
	/**Restituisce la lista degli Items presenti nella mappa
	 * 
	 * @return lista degli item
	 */
	public List<Item> getMapItems() {
		return maps.get(mapLoaded).getItems();
	}
/** Restituisce il tilemanagermodel
 * 
 * @return TileManagerModel
 */
	public TileManagerModel getTileManager() {
		return tm;
	}
/**Restituisce il gamestate
 * 
 * @return stato di gioco
 */
	public GameState getGameState() {
		return state;
	}
	/**Restituisce il playermodel
	 * 
	 * @return  player
	 */
	public PlayerModel getPlayerM() {
		return player;
	}
	/**
	 * Restituisce l'indice selezionato
	 * @return indice selezionato
	 */
	public int getSelectedIndex() {

		return selectedIndex;
	}
	/** Restituisce la lista di profili salvati
	 * 
	 * @return lista dei profili
	 */
	public List<Profile> getProfileList() {
		return profileList;
	}
	/**
	 * 
	 *  ripristina l'indice di selezione
	 */
	public void resetSelectedIndex() {
		selectedIndex = 0;
	}
	/**
	 * Decrementa l'indice di selezione  ({@code selectedIndex}) fino al
	 * limite minimo di {@code 0} per spostare il cursore verso l'opzione superiore
	 * e avvia l'evento {@link GameEvent#SELECT_SOUND} per riprodurre il suono di
	 * selezione
	 */
	public void selectNext() {
		if (selectedIndex > 0)

			selectedIndex--;
		startEvent(GameEvent.SELECT_SOUND);

	}

	/**
	 * Incrementa l'indice di selezione  ({@code selectedIndex}) fino al
	 * limite massimo di {@code 2} per spostare il cursore verso l'opzione inferiore
	 * e avvia l'evento {@link GameEvent#SELECT_SOUND} per riprodurre il suono di
	 * selezione.
	 */
	public void selectPrevious() {
		int maxIndex = (state == GameState.GAME_OVER) ? 1 : 2;
		if (selectedIndex < maxIndex)
			selectedIndex++;
		startEvent(GameEvent.SELECT_SOUND);
	}

	/** Cambia il profilo in funzione
	 * 
	 * @param p profilo in sostituzione al precedente
	 */
	public void setActiveProfile(Profile p) {

		profile = p;
	}
	/**Cambia lo stato di gioco e lo notifica alle altre classi
	 * 
	 * @param state stato di gioco
	 */
	public void changeGameState(GameState state) {
		if (state != this.state) {
			this.state = state;
			if (state == GameState.GAME_OVER) {
				selectedIndex = 0;
			}
			// Pattern Observer: setChanged abilita l'invio e notifyObservers
			// comunica il nuovo stato alle view registrate.
			setChanged();
			notifyObservers(state);
		}
	}
/**
 * Avvisa le altre classi del cambio di stato
 */
	public void notifyState() {

		setChanged();
		notifyObservers(state);

	}
	/**
	 * Ripristina typed
	 */
	public void resetTyped() {
		typed = "";
	}
/**
 * Aggiunge un carattere al nome del profilo in fase di inserimento,
 * fino a un massimo di dieci caratteri, notificando il suono di digitazione.
 *
 * @param c carattere da tastiera da aggiungere a {@code typed}
 */
	public void type(char c) {
		if(typed.length()<10) {
		setChanged();
		notifyObservers(GameEvent.TYPING_SOUND);
		typed += c;
		}
	}
	/**
	 * Restituisce la stringa attualmente digitata dall'utente
	 *
	 * @return il testo digitato finora
	 */
	public String getTyped() {
		return typed;
	}

	/**
	 * Teletrasporta il giocatore alle coordinate specificate
	 *
	 * @param x coordinata orizzontale di destinazione
	 * @param y coordinata verticale di destinazione
	 */
	public void teleportPlayer(int x, int y) {
		player.x = x;
		player.y = y;
	}
/**
 * Rimuove l'ultimo carattere scritto nel typed
 */
	public void removeLastChar() {
	
		setChanged();
		notifyObservers(GameEvent.TYPING_SOUND);
		if (typed.length() > 0) {
			typed = typed.substring(0, typed.length() - 1);
		}
	}
	
	
	/**
	 *   Controlla se il profilo selezionato è nuovo e nel aziona lo stato di scrittura, altrimenti lo carica con tutti i dati relativi al salvataggio selezionato
	 */
	public void checkProfile() {
		if ("NUOVA PARTITA".equals(profileList.get(selectedIndex).getNick())) {
			changeGameState(GameState.TYPING);

		} else {
			
			justCollected.clear();
			justKilled.clear();
			Profile p = SaveManager.loadProfile(profileList.get(selectedIndex).getNick());
			player.rupees = p.getRupees();
			
			player.setX( p.getX());
			player.setY(  p.getY());
			
			player.setAlive(true);
			player.setCollisionOn(false);
		
			player.clearInventory();
			player.setSelectedIndex(0);
			player.setArrows(p.getArrows());
			player.setPotions(p.getPotions());
			player.setKey(p.isKey());
			player.resetCoolDown();
			player.setScore(0);
			justCollected = new HashSet<>(p.getJustCollected());
			justKilled = new HashSet<>(p.getJustKilled());

			player.setTriforce(false);
			player.setDirection(p.getDirection());
			camera.setCameraX(p.getCameraX());
			camera.setCameraY(p.getCameraY());
			player.setCurrentHealth( p.getCurrentHealth());
			player.setFullHealth( p.getFullHealth());

			player.setDamaged(false);

			// Nel salvataggio restano solo i tipi: l'inventario viene
			// ricostruito come lista di oggetti Item.
			for (ItemType item : p.getInventory()) {
			    player.addInventory(new Item(item, 0, 0));
			}

			setupMaps();
			p.incrementGamesPlayed();
			changeMap(p.getLabel());
			setActiveProfile(p);
			SaveManager.saveProfile(p);

			notifyIndex(); 
			changeGameState(GameState.PLAYING);

		}
	}
	/**
	 * Gestisce il salvataggio del profilo: se il gioco non è in pausa o in game over,
	 * inizializza una nuova partita/salvataggio con i valori predefiniti,
	 * altrimenti salva i progressi correnti della partita in corso
	 * (escludendo l'area della boss battle).
	 */

	public void saveProfile() {
		if (state != GameState.PAUSE && state != GameState.GAME_OVER) {
			typed = typed.replace("\n", "");

	
			if(state!=GameState.GUIDE)
			profile = new Profile(typed, getSelectedIndex());

			
			
			int currentHealth = 3;
			int x = 300;
			int y = 700;
			int rupees = 0;
			String direction = "down";
			int cameraX = 0;
			int cameraY = 528;
			justKilled.clear();
			justCollected.clear();
			List<ItemType> inventory = new ArrayList<>();
			String path = "/map/world5";
			profile.incrementGamesPlayed();
			player.clearInventory();
			player.setRupees(0);
			player.setPotions(0);
			player.setArrows(0);
			player.setTriforce(false);
			player.setKey(false);
			player.setScore(0);
			profile.saveProgress(currentHealth, currentHealth, x, y, rupees, direction, cameraX, cameraY,
					MapLabel.OVERWORLD, inventory, new HashSet<>(),new HashSet<>(),profile.getGamesPlayed(),profile.getGamesWon(),profile.getGamesLose(),profile.getHighestScore(),false,0,0);
			changeMap(MapLabel.OVERWORLD);
			player.setX(profile.getX());
			player.setY (profile.getY());
			player.setCurrentHealth( profile.getCurrentHealth());
			player.setFullHealth (profile.getFullHealth());
			player.setDamaged (false);
			player.resetCoolDown();
			

			player.setDirection( profile.getDirection());
			camera.setCameraX(profile.getCameraX());
			camera.setCameraY(screenHeight+TileManagerModel.tileSize);
			

			setupMaps();
			SaveManager.saveProfile(profile);
			if(state!=GameState.GUIDE)
			SaveManager.loadProfile(typed);
			setActiveProfile(profile);
			if(state!=GameState.GUIDE)
			changeGameState(GameState.PLAYING);
			checkMusic();
			if(profile.getGamesPlayed()<2) {
				changeGameState(GameState.GUIDE);
				startEvent(GameEvent.FIRSTSTART);
				
			}
			
			
			
		} else {
			
			List<ItemType> inventory=new ArrayList<>();
			// Per la serializzazione l'inventario è ridotto ai soli ItemType.
			for(Item item:player.inventory) {
				inventory.add(item.getType());
			}
			
			if(mapLoaded!=MapLabel.BOSSBATTLEMAP) {
			
			profile.saveProgress(player.currentHealth,player.fullHealth, player.x, player.y, player.rupees,player.direction, camera.getCameraX(), camera.getCameraY(), mapLoaded, inventory,justCollected,justKilled,profile.getGamesPlayed(),profile.getGamesWon(),profile.getGamesLose(),(player.getScore()>=profile.getScore())?player.getScore():profile.getScore(),player.isKey(),player.getPotions(),player.getArrows());
			SaveManager.saveProfile(profile);
			
			
		changeGameState(GameState.GUIDE);
		startEvent(GameEvent.GAMESAVED);
			}
			else {
				changeGameState(GameState.GUIDE);
				startEvent(GameEvent.GAMENOTSAVED);
				
			}
			
			

			
			

		}

	}
	/**
	 * Avvia un evento di gioco e lo notifica agli Observer.
	 * Per eventi legati al giocatore (come ITEM_FOUND o LINK_DAMAGED),
	 * imposta anche il relativo tempo di blocco/animazione in PlayerModel.
	 *
	 * @param event l'evento di gioco da avviare e notificare
	 */

	public void startEvent(GameEvent event) {
		
		switch(event) {
		
		case ITEM_FOUND:
			getPlayerM().setPlayerEvent(true,40);
			break;
		case LINK_DAMAGED:
			getPlayerM().setPlayerEvent(true,8);
			break;
		
		
		}
		
		
		
		setChanged();
		notifyObservers(event);

	}
	/**
	 * Controlla se il tile indicato corrisponde a un ingresso, a una porta chiusa
	 * o a un evento speciale (come l'incontro con la principessa Zelda). In caso di ingresso, gestisce
	 * il teletrasporto del giocatore e il cambio verso la mappa collegata.
	 *
	 * @param num identificativo numerico del tile in collisione
	 * @param row riga della mappa in cui sostituire il tile in caso di sblocco porta
	 */

	public void checkEntrance(int num,int row) {
		List<EntityModel> temp=null;
		if(num==55 || num==56 || num==124) {
			// Stream: restano solo NPC e fuochi da non rigenerare;
			// gli altri spawn tornano disponibili rientrando nella zona.
			justKilled=justKilled.stream().filter(entity->entity.contains("OLD_MAN") || entity.contains("FIRE")).collect(Collectors.toSet());
		}
		
		if(num==57) {
			if(getPlayerM().isKey()) {
				tm.replaceTile(row, 57, 58);
				
				startEvent(GameEvent.SECRET_FOUND);
				changeGameState(GameState.GUIDE);
				coolDown=10;
			
			}
		
			
			
		}
		if(num==93) {
			Item item=new Item (ItemType.TRIFORCE,player.getX(),player.getY());
			player.inventory.add(item);
			startEvent(GameEvent.ITEM_FOUND);
			
			
		
			if (player.getScore() > profile.getHighestScore()) {
				profile.setScore(player.getScore());
			}
			profile.incrementGamesWon();
			SaveManager.saveProfile(profile);
			changeGameState(GameState.GUIDE);
		

			
			
		}
		
		if(num==58) {
			if(coolDown<=0) {
			camera.setCameraX(0);
			camera.setCameraY(528);

			teleportPlayer(screenWidth / 2, screenHeight +950);
			changeMap(MapLabel.BOSSBATTLEMAP);
			setupMaps();}
		}
		if(num==124) {
			
			camera.setCameraX(0);
			camera.setCameraY(528);
			teleportPlayer(screenWidth / 2, screenHeight - 10);
			changeMap(MapLabel.TREASUREMAP);
			setupMaps();
			
			
		}
		if(num==89) {

			teleportPlayer(248,1080);
			
			changeMap(MapLabel.OVERWORLD);
			camera.setCameraX(0);
			camera.setCameraY(1008-screenHeight);
			
			setupMaps();
		}
		
		if (num == 55) {
		
			

			
			teleportPlayer(screenWidth / 2, screenHeight - 10);
			changeMap(MapLabel.DUNGEON);
			setupMaps();
		

		}
		if (num == 27) {

			teleportPlayer(244, 596);
			if(getMapItems().size()==0) {
				for(EntityModel entity:getMapEntities() ) {
					
					justKilled.add(String.valueOf(entity.type)+String.valueOf(entity.getX())+String.valueOf(entity.getY()));
					
					
				}
				
			}
			changeMap(MapLabel.OVERWORLD);
			
			setupMaps();
			

			

		}
		
		if (num == 56) {
			
			


			camera.setCameraX(0);
			camera.setCameraY(528);

			teleportPlayer(screenWidth / 2, screenHeight - 10);
			changeMap(MapLabel.SHOPMAP);
			setupMaps();
		}
		if(num==28) {
			

			teleportPlayer(2646,648);
			
			changeMap(MapLabel.OVERWORLD);
			camera.setCameraX(2304);
			camera.setCameraY(528-screenHeight);
			
			setupMaps();
			
		}
		

	}
/**
 * Notifica agli observer la mappa in funzione
 * @param label etichetta mappa
 */
	public void notifyMap(MapLabel label) {
		setChanged();
		notifyObservers(label);

	}
	/**
	 * Notifica agli observer l'aggiunta di un'entità
	 * @param entity entità da aggiungere
	 */
	public void notifyNewEntity(EntityModel entity) {

		setChanged();
		notifyObservers(entity);

	}
	/**
	 * Registra l'identificativo di un'entità da non rigenerare al
	 * ricaricamento della mappa (ad esempio un mob già sconfitto).
	 *
	 * @param entityKilled identificativo dell'entità da non rigenerare
	 */
	public void addJustKilled(String entityKilled) {
		this.justKilled.add(entityKilled);
	}
	/**
	 * Notifica gli Observer del cambio di indice
	 */
	public void notifyIndex() {

		setChanged();
		notifyObservers(player.getSelectedIndex());
	}
	/**
	 * Notifica gli observer di quale mappa è in funzione, in base a quello fa partire la musica dedicata
	 */
	public void checkMusic() {
		setChanged();
		notifyObservers(maps.get(mapLoaded).getLabel());
	}
/**
 * Restituisce il cammeraManager
 * @return CameraManager
 */

	public CameraManager getCameraManager() {
		return camera;
	}
	/**
	 * Aggiorna la logica di gioco ad ogni tick quando lo stato è PLAYING:
	 * gestisce le entità della mappa attiva (se la camera non è in caricamento),
	 * la musica di sottofondo, il movimento della camera e il contatore di cooldown.
	 */
	public void update() {

		if (state == GameState.PLAYING) {
			if (!camera.isLoading()) {
				
				maps.get(mapLoaded).checkEntities();

			}

			maps.get(mapLoaded).checkMusic();

			camera.checkCamera(player);
		if(coolDown>0)
		coolDown--;
		
		}

		
	}

/**
 * Restituisce il set degli oggetti raccolti
 * @return set oggetti raccolti
 */

	public Set<String> getJustCollected() {
		return justCollected;
	}
/**
 * Aggiunge un item già raccolto
 * @param itemCollected item raccolto
 */
	public void addJustCollected(String itemCollected) {
		this.justCollected.add(itemCollected);
	}
	/**
	 * Indica se la visualizzazione della classifica è attiva.
	 *
	 * @return true se la classifica deve essere visualizzata, false altrimenti
	 */
	public boolean isViewLeaderboard() {
		return viewLeaderboard;
	}

	/**
	 * Imposta lo stato di visualizzazione della classifica.
	 *
	 * @param viewLeaderboard true per mostrare la classifica, false per nasconderla
	 */
	public void setViewLeaderboard(boolean viewLeaderboard) {
		this.viewLeaderboard = viewLeaderboard;
	}}

