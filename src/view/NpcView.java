package view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import model.CameraManager;
import model.EntityModel;
import model.EntityType;
import model.MobModel;
import model.NpcModel;

/**
 * Rappresenta la view dei personaggi non giocanti (NPC) ed elementi
 * scenici  estendendo {@link EntityView}: carica gli sprite specifici
 * in base alla tipologia ({@link EntityType}), imposta eventuali dimensioni
 * personalizzate e gestisce il rendering dei fumetti di dialogo sopra l'entità
 *
 * @author Valerio Ciucci
 */
public class NpcView extends EntityView {

	EntityType type;

	private NpcModel npcModel;
	BufferedImage image;

	/**
	 * Costruttore della view dell'NPC: associa la view al modello {@link NpcModel},
	 * ne memorizza la tipologia e carica in memoria i relativi sprite di animazione.
	 *
	 * @param mm il modello dell'NPC da rappresentare graficamente
	 */
	public NpcView(NpcModel mm) {
		super(mm);

		npcModel = mm;
		type = mm.getType();
		loadSprites();

	}

	/**
	 * Carica lo spritesheet corrispondente alla tipologia dell'NPC ({@code OLD_MAN},
	 * {@code FIRE}, {@code MERCHANT}, {@code ASGORE} o {@code ZELDA}), ritaglia i
	 * singoli sprite tramite {@link ImageTools} popolando la mappa {@code spriteMap}
	 * 
	 */
	public void loadSprites() {
		switch (type) {

		case OLD_MAN:
			image = ImageTools.loadImg("/mob/npcs.png");
			spriteMap.put("DOWN", new BufferedImage[] { ImageTools.cutImage(image, 0, 0) });
			spriteSize = spriteMap.get("DOWN").length;
			break;
		case FIRE:

			image = ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 0, 2);
			spriteMap.put("DOWN", new BufferedImage[] { image });
			spriteSize = spriteMap.get("DOWN").length;
			break;
		case MERCHANT:
			image = ImageTools.loadImg("/mob/merchant.png");
			spriteMap.put("DOWN", new BufferedImage[] { ImageTools.cutImage(image, 0, 0) });
			spriteSize = spriteMap.get("DOWN").length;
			break;
		case ASGORE:
			image = ImageTools.loadImg("/mob/asgore_grid.png");

			spriteMap.put("DOWN",
					new BufferedImage[] { ImageTools.customCutImage(image, 0, 0, 64),
							ImageTools.customCutImage(image, 1, 0, 64), ImageTools.customCutImage(image, 2, 0, 64) });
			spriteSize = spriteMap.get("DOWN").length;
			dimX = 85;
			dimY = 100;

			break;
		case ZELDA:
			image = ImageTools.loadImg("/mob/npcs.png");

			spriteMap.put("DOWN", new BufferedImage[] { ImageTools.cutImage(image, 1, 0), ImageTools.cutImage(image, 2, 0) });
			spriteSize = spriteMap.get("DOWN").length;

			break;
		}

	}

	/**
	 * Disegna l'NPC sulla tela delegando il rendering dello sprite alla
	 * superclasse {@link EntityView#draw(Graphics2D, EntityModel, int, int)} e,
	 * se non è in corso un caricamento della telecamera e l'NPC dispone di
	 * un testo attivo, renderizza il riquadro di dialogo 
	 *
	 * @param g2      tela {@link Graphics2D} su cui effettuare il disegno
	 * @param em      il modello dell'entità da renderizzare
	 * @param cameraX l'offset orizzontale della telecamera nella mappa
	 * @param cameraY l'offset verticale della telecamera nella mappa
	 */
	@Override
	public void draw(Graphics2D g2, EntityModel em, int cameraX, int cameraY) {

		super.draw(g2, em, cameraX, cameraY);

		// Fumetto di dialogo solo fuori dai caricamenti e se c'e' un testo attivo.
		if (!CameraManager.isLoading && npcModel.getDialogue() != null) {
			g2.setColor(Color.white);

			g2.fillRoundRect(npcModel.getX() + 40, npcModel.getY() - 80, 90 + npcModel.getDialogue().length() * 5 - 20,
					50, 15, 15);
			g2.setColor(Color.black);
			g2.setFont(ImageTools.getZeldaFont(7));

			g2.drawString(npcModel.getDialogue(), npcModel.getX() + 42, npcModel.getY() - 60);
		}

	}

}