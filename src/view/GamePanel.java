package view;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Observable;
import java.util.ArrayList;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.util.List;

import model.EntityModel;
import model.EntityType;
import model.GameEvent;
import model.GameModel;
import model.GameState;
import model.Item;
import model.ItemType;
import model.MapLabel;
import model.MobModel;
import model.NpcModel;
import model.PlayerModel;
import model.Projectile;
import model.TileManagerModel;

/**
 * Pannello grafico principale del gioco che estende {@link JPanel} e implementa
 * il pattern {@link java.util.Observer}: si occupa del rendering completo della
 * scena tramite Swing, sincronizza dinamicamente le viste di nemici, NPC e
 * proiettili con lo stato del {@link GameModel}, gestisce lo scaling della
 * finestra e coordina il disegno di mappa, entità, oggetti, HUD e schermate
 * sovrapposte (pausa, game over e dialoghi).
 *
 * @author Valerio Ciucci
 */
@SuppressWarnings("deprecation")
public class GamePanel extends JPanel implements java.util.Observer {
	private GameModel model;
	private TileManager tilem;
	PlayerView playerView;
	GuideView GuideView;

	private List<EntityView> entityList;
	private List<ProjectileView> projectileList;

	PauseView pause;
	Hud hud;
	ItemView item;
	GameoverView gameover;


	public TitlePanel titlePanel;


	public int gamestate = 0;

	/**
	 * Costruttore del pannello di gioco: inizializza tutte le sottoviste grafiche
	 * (mappa, giocatore, HUD, pausa, game over, guida e schermata del titolo),
	 * le liste delle viste per nemici e proiettili e configura le dimensioni,
	 * il doppio buffering e la focalizzabilità del componente Swing.
	 *
	 * @param model il modello principale del gioco ({@link GameModel})
	 */
	public GamePanel(GameModel model) {

		GuideView = new GuideView(model);

		gameover = new GameoverView(model);

		hud = new Hud(model);
		this.model = model;
		this.tilem = new TileManager(this.model);
		this.titlePanel = new TitlePanel(this.model);
		this.playerView = new PlayerView(model.getPlayerM());

		pause = new PauseView(model);
		entityList = new ArrayList<>();
		projectileList = new ArrayList<>();
		this.setPreferredSize(new Dimension(model.screenWidth, model.screenHeight));
		this.setBackground(Color.black);
		this.setDoubleBuffered(true);
		this.setFocusable(true);

	}

	/**
	 * Riceve gli aggiornamenti dal modello osservato ({@link Observable}): aggiorna
	 * gli sprite del giocatore al cambio di selezione nell'inventario, istanzia
	 * le rispettive view quando vengono generati nuovi {@link MobModel},
	 * {@link NpcModel} o {@link Projectile} e richiede il ridisegno del pannello.
	 *
	 * @param o   l'oggetto osservabile che ha inviato la notifica
	 * @param arg il dato o l'istanza di entità notificata dal modello
	 */
	@Override
	public void update(Observable o, Object arg) {

		if (arg instanceof Integer) {
			playerView.loadImages();
		}

		// Observer: a ogni nuova entita' del model corrisponde una nuova view da disegnare.
		if (arg instanceof MobModel) {

			MobModel entity = (MobModel) arg;

			entityList.add(new MobView(entity));

		}
		if (arg instanceof NpcModel) {

			NpcModel entity = (NpcModel) arg;

			entityList.add(new NpcView(entity));

		}
		if (arg instanceof Projectile) {
			Projectile projectile = (Projectile) arg;

			projectileList.add(new ProjectileView(projectile));
		}

		repaint();

	}



	/**
	 * Restituisce la vista grafica associata al personaggio giocabile.
	 *
	 * @return l'istanza di {@link PlayerView}
	 */
	public PlayerView getPlayerView() {
		return playerView;
	}

	/**
	 * Avanza il ciclo dei fotogrammi dell'animazione del giocatore.
	 */
	public void updatePlayerAnimations() {
		playerView.drawAnimation();

	}

	/**
	 * Restituisce la vista responsabile della visualizzazione di guide e dialoghi.
	 *
	 * @return l'istanza di {@link GuideView}
	 */
	public GuideView getGuideView() {
		return GuideView;
	}


	/**
	 * Esegue il rendering completo del frame corrente: sincronizza le liste delle
	 * viste con le entità attive nella mappa,  disegna in ordine i tile, i nemici e gli NPC
	 * visibili, i proiettili, gli oggetti sulla mappa, il giocatore, l'HUD e le
	 * eventuali schermate sovrapposte legate allo stato corrente ({@code PAUSE},
	 * {@code GAME_OVER} o {@code GUIDE}).
	 *
	 * @param g il contesto grafico {@link Graphics} fornito da Swing
	 */
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		// Sincronizzazione view/model: rimuove le view di entita' e proiettili non piu' in mappa.
		entityList.removeIf(view -> !(model.getMapEntities().contains(view.getEntityModel())));
		projectileList.removeIf(view -> !(model.getMapEntities().contains(view.getProjectile())));
		for (EntityModel entity : model.getMapEntities()) {
			if (entity instanceof MobModel mob) {
				// Con uno stream verifica se il mob ha gia' una view, altrimenti la crea.
				boolean flag = entityList.stream().anyMatch(view -> view.getEntityModel() == mob);
				if (!flag) {
					entityList.add(new MobView(mob));
				}
			}
		}

		// Scala il rendering logico alla dimensione reale della finestra Swing.
		double scaleX = (double) getWidth() / model.screenWidth;
		double scaleY = (double) getHeight() / model.screenHeight;
		g2.scale(scaleX, scaleY);

		// Ordine di disegno: tile, entita', proiettili, oggetti, giocatore, HUD e overlay.
		tilem.draw(g2);
		if (model.getMapEntities().size() > 0) {
			for (EntityView entityview : entityList) {
				if (entityview.getEntityModel().isVisible())
					entityview.draw(g2, entityview.getEntityModel(), model.getCameraManager().getCameraX(),
							model.getCameraManager().getCameraY());

			

			}

		}

		for (ProjectileView projectileView : projectileList) {

			
			projectileView.draw(g2, projectileView.getProjectile(), model.getCameraManager().getCameraX(),
					model.getCameraManager().getCameraY());

		

		}
		g2.setColor(Color.white);
		g2.setFont(new Font("Monospaced", Font.BOLD, 10));

		if (model.getMapItems().size() > 0) {
			for (Item item : model.getMapItems()) {
				if (item.getType() != ItemType.PLATFORM) {
					g2.drawImage(ItemView.getImage(item.getType()),
							item.getX() - model.getCameraManager().getCameraX(),
							item.getY() - model.getCameraManager().getCameraY(), TileManagerModel.tileSize - 8,
							TileManagerModel.tileSize - 8, null);
				} else {
					g2.drawImage(ItemView.getImage(item.getType()),
							item.getX() - model.getCameraManager().getCameraX(),
							item.getY() - model.getCameraManager().getCameraY(), TileManagerModel.tileSize,
							TileManagerModel.tileSize, null);

				}
				if (item.getDesc() != null) {
					g2.drawString(item.getDesc(), item.getX() - model.getCameraManager().getCameraX(),
							item.getY() - model.getCameraManager().getCameraY() - 20);
				}

			}
		}

		playerView.draw(g2, model.getPlayerM(), model.getCameraManager().getCameraX(),
				model.getCameraManager().getCameraY());

		hud.draw(g2);

		if (model.getGameState() == GameState.PAUSE) {
			pause.draw(g2);

		}

		if (model.getGameState() == GameState.GAME_OVER) {
			gameover.draw(g2);

		}
		if (model.getGameState() == GameState.GUIDE) {
			GuideView.draw(g2);
			if (model.getPlayerM().isTriforce()) {
				for (EntityView entityview : entityList) {
					if (entityview.getEntityModel() instanceof NpcModel) {
						NpcModel npc = (NpcModel) entityview.getEntityModel();
						npc.setDialogue(null);

					}
					if (entityview.getEntityModel().isVisible())
						entityview.drawSprite(g2, model.getCameraManager().getCameraX(),
								model.getCameraManager().getCameraY(), "DOWN", 1);

				}
			}

			playerView.draw(g2, model.getPlayerM(), model.getCameraManager().getCameraX(),
					model.getCameraManager().getCameraY());

		}

	

		g2.dispose();

	}


}