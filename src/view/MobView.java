package view;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import model.EntityModel;
import model.EntityType;
import model.MobModel;

/**
 * Rappresenta la view grafica dei nemici e delle entità non giocanti di tipo
 * mob estendendo {@link EntityView}: carica e ritaglia i fogli sprite specifici
 * per ciascuna tipologia ({@link EntityType}), applicando le necessarie
 * trasformazioni direzionali e impostando le dimensioni di rendering (incluse
 * quelle maggiorate per il boss {@code GANON})
 *
 * @author Valerio Ciucci
 */
public class MobView extends EntityView {

	EntityType type;

	BufferedImage image;

	/**
	 * Costruttore della vista del mob: associa la vista al modello {@link MobModel},
	 * ne memorizza la tipologia e carica in memoria i relativi fotogrammi di animazione
	 *
	 * @param mm il modello del nemico da rappresentare graficamente
	 */
	public MobView(MobModel mm) {
		super(mm);

		type = mm.getType();
		loadSprites();

	}

	/**
	 * Carica lo spritesheet corrispondente alla tipologia dell'entità ({@code OLD_MAN},
	 * {@code MOB1}, {@code MOB2} o {@code GANON}), ritaglia i singoli fotogrammi tramite
	 * {@link ImageTools} applicando eventuali ribaltamenti o rotazioni per ottenere le
	 * quattro direzioni e aggiorna la mappa {@code spriteMap} e la dimensione dell'animazione.
	 */
	public void loadSprites() {
		switch (type) {

		case OLD_MAN:
			image = ImageTools.loadImg("/mob/OLD_MAN.png");
			spriteMap.put("DOWN", new BufferedImage[] { ImageTools.cutImage(image, 0, 0) });
			spriteSize = spriteMap.get("DOWN").length;
			break;
		// MOB1: destra, alto e basso derivano da ribaltamenti/rotazioni dello sprite base.
		case MOB1:
			image = ImageTools.loadImg("/mob/mob1.png");
			spriteMap.put("LEFT",
					new BufferedImage[] { ImageTools.cutImage(image, 1, 0), ImageTools.cutImage(image, 0, 0) });
			spriteMap.put("RIGHT", new BufferedImage[] { ImageTools.flipHorizontal(ImageTools.cutImage(image, 1, 0)),
					ImageTools.flipHorizontal(ImageTools.cutImage(image, 0, 0)) });
			spriteMap.put("UP", new BufferedImage[] { ImageTools.rotate90degrees(ImageTools.cutImage(image, 1, 0)),
					ImageTools.rotate90degrees(ImageTools.cutImage(image, 0, 0)) });
			spriteMap.put("DOWN",
					new BufferedImage[] { ImageTools.flipVertical(ImageTools.rotate90degrees(ImageTools.cutImage(image, 1, 0))),
							ImageTools.flipVertical(ImageTools.rotate90degrees(ImageTools.cutImage(image, 0, 0))) });
			spriteSize = spriteMap.get("DOWN").length;

			break;
		case MOB2:
			image = ImageTools.loadImg("/mob/mob2.png");
			spriteMap.put("LEFT",
					new BufferedImage[] { ImageTools.cutImage(image, 1, 0), ImageTools.cutImage(image, 0, 0) });
			spriteMap.put("RIGHT",
					new BufferedImage[] { ImageTools.cutImage(image, 1, 0), ImageTools.cutImage(image, 0, 0) });
			spriteMap.put("UP",
					new BufferedImage[] { ImageTools.cutImage(image, 1, 0), ImageTools.cutImage(image, 0, 0) });
			spriteMap.put("DOWN",
					new BufferedImage[] { ImageTools.cutImage(image, 1, 0), ImageTools.cutImage(image, 0, 0) });
			spriteSize = spriteMap.get("DOWN").length;

			break;
		case GANON:
			image = ImageTools.loadImg("/mob/Ganon.png");

			spriteMap.put("DOWN",
					new BufferedImage[] { ImageTools.customCutImage(image, 0, 0, 64),
							ImageTools.customCutImage(image, 1, 0, 64), ImageTools.customCutImage(image, 2, 0, 64),
							ImageTools.customCutImage(image, 3, 0, 64), ImageTools.customCutImage(image, 4, 0, 64) });
			spriteSize = spriteMap.get("DOWN").length;
			dimX = 82;
			dimY = 82;
		}

	}



}