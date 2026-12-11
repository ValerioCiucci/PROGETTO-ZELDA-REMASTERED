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
import model.Projectile;

/**
 * Rappresenta la view dei proiettili di gioco estendendo {@link EntityView}:
 * carica e trasforma gli sprite specifici in base alla tipologia del proiettile
 * ({@link EntityType}), gestendo ridimensionamenti, rotazioni, ribaltamenti
 * direzionali e fotogrammi di animazione, e delega il rendering alla classe base.
 *
 * @author Valerio Ciucci
 */
public class ProjectileView extends EntityView {

	EntityType type;

	private Projectile projectileModel;

	/**
	 * Costruttore della view del proiettile: associa la vista al modello
	 * {@link Projectile}, ne memorizza la tipologia e carica in memoria i
	 * relativi sprite direzionali o animati.
	 *
	 * @param pm il modello del proiettile da rappresentare graficamente
	 */
	public ProjectileView(Projectile pm) {
		super(pm);
		projectileModel = pm;
		type = pm.getType();
		loadSprites();

	}

	/**
	 * Restituisce il modello del proiettile associato a questa view
	 *
	 * @return l'istanza di {@link Projectile} collegata alla view
	 */
	public Projectile getProjectile() {
		return projectileModel;

	}

	/**
	 * Carica e ritaglia dagli spritesheet ({@code /tools/items.png} e
	 * {@code /tools/weapons1.png})gli sprite corrispondenti alla tipologia del
	 * proiettile ({@code GANON_FIREBALL}, {@code FIREBALL}, {@code SWORD},
	 * {@code ARROW} o {@code BOOMERANG})
	 */
	public void loadSprites() {
		BufferedImage image = null;
		switch (type) {
		case GANON_FIREBALL:
		case FIREBALL:

			spriteMap.put("DOWN", new BufferedImage[] { ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 1, 1) });
			spriteMap.put("LEFT", new BufferedImage[] { ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 1, 1) });
			spriteMap.put("RIGHT",
					new BufferedImage[] { ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 1, 1) });
			spriteMap.put("UP", new BufferedImage[] { ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 1, 1) });

			spriteSize = spriteMap.get("DOWN").length;
			break;
		case SWORD:
			image = ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 0, 0);
			image = ImageTools.scaleCentered(image, 0.9);
			spriteMap.put("DOWN", new BufferedImage[] { ImageTools.flipVertical(image) });

			spriteMap.put("LEFT", new BufferedImage[] { ImageTools.flipHorizontal(ImageTools.rotate90degrees(image)) });
			spriteMap.put("RIGHT", new BufferedImage[] { ImageTools.rotate90degrees(image) });
			spriteMap.put("UP", new BufferedImage[] { image });

			spriteSize = spriteMap.get("DOWN").length;

			break;

		case ARROW:
			image = ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 2, 0);
			image = ImageTools.scaleCentered(image, 0.9);
			spriteMap.put("DOWN", new BufferedImage[] { ImageTools.flipVertical(image) });

			spriteMap.put("LEFT", new BufferedImage[] { ImageTools.flipHorizontal(ImageTools.rotate90degrees(image)) });
			spriteMap.put("RIGHT", new BufferedImage[] { ImageTools.rotate90degrees(image) });
			spriteMap.put("UP", new BufferedImage[] { image });

			spriteSize = spriteMap.get("DOWN").length;

			break;
		case BOOMERANG:
			image = ImageTools.cutImage(ImageTools.loadImg("/tools/weapons1.png"), 1, 0);
			BufferedImage image2 = ImageTools.cutImage(ImageTools.loadImg("/tools/weapons1.png"), 2, 0);
			BufferedImage image3 = ImageTools.cutImage(ImageTools.loadImg("/tools/weapons1.png"), 3, 0);

			image = ImageTools.scaleCentered(image, 0.9);
			spriteMap.put("DOWN", new BufferedImage[] { ImageTools.flipVertical(image), ImageTools.flipVertical(image2),
					ImageTools.flipVertical(image3) });

			spriteMap.put("LEFT",
					new BufferedImage[] { ImageTools.flipHorizontal(ImageTools.rotate90degrees(image)),
							ImageTools.flipHorizontal(ImageTools.rotate90degrees(image2)),
							ImageTools.flipHorizontal(ImageTools.rotate90degrees(image3)) });
			spriteMap.put("RIGHT", new BufferedImage[] { ImageTools.rotate90degrees(image),
					ImageTools.rotate90degrees(image2), ImageTools.rotate90degrees(image3) });
			spriteMap.put("UP", new BufferedImage[] { image, image2, image3 });

			spriteSize = spriteMap.get("DOWN").length;

			break;
		}

	}

	/**
	 * Disegna il proiettile sulla tela delegando il rendering alla
	 * superclasse {@link EntityView#draw(Graphics2D, EntityModel, int, int)}.
	 *
	 * @param g2      il contesto grafico {@link Graphics2D} su cui effettuare il disegno
	 * @param em      il modello dell'entità da renderizzare
	 * @param cameraX l'offset orizzontale della telecamera nella mappa
	 * @param cameraY l'offset verticale della telecamera nella mappa
	 */
	@Override
	public void draw(Graphics2D g2, EntityModel em, int cameraX, int cameraY) {

		super.draw(g2, em, cameraX, cameraY);

	}

}