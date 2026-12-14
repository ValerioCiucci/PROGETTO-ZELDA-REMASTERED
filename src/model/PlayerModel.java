package model;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Modello del personaggio giocabile (Link): gestisce inventario, risorse
 * (rupie, frecce, pozioni, chiave, Triforza), attacchi, danni e stato
 * del giocatore ad ogni frame.
 *
 * @author Valerio Ciucci
 */
public class PlayerModel extends EntityModel {

	private int arrows = 0;
	protected int rupees = 0;
	private int potions = 0;
	protected int score = 0;
	List<Item> inventory;
	private int selectedIndex = 0;
	private boolean playerEvent = false;
	boolean triforce = false;
	private int AttackCoolDown = 0;

	private int throwCoolDown = 0;
	int AnimationCoolDown = 0;
	private boolean key = false;

	/**
	 * Inizializza Link con posizione di partenza, hitbox, inventario, vita e velocità.
	 *
	 * @param gm modello principale del gioco
	 */
	public PlayerModel(GameModel gm) {
		super(EntityType.PLAYER, 300, 700, gm);

		solidArea = new Rectangle(12, 16, 24, 28);
		inventory = new ArrayList<>();
		c = new CollisionChecker(gm);

		fullHealth = 3;
		currentHealth = 3;
		speed = 8;
		direction = "down";
	}

	/**
	 * Controlla se il giocatore ha preso la Triforza.
	 *
	 * @return true se la Triforza è stata raccolta, false altrimenti
	 */
	public boolean isTriforce() {
		return triforce;
	}

	/**
	 * Imposta il numero di frecce.
	 *
	 * @param arrows quantità di frecce
	 */
	public void setArrows(int arrows) {
		this.arrows = arrows;
	}

	/**
	 * Imposta il numero di pozioni.
	 *
	 * @param potions quantità di pozioni
	 */
	public void setPotions(int potions) {
		this.potions = potions;
	}

	/**
	 * Ritorna la lista degli oggetti nell'inventario.
	 *
	 * @return lista degli oggetti
	 */
	public List<Item> getInventory() {
		return inventory;
	}

	/**
	 * Svuota l'inventario.
	 */
	public void clearInventory() {
		inventory.clear();
	}

	/**
	 * Aggiunge un oggetto all'inventario e avvia l'evento di raccolta.
	 *
	 * @param item oggetto raccolto
	 */
	public void collectItem(Item item) {
		inventory.add(item);
		gm.startEvent(GameEvent.ITEM_FOUND);
	}

	/**
	 * Aggiunge un oggetto all'inventario senza animazioni (usato nel caricamento).
	 *
	 * @param item oggetto da aggiungere
	 */
	public void addInventory(Item item) {
		inventory.add(item);
	}

	/**
	 * Ritorna il numero di pozioni.
	 *
	 * @return quantità di pozioni
	 */
	public int getPotions() {
		return potions;
	}

	/**
	 * Ritorna il numero di rupie.
	 *
	 * @return quantità di rupie
	 */
	public int getRupees() {
		return rupees;
	}

	/**
	 * Ritorna il punteggio attuale.
	 *
	 * @return punteggio della partita
	 */
	public int getScore() {
		return score;
	}
	/**Imposta lo score del player.
	 * 
	 * @param s score da impostare
	 */
	public void setScore(int s) {
		score=s;
	}

	/**
	 * Ritorna l'indice dello slot selezionato nell'inventario.
	 *
	 * @return indice selezionato
	 */
	public int getSelectedIndex() {
		return selectedIndex;
	}

	/**
	 * Cambia lo slot selezionato nell'inventario e aggiorna la view.
	 *
	 * @param selectedIndex nuovo indice da selezionare
	 */
	public void setSelectedIndex(int selectedIndex) {
		if (this.selectedIndex != selectedIndex) {
			this.selectedIndex = selectedIndex;
			gm.notifyIndex();
		}
	}

	/**
	 * Esegue l'attacco in base all'oggetto equipaggiato (spada, arco o boomerang).
	 */
	public void attack() {
		// Agisce solo l'oggetto nello slot selezionato dell'inventario.
		if (getInventory().size() > getSelectedIndex()
				&& (getInventory().get(getSelectedIndex()).getType() == ItemType.SWORD && getInventory().size() > 0
						&& getAttack() && !getUp() && !getLeft() && !getRight() && !getDown())) {
			gm.startEvent(GameEvent.SWORD_SLASH);

			Rectangle attackArea = new Rectangle();
			switch (direction) {
			case "up":
				attackArea.width = 36;
				attackArea.height = 64;
				attackArea.x = x + 6;
				attackArea.y = y - 26;
				break;
			case "down":
				attackArea.width = 36;
				attackArea.height = 60;
				attackArea.x = x + 6;
				attackArea.y = y + 42;
				break;
			case "right":
				attackArea.width = 56;
				attackArea.height = 44;
				attackArea.x = x + 28;
				attackArea.y = y + 14;
				break;
			case "left":
				attackArea.width = 56;
				attackArea.height = 44;
				attackArea.x = x - 36;
				attackArea.y = y + 14;
				break;
			}

			c.checkSwordAttack(attackArea);

		} else if (getInventory().size() > getSelectedIndex()
				&& (getInventory().get(getSelectedIndex()).getType() == ItemType.BOW && getInventory().size() > 0
						&& getAttack() && !getUp() && !getLeft() && !getRight() && !getDown() && arrows > 0)) {

			gm.startEvent(GameEvent.BOW);

		} else if (getInventory().size() > getSelectedIndex()
				&& (getInventory().get(getSelectedIndex()).getType() == ItemType.BOOMERANG && getAttack() && !getUp()
						&& !getLeft() && !getRight() && !getDown())) {

			gm.startEvent(GameEvent.BOOMERANG);
		}
	}

	/**
	 * Applica il danno al giocatore e, se la vita finisce, salva il record e attiva il Game Over.
	 *
	 * @param amount danno subito
	 */
	@Override
	public void takeDamage(float amount) {
		if (amount > 0 && coolDown <= 0) {
			super.takeDamage(amount);
			gm.startEvent(GameEvent.LINK_DAMAGED);

			if (!isAlive()) {
				gm.startEvent(GameEvent.LINK_DIE);
				gm.resetSelectedIndex();
				gm.getProfile().incrementGamesLose();
				if (score > gm.getProfile().getHighestScore()) {
					gm.getProfile().setScore(score);
				}

				SaveManager.saveProfile(gm.getProfile());
				gm.changeGameState(GameState.GAME_OVER);
			}
		}
	}

	/**
	 * Ritorna il numero di frecce.
	 *
	 * @return quantità di frecce
	 */
	public int getArrows() {
		return arrows;
	}

	/**
	 * Ritorna il cooldown rimasto prima del prossimo attacco.
	 *
	 * @return frame rimanenti
	 */
	public int getCoolDown() {
		return AttackCoolDown;
	}

	/**
	 * Aggiorna il giocatore ad ogni frame: raccolta e acquisto oggetti,
	 * attacchi, proiettili, movimento e animazioni.
	 */
	@Override
	public void update() {
		if (!playerEvent) {
			Item item = c.checkItem(this);
			// Raccolta e acquisto condividono il contatto con l'item:
			// prezzo ed effetti dipendono dal suo tipo.
			if (item != null) {
				if (item.getType() == ItemType.SWORD) {
					inventory.add(item);
					gm.startEvent(GameEvent.ITEM_FOUND);
					gm.addJustCollected(String.valueOf(item.getType()) + String.valueOf(item.getX())
							+ String.valueOf(item.getY()));

					gm.getMapItems().remove(item);
					if (gm.getProfile().getGamesPlayed() < 2) {
						gm.changeGameState(GameState.GUIDE);
						gm.startEvent(GameEvent.SWORD_FOUND);
					}
				} else if (item.getType() == ItemType.BOW && rupees >= 12) {
					inventory.add(item);
					gm.startEvent(GameEvent.ITEM_FOUND);
					gm.addJustCollected(String.valueOf(item.getType()) + String.valueOf(item.getX())
							+ String.valueOf(item.getY()));

					gm.getMapItems().remove(item);
					rupees -= 12;

				} else if (item.getType() == ItemType.BOOMERANG && rupees >= 8) {
					inventory.add(item);
					gm.startEvent(GameEvent.ITEM_FOUND);
					gm.addJustCollected(String.valueOf(item.getType()) + String.valueOf(item.getX())
							+ String.valueOf(item.getY()));

					gm.getMapItems().remove(item);
					rupees -= 8;

				} else if (item.getType() == ItemType.HEART2 && rupees >= 12) {
					if (fullHealth == 3) {
						inventory.add(item);
						gm.startEvent(GameEvent.ITEM_FOUND);

						fullHealth += 1;
						currentHealth = fullHealth;
						AnimationCoolDown = 40;
						rupees -= 12;

					} else if (AnimationCoolDown <= -10) {
						fullHealth += 1;
						currentHealth = fullHealth;

						gm.startEvent(GameEvent.RUPEE_FOUND);

						AnimationCoolDown = 20;
						rupees -= 12;
					}

				} else if (item.getType() == ItemType.POTION && rupees >= 2) {
					if (potions == 0) {
						inventory.add(item);
						gm.startEvent(GameEvent.ITEM_FOUND);
						potions++;
						AnimationCoolDown = 40;
						
						rupees -= 2;
					} else if (AnimationCoolDown <= -10) {
						
						potions++;
						gm.startEvent(GameEvent.RUPEE_FOUND);

						AnimationCoolDown = 20;
						rupees -= 2;
					}

				} else if (item.getType() == ItemType.RUPEE) {
					rupees += 2;
					gm.addJustCollected(String.valueOf(item.getType()) + String.valueOf(item.getX())
							+ String.valueOf(item.getY()));

					gm.startEvent(GameEvent.RUPEE_FOUND);
					gm.getMapItems().remove(item);
				} else if (item.getType() == ItemType.PLATFORM) {
					gm.startEvent(GameEvent.PRESSURE_PLATE);
					gm.getMapItems().remove(item);
					if (gm.getMapItems().size() < 2) {
						gm.startEvent(GameEvent.SECRET_FOUND);
						gm.getTileManager().replaceTile(24, 125, 7);
					}

				} else if (item.getType() == ItemType.KEY) {
					inventory.add(item);
					gm.addJustCollected(String.valueOf(item.getType()) + String.valueOf(item.getX())
							+ String.valueOf(item.getY()));

					setKey(true);
					gm.startEvent(GameEvent.ITEM_FOUND);

					gm.getMapItems().remove(item);
				} else if (item.getType() == ItemType.TRIFORCE) {
					inventory.add(item);
					triforce = true;
					gm.getTileManager().replaceTile(21, 7,125);
					gm.startEvent(GameEvent.ITEM_FOUND);

					gm.getMapItems().remove(item);
				} else if (item.getType() == ItemType.ARROW && AnimationCoolDown <= -10 && rupees >= 1) {
					arrows++;

					gm.startEvent(GameEvent.RUPEE_FOUND);
					AnimationCoolDown = 20;
					rupees--;
				} else if (item.getType() == ItemType.HEART) {
					if (currentHealth <= fullHealth - 1) {
						currentHealth++;
					} else if (currentHealth <= fullHealth - 0.5) {
						currentHealth += 0.5;
					}
					gm.startEvent(GameEvent.GET_HEART);

					gm.getMapItems().remove(item);
				}
			}

			AnimationCoolDown--;
			if (AttackCoolDown <= 0) {
				attack();
				AttackCoolDown = 8;
			}
			AttackCoolDown--;

			if (throwCoolDown <= 0) {
				if (getInventory().size() > selectedIndex) {
					if (getInventory().get(selectedIndex).getType() == ItemType.SWORD
							&& (currentHealth == fullHealth && attack) && !getRight() && !getUp() && !getDown()
							&& !getLeft()) {
						throwProjectile(EntityType.SWORD, 1);
						throwCoolDown = 50;
					} else if (getInventory().get(selectedIndex).getType() == ItemType.BOW && (attack) && !getRight()
							&& !getUp() && !getDown() && !getLeft()) {
						if (arrows > 0) {
							throwProjectile(EntityType.ARROW, 3);
							arrows--;
						}
						throwCoolDown = 20;
					} else if (getInventory().get(selectedIndex).getType() == ItemType.BOOMERANG && (attack)
							&& !getRight() && !getUp() && !getDown() && !getLeft()) {
						throwProjectile(EntityType.BOOMERANG, 2);
						throwCoolDown = 50;
					} else if (getInventory().get(selectedIndex).getType() == ItemType.POTION && (attack) && !getRight()
							&& !getUp() && !getDown() && !getLeft()) {
						potions--;
						if (potions < 0) {
							potions = 0;
						}
						if (potions == 0)
							getInventory().remove(getInventory().get(selectedIndex));
						currentHealth = fullHealth;
						gm.startEvent(GameEvent.GET_HEART);

						throwCoolDown = 50;
					}
				}
			}
			throwCoolDown--;

			super.update();

		} else {
			if (AnimationCoolDown <= 0) {
				playerEvent = false;

				// Stream: a fine evento chiave, cuore extra e Triforza escono
				// dall'inventario selezionabile; il loro effetto resta come stato.
				inventory = inventory.stream().filter(item -> item.getType() != ItemType.KEY
						&& item.getType() != ItemType.HEART2 && item.getType() != ItemType.TRIFORCE)
						.collect(Collectors.toList());
			}

			AnimationCoolDown--;
		}
	}

	/**
	 * Controlla se il giocatore è bloccato in un'animazione o evento speciale.
	 *
	 * @return true se c'è un evento attivo, false altrimenti
	 */
	public boolean isPlayerEvent() {
		return playerEvent;
	}

	/**
	 * Attiva o disattiva un evento bloccante per il giocatore.
	 *
	 * @param playerEvent true per bloccare il giocatore, false per sbloccarlo
	 * @param duration    durata in frame
	 */
	public void setPlayerEvent(boolean playerEvent, int duration) {
		AnimationCoolDown = duration;
		this.playerEvent = playerEvent;
	}

	/**
	 * Imposta la direzione in cui guarda il giocatore.
	 *
	 * @param d nuova direzione
	 */
	public void setDirection(String d) {
		direction = d;
	}

	/**
	 * Controlla se il giocatore ha la chiave del dungeon.
	 *
	 * @return true se possiede la chiave, false altrimenti
	 */
	public boolean isKey() {
		return key;
	}

	/**
	 * Imposta il possesso della chiave.
	 *
	 * @param key true se ha la chiave, false altrimenti
	 */
	public void setKey(boolean key) {
		this.key = key;
	}

	/**
	 * Imposta il possesso della Triforza.
	 *
	 * @param t true se ha la Triforza, false altrimenti
	 */
	public void setTriforce(boolean t) {
		triforce = t;
	}

	/**
	 * Imposta il numero di rupie.
	 *
	 * @param r quantità di rupie
	 */
	public void setRupees(int r) {
		rupees = r;
	}
}