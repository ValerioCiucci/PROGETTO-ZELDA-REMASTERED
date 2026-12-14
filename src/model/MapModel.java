package model;

import java.awt.Rectangle;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@SuppressWarnings("deprecation")
/**
 * Rappresenta una mappa di gioco del modello: gestisce il caricamento dei tile
 * da file di testo, l'elenco delle entità e degli oggetti presenti nella zona,
 * lo spawn dinamico e l'aggiornamento della musica associata alla mappa.
 *
 * @author Valerio Ciucci
 */
public class MapModel {
	private MapLabel label;
	private String path;
	private ArrayList<ArrayList> map;
	private List<EntityModel> entities;
	private List<Item> items;
	int musicCoolDown = 0;

	GameModel gm;

	/**
	 * Costruttore della mappa: associa l'etichetta e il modello principale,
	 * inizializza le liste di entità e oggetti, imposta il percorso del file,
	 * carica i dati della mappa e aggiunge il giocatore alle entità attive.
	 *
	 * @param label etichetta identificativa della mappa
	 * @param gm il modello principale del gioco
	 */
	public MapModel(MapLabel label, GameModel gm) {

		this.gm = gm;
		this.label = label;
		this.setEntities(new ArrayList<>());
		this.setItems(new ArrayList<>());
		setupPath();
		loadMap();
		addEntity(gm.getPlayerM());
	}
	/**
	 * Restituisce la matrice bidimensionale dei tile caricati per la mappa.
	 *
	 * @return la griglia della mappa sotto forma di lista di righe
	 */
	public ArrayList<ArrayList> getMap() {
		return map;
	}
	/**
	 * Imposta il percorso del file risorsa corrispondente all'etichetta
	 * della mappa corrente (Overworld, Dungeon, Shop, Treasure o Boss Battle).
	 */
	public void setupPath() {
		switch (label) {

		case OVERWORLD:
			path = "/map/world5";
			break;
		case DUNGEON:
			path = "/map/DungeonMap";
			break;
		case SHOPMAP:
			path = "/map/ShopMap";
			break;
		case TREASUREMAP:
			path = "/map/TreasureMap";
			break;
		case BOSSBATTLEMAP:
			path = "/map/BossbattleMap";
			break;

		}
	}
	/**
	 * Aggiorna lo stato delle entità presenti nella mappa all'interno dell'area
	 * visibile dalla telecamera.
	 */
	public void checkEntities() {

		Rectangle camera = new Rectangle(gm.getCameraManager().getCameraX(), gm.getCameraManager().getCameraY(),
				gm.screenWidth + 100, gm.screenHeight + 100);

		Rectangle camera2 = new Rectangle(gm.getCameraManager().getCameraX(), gm.getCameraManager().getCameraY(),
				gm.screenWidth - 100, gm.screenHeight - 100);

		// Iterazione su una copia: l'update può aggiungere proiettili
		// senza modificare la lista che si sta scorrendo.
		new ArrayList<>(entities).forEach(entity -> {
			Rectangle entityBox = new Rectangle(entity.getX() + entity.solidArea.x, entity.getY() + entity.solidArea.y,
					entity.solidArea.width, entity.solidArea.height);

			if (entityBox.intersects(camera)) {

				entity.update();
				if (!(entity instanceof GanonModel))
					entity.setVisible(true);
			} else {
				if (!(entity instanceof GanonModel))
					entity.setVisible(false);
			}
		});

		entities.removeIf(entity -> {
			Rectangle entityBox = new Rectangle(entity.getX() + entity.solidArea.x, entity.getY() + entity.solidArea.y,
					entity.solidArea.width, entity.solidArea.height);

			if (entity instanceof Projectile)
				return !entityBox.intersects(camera);

			return false;

		});

		// Stream: rimuove in blocco le entità sconfitte o disattivate.
		entities = entities.stream().filter(EntityModel::isAlive)

				.collect(Collectors.toList());

	}
	/**
	 * Rimuove tutte le entità dalla mappa ad eccezione del giocatore
	 */
	public void clearEntities() {

		entities = getEntities().stream().filter(entity -> entity instanceof PlayerModel).collect(Collectors.toList());
	}
	/**
	 * Rimuove l'ultima entità aggiunta alla lista delle entità della mappa
	 */
	public void removeEntity() {
		entities.removeLast();
	}/**
	 * Rimuove l'ultimo oggetto aggiunto alla lista degli oggetti della mappa.
	 */

	public void removeItem() {
		items.removeLast();
	}/**
	 * Aggiunge un'entità alla mappa corrente
	 *
	 * @param em l'entità da inserire nella mappa
	 */

	public void addEntity(EntityModel em) {

		entities.add(em);
	}
	/**
	 * Aggiunge un oggetto raccoglibile alla mappa corrente
	 *
	 * @param it l'item da inserire nella mappa
	 */
	public void addItem(Item it) {

		items.add(it);
	}
	/**
	 * Valuta il numero del tile nella posizione specificata ed effettua lo spawn
	 * dell'entità o dell'oggetto corrispondente nella mappa, notificandolo al modello.
	 *
	 * @param num identificativo numerico del tile di spawn
	 * @param col indice di colonna nella griglia della mappa
	 * @param row indice di riga nella griglia della mappa
	 */
	public void checkSpawn(int num, int col, int row) {
		// Gli identificativi tipo+coordinate evitano di rigenerare
		// mob già sconfitti e oggetti già raccolti.
		int x = 0;
		int y = 0;
		if (col != 0)
			x = (TileManagerModel.tileSize * col);
		if (row != 0)
			y = (TileManagerModel.tileSize * row);

		if (num == 8) {
			EntityModel entity = new NpcModel(EntityType.OLD_MAN, x, y, gm, MapLabel.DUNGEON);
			if (!gm.getJustKilled()
					.contains(String.valueOf(EntityType.OLD_MAN) + String.valueOf(x) + String.valueOf(y))) {
				addEntity(entity);
				gm.notifyNewEntity(entity);
			}
		}
		if (num == 93) {
			EntityModel entity = new NpcModel(EntityType.ZELDA, x, y, gm, MapLabel.BOSSBATTLEMAP);
			if (!gm.getJustKilled()
					.contains(String.valueOf(EntityType.ZELDA) + String.valueOf(x) + String.valueOf(y))) {
				addEntity(entity);
				gm.notifyNewEntity(entity);
			}
		}
		if (num == 90) {
			EntityModel entity = new NpcModel(EntityType.ASGORE, x, y, gm, MapLabel.TREASUREMAP);
			if (!gm.getJustKilled()
					.contains(String.valueOf(EntityType.ASGORE) + String.valueOf(x) + String.valueOf(y))) {
				addEntity(entity);
				gm.notifyNewEntity(entity);
			}
		} else if (num == 9) {
			if (!gm.getJustCollected()
					.contains(String.valueOf(ItemType.SWORD) + String.valueOf(x) + String.valueOf(y))) {
				addItem(new Item(ItemType.SWORD, x, y));
			}

		} else if (num == 95) {

			addItem(new Item(ItemType.HEART2, x, y));
		}

		else if (num == 11) {
			if (!gm.getJustCollected().contains(String.valueOf(ItemType.BOW) + String.valueOf(x) + String.valueOf(y))) {
				addItem(new Item(ItemType.BOW, x, y));
			}

		} else if (num == 12) {
			if (!gm.getJustCollected()
					.contains(String.valueOf(ItemType.BOOMERANG) + String.valueOf(x) + String.valueOf(y))) {
				addItem(new Item(ItemType.BOOMERANG, x, y));
			}

		} else if (num == 13) {

			addItem(new Item(ItemType.POTION, x, y));
		}

		else if (num == 91) {
			EntityModel entity = new GanonModel(EntityType.GANON, x, y, gm, MapLabel.BOSSBATTLEMAP, 1);

			addEntity(entity);
			gm.notifyNewEntity(entity);
		}

		else if (num == 94) {
			addItem(new Item(ItemType.TRIFORCE, x, y));
		}

		else if (num == 85) {
			if (!gm.getJustCollected().contains(String.valueOf(ItemType.KEY) + String.valueOf(x) + String.valueOf(y))) {
				addItem(new Item(ItemType.KEY, x, y));
			}

		} else if (num == 92) {
			addItem(new Item(ItemType.PLATFORM, x, y));
		}

		else if (num == 88) {
			if (!gm.getJustCollected()
					.contains(String.valueOf(ItemType.RUPEE) + String.valueOf(x) + String.valueOf(y))) {
				addItem(new Item(ItemType.RUPEE, x, y));
			}

		} else if (num == 14) {

			addItem(new Item(ItemType.ARROW, x, y));
		}

		else if (num == 10) {
			EntityModel entity = new OctorokModel(EntityType.MOB1, x, y, gm, MapLabel.OVERWORLD, 1);
			if (!gm.getJustKilled().contains(String.valueOf(EntityType.MOB1) + String.valueOf(x) + String.valueOf(y))) {

				addEntity(entity);
				gm.notifyNewEntity(entity);
			}

		}

		else if (num == 123) {
			EntityModel entity = new OctorokModel(EntityType.MOB1, x, y, gm, MapLabel.OVERWORLD, 2);
			if (!gm.getJustKilled().contains(String.valueOf(EntityType.MOB1) + String.valueOf(x) + String.valueOf(y))) {

				addEntity(entity);
				gm.notifyNewEntity(entity);
			}

		}

		else if (num == 16) {
			EntityModel entity = new MobModel(EntityType.MOB2, x, y, gm, MapLabel.OVERWORLD);
			if (!gm.getJustKilled().contains(String.valueOf(EntityType.MOB2) + String.valueOf(x) + String.valueOf(y))) {

				addEntity(entity);
				gm.notifyNewEntity(entity);
			}

		} else if (num == 17) {

			EntityModel entity = new NpcModel(EntityType.FIRE, x, y, gm, MapLabel.DUNGEON);
			if (!gm.getJustKilled().contains(String.valueOf(EntityType.FIRE) + String.valueOf(x) + String.valueOf(y))) {

				addEntity(entity);
				gm.notifyNewEntity(entity);
			}
		} else if (num == 18) {

			EntityModel entity = new NpcModel(EntityType.MERCHANT, x, y, gm, MapLabel.SHOPMAP);
			if (!gm.getJustKilled()
					.contains(String.valueOf(EntityType.MERCHANT) + String.valueOf(x) + String.valueOf(y))) {

				addEntity(entity);
				gm.notifyNewEntity(entity);
			}
		}

	}
	/**
	 * Legge il file di testo della mappa dal percorso configurato, ignorando
	 * righe vuote e commenti, e popola la struttura dati dei tile.
	 */
	public void loadMap() {

		ArrayList map1 = new ArrayList<>();

		try (InputStream is = getClass().getResourceAsStream(path);
				BufferedReader br = new BufferedReader(new InputStreamReader(is))) {

			String line;
			while ((line = br.readLine()) != null) {
				line = line.trim();

				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}

				String[] map = line.split("\\s+");
				ArrayList<Integer> riga = new ArrayList<>();

				for (int y = 0; y < map.length; y++) {

					if (map[y].equals("|"))
						continue;
					// Ogni numero del file è insieme tile della griglia
					// e possibile punto di spawn di entità o oggetti.
					checkSpawn(Integer.valueOf(map[y]), y, map1.size());

					riga.add(Integer.valueOf(map[y]));
				}
				map1.add(riga);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		this.map = map1;

	}

	/**
	 * Restituisce la lista degli oggetti attualmente presenti nella mappa
	 *
	 * @return la lista degli oggetti sulla mappa
	 */

	public List<Item> getItems() {
		return items;
	}
	/**
	 * Imposta la lista degli oggetti presenti nella mappa
	 *
	 * @param items la nuova lista di oggetti della mappa
	 */

	public void setItems(List<Item> items) {
		this.items = items;
	}
	/** Gestisce il timer di cooldown della traccia audio e notifica al modello
	 * l'etichetta della mappa attiva per l'aggiornamento musicale.
	 */
	public void checkMusic() {
		if (musicCoolDown > 0) {

			musicCoolDown--;

		} else {
			musicCoolDown = 120;
		}
		gm.notifyMap(label);
	}
	/**
	 * Restituisce la lista delle entità attualmente presenti nella mappa
	 *
	 * @return la lista delle entità sulla mappa
	 */
	public List<EntityModel> getEntities() {
		return entities;
	}
	/** Imposta la lista delle entità presenti nella mappa.
	 *
	 * @param entities la nuova lista di entità della mappa
	 */

	public void setEntities(List<EntityModel> entities) {
		this.entities = entities;
	}
	/**
	 * Restituisce l'etichetta identificativa della mappa
	 *
	 * @return l'etichetta {@link MapLabel} della mappa
	 */
	public MapLabel getLabel() {
		return label;
	}
	/**
	 * Imposta l'etichetta identificativa della mappa
	 *
	 * @param label la nuova etichetta {@link MapLabel} da assegnare
	 */
	public void setLabel(MapLabel label) {
		this.label = label;
	}

}
