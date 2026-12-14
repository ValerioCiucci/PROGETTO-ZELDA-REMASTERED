package view;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Observable;
import java.util.Observer;

import model.EntityModel;
import model.GameEvent;
import model.GameState;
import model.ItemType;
import model.PlayerModel;
import model.TileManagerModel;

/**
 * Rappresenta la view grafica del personaggio (Link) estendendo
 * {@link EntityView} e implementando il pattern {@link Observer}: carica e
 * aggiorna i frame dal foglio sprite in base all'arma selezionata
 * nell'inventario, gestisce le animazioni speciali legate agli eventi di gioco
 * (raccolta oggetti e danni subiti), renderizza gli attacchi direzionali con
 * spada e arco e coordina il disegno standard del personaggio
 *
 * @author Valerio Ciucci
 */
public class PlayerView extends EntityView implements Observer {
	int x = 0;
	int y = 0;
	boolean animation = false;
	GameEvent playerAnimation = null;
	int animationCoolDown = 0;
	private int inventoryIndex = 0;
	PlayerModel player;

	private BufferedImage sheet = ImageTools.loadImg("/player/Link.png");
	private BufferedImage AnimationSheet = ImageTools.loadImg("/player/link_animations.png");

	/**
	 * Costruttore della vista del giocatore: associa la vista al modello
	 * {@link PlayerModel}, imposta le coordinate visive iniziali e la dimensione
	 * del ciclo di animazione e precarica gli sprite direzionali del personaggio.
	 *
	 * @param player il modello del personaggio giocabile ({@link PlayerModel})
	 */
	public PlayerView(PlayerModel player) {
		super(player);
		this.player = player;
		visualX = 300;
		visualY = 700;
		spriteSize = 4;

		loadImages();
	}

	/**
	 * Verifica se lo slot attualmente selezionato nell'inventario del giocatore
	 * contiene un'arma equipaggiabile ({@code SWORD}, {@code BOW} o
	 * {@code BOOMERANG}).
	 *
	 * @return {@code true} se è selezionata un'arma utilizzabile in attacco,
	 *         {@code false} altrimenti
	 */
	private boolean hasWeaponSelected() {
		if (player.getInventory().size() <= player.getSelectedIndex()) {
			return false;
		}
		ItemType type = player.getInventory().get(player.getSelectedIndex()).getType();
		return type == ItemType.SWORD || type == ItemType.BOW || type == ItemType.BOOMERANG;
	}

	/**
	 * Carica e ritaglia dallo spritesheet {@code /player/Link.png} i fotogrammi di
	 * movimento e attacco per tutte e quattro le direzioni ({@code UP},
	 * {@code DOWN}, {@code RIGHT} e {@code LEFT}), selezionando la posa d'attacco
	 * solo se il giocatore ha un'arma equipaggiata.
	 */
	public void loadImages() {
		boolean canAttack = hasWeaponSelected();

		spriteMap.put("UP",
				new BufferedImage[] { ImageTools.cutImage(sheet, 0, 1), ImageTools.cutImage(sheet, 1, 1),
						ImageTools.cutImage(sheet, 3, 1), ImageTools.cutImage(sheet, 4, 1),
						canAttack ? ImageTools.cutImage(sheet, 6, 5) : ImageTools.cutImage(sheet, 2, 1),
						ImageTools.cutImage(sheet, 2, 1) });

		spriteMap.put("DOWN",
				new BufferedImage[] { ImageTools.cutImage(sheet, 0, 3), ImageTools.cutImage(sheet, 1, 3),
						ImageTools.cutImage(sheet, 3, 3), ImageTools.cutImage(sheet, 4, 3),
						canAttack ? ImageTools.cutImage(sheet, 5, 5) : ImageTools.cutImage(sheet, 2, 3),
						ImageTools.cutImage(sheet, 2, 3) });

		spriteMap.put("RIGHT",
				new BufferedImage[] { ImageTools.cutImage(sheet, 0, 0), ImageTools.cutImage(sheet, 1, 0),
						ImageTools.cutImage(sheet, 3, 0), ImageTools.cutImage(sheet, 4, 0),
						canAttack ? ImageTools.cutImage(sheet, 2, 6) : ImageTools.cutImage(sheet, 2, 0),
						ImageTools.cutImage(sheet, 2, 0) });

		// La direzione sinistra si ottiene specchiando gli sprite di destra.
		spriteMap.put("LEFT",
				new BufferedImage[] { ImageTools.flipHorizontal(ImageTools.cutImage(sheet, 0, 0)),
						ImageTools.flipHorizontal(ImageTools.cutImage(sheet, 1, 0)),
						ImageTools.flipHorizontal(ImageTools.cutImage(sheet, 3, 0)),
						ImageTools.flipHorizontal(ImageTools.cutImage(sheet, 4, 0)),
						canAttack ? ImageTools.flipHorizontal(ImageTools.cutImage(sheet, 2, 6))
								: ImageTools.flipHorizontal(ImageTools.cutImage(sheet, 2, 0)),
						ImageTools.flipHorizontal(ImageTools.cutImage(sheet, 2, 0)) });
	}

	/**
	 * Disegna il giocatore sul contesto grafico: gestisce prioritariamente le
	 * animazioni speciali legate agli eventi ({@code ITEM_FOUND} con l'oggetto
	 * sollevato sopra la testa) e lo stato di danno ({@code gotDamaged()}),
	 * renderizza gli sprite orientati di spada e arco durante gli attacchi e delega
	 * il rendering standard alla superclasse
	 * {@link EntityView#draw(Graphics2D, EntityModel, int, int)}.
	 *
	 * @param g2      tela {@link Graphics2D} su cui effettuare il disegno
	 * @param em      il modello del giocatore ({@link PlayerModel}) da renderizzare
	 * @param cameraX l'offset orizzontale della telecamera nella mappa
	 * @param cameraY l'offset verticale della telecamera nella mappa
	 */
	public void draw(Graphics2D g2, PlayerModel em, int cameraX, int cameraY) {
		// Animazione speciale (oggetto raccolto) ha priorita' sul disegno normale.
		if (playerAnimation != null) {
			if (playerAnimation == GameEvent.ITEM_FOUND) {
				visualX = em.getX() - cameraX;
				visualY = em.getY() - cameraY;
				BufferedImage image = ImageTools.cutImage(AnimationSheet, 0, 0);
				g2.drawImage(image, visualX, visualY, TileManagerModel.tileSize, TileManagerModel.tileSize, null);
				if (!em.getInventory().isEmpty()) {
					ItemType item = em.getInventory().getLast().getType();
					BufferedImage itemImage = ItemView.getImage(item);

					g2.drawImage(itemImage, visualX - 10, visualY - 30, TileManagerModel.tileSize - 8,
							TileManagerModel.tileSize - 8, null);
				}
			}

			animationCoolDown--;
		} else if (!em.gotDamaged() && em.getInventory().size() > em.getSelectedIndex()
				&& (em.getInventory().get(em.getSelectedIndex()).getType() == ItemType.SWORD && em.getAttack()
						&& !em.getUp() && !em.getLeft() && !em.getRight() && !em.getDown() && animationCoolDown <= 0)) {
			ItemType type = em.getInventory().get(em.getSelectedIndex()).getType();
			BufferedImage img = ImageTools.rotate90degrees(ItemView.getImage(type));

			if(em.getDirection().equals("right")){
				if(!animation){
					x=em.getX()-cameraX;
					animation=true;
				}

				if(x<em.getX()-cameraX+em.solidArea.width+3){
					x+=10;
				}else{
					animation=false;
				}

				y=em.getY()-cameraY+(em.solidArea.height/2)-2;
				img=ImageTools.rotate90degrees(ItemView.getImage(type));

			}else if(em.getDirection().equals("left")){
				if(!animation){
					x=em.getX()-cameraX;
					animation=true;
				}

				if(x>em.getX()-cameraX-em.solidArea.width+6){
					x-=10;
				}else{
					animation=false;
				}

				y=em.getY()-cameraY+(em.solidArea.height/2)-2;
				img=ImageTools.flipHorizontal(ImageTools.rotate90degrees(ItemView.getImage(type)));

			}else if(em.getDirection().equals("up")){
				if(!animation){
					y=em.getY()-cameraY;
					animation=true;
				}

				if(y>em.getY()-cameraY-em.solidArea.height){
					y-=10;
				}else{
					animation=false;
				}
				img=ItemView.getImage(type);
				x=em.getX()-cameraX;
			}else if(em.getDirection().equals("down")){
				if(!animation){
					y=em.getY()-cameraY;
					animation=true;
				}

				x=em.getX()-cameraX+em.solidArea.width/2-6;

				if(y<em.getY()-cameraY+em.solidArea.height+10){
					y+=10;
				}else{
					animation=false;
				}
				img=ImageTools.flipVertical(ItemView.getImage(type));
			}

			g2.drawImage(img,x,y,TileManagerModel.tileSize-8,TileManagerModel.tileSize-8,null);

		}else if(!em.gotDamaged()&&em.getInventory().size()>em.getSelectedIndex()
				&&(em.getInventory().get(em.getSelectedIndex()).getType()==ItemType.BOW&&em.getAttack()
						&&!em.getUp()&&!em.getLeft()&&!em.getRight()&&!em.getDown()&&animationCoolDown<=0)){
			ItemType type=em.getInventory().get(em.getSelectedIndex()).getType();
			BufferedImage img=(ItemView.getImage(type));

			if(em.getDirection().equals("right")){
				x=em.getX()-cameraX+em.solidArea.width-10;
				y=em.getY()-cameraY+(em.solidArea.height/2)-5;
				img=(ItemView.getImage(type));

			}else if(em.getDirection().equals("left")){
				x=em.getX()-cameraX-15;
				y=em.getY()-cameraY+(em.solidArea.height/2)-5;
				img=ImageTools.flipHorizontal((ItemView.getImage(type)));

			}else if(em.getDirection().equals("up")){
				x=em.getX()-cameraX;
				y=em.getY()-cameraY-em.solidArea.height+20;
				img=ImageTools.flipVertical(ImageTools.rotate90degrees(ItemView.getImage(type)));

			}else if(em.getDirection().equals("down")){
				x=em.getX()-cameraX+em.solidArea.width/2-10;
				y=em.getY()-cameraY+em.solidArea.height-5;
				img=(ImageTools.rotate90degrees(ItemView.getImage(type)));
			}

			g2.drawImage(img,x,y,TileManagerModel.tileSize-8,TileManagerModel.tileSize-8,null);

		}else{
			animation=false;
		}

		// Scaduto il cooldown, si torna al rendering standard del giocatore.
		if(animationCoolDown<=0){
			playerAnimation=null;
		}

		if(playerAnimation==null){
			if(em.gotDamaged()){
				visualX=em.getX()-cameraX;
				visualY=em.getY()-cameraY;
				BufferedImage damagedImg=switch(em.getDirection()){
				case"up"->ImageTools.cutImage(AnimationSheet,2,0);
				case"left"->ImageTools.cutImage(AnimationSheet,3,0);
				case"right"->ImageTools.cutImage(AnimationSheet,0,1);
				default->ImageTools.cutImage(AnimationSheet,1,0);
				};
				g2.drawImage(ImageTools.redColor(damagedImg),visualX,visualY,dimX,dimY,null);
			}else{
				super.draw(g2,em,cameraX,cameraY);
			}
		}
	}

	/**
	 * Riceve gli aggiornamenti dal modello ({@link Observable}): ricarica gli
	 * sprite al cambio di selezione dell'inventario o all'ingresso nello stato
	 * {@code PLAYING}, azzera eventuali animazioni pendenti nella schermata di
	 * selezione profilo e avvia il timer dell'animazione speciale per l'evento
	 * {@code ITEM_FOUND}.
	 *
	 * @param o   l'oggetto osservabile che ha inviato la notifica
	 * @param arg il parametro dell'evento, dello stato o dell'indice notificato dal
	 *            modello
	 */
	@Override
	public void update(Observable o, Object arg) {
		// Observer: cambio oggetto selezionato o inizio partita ricarica gli sprite.
		if (arg instanceof Integer || arg == GameState.PLAYING) {
			loadImages();
		} else if (arg == GameState.PROFILE_SELECTION) {
			playerAnimation = null;
			animationCoolDown = 0;
		} else if (arg instanceof GameEvent event) {
			if (event == GameEvent.ITEM_FOUND) {
				playerAnimation = event;
				animationCoolDown = 40;
				loadImages();
			}
		}
	}
}