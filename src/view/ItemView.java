package view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;


import model.ItemType;

/**
 * Gestisce le risorse grafiche associate agli oggetti di gioco ({@link ItemType}):
 * precarica e memorizza in una mappa statica gli sprite ritagliati dai fogli
 * risorsa, oltre a generare proceduralmente la grafica delle pedane a pressione,
 * fornendo un punto di accesso centralizzato per il rendering
 *
 * @author Valerio Ciucci
 */
public class ItemView {

	BufferedImage image;
	private static final Map<ItemType, BufferedImage> sprites = new EnumMap<>(ItemType.class);

	// Precaricamento statico: gli sprite degli oggetti sono pronti al primo uso.
	static {
		loadImages();
	}

	/**
	 * Carica in memoria gli sprite di tutti gli oggetti raccoglibili e acquistabili
	 * ritagliandoli dai rispettivi spritesheet tramite {@link ImageTools} e genera
	 * graficamente il riquadro semitrasparente per le pedane ({@code PLATFORM}),
	 * popolando la mappa statica {@code sprites}.
	 */
	private static void loadImages() {
		sprites.put(ItemType.SWORD, ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 0, 0));
		sprites.put(ItemType.RUPEE, ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 4, 0));
		sprites.put(ItemType.HEART, ImageTools.customCutImage(ImageTools.loadImg("/tools/heart.png"), 0, 0, 32));
		sprites.put(ItemType.POTION, ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 1, 0));
		sprites.put(ItemType.BOW, ImageTools.cutImage(ImageTools.loadImg("/tools/weapons1.png"), 0, 0));
		sprites.put(ItemType.ARROW, ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 2, 0));
		sprites.put(ItemType.BOOMERANG, ImageTools.cutImage(ImageTools.loadImg("/tools/weapons1.png"), 1, 0));
		sprites.put(ItemType.KEY, ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 3, 0));
		sprites.put(ItemType.TRIFORCE, ImageTools.cutImage(ImageTools.loadImg("/tools/items2.png"), 5, 0));
		sprites.put(ItemType.HEART2, ImageTools.cutImage(ImageTools.loadImg("/tools/heart2.png"), 2, 0));

		// La pedana non ha sprite: viene generata come riquadro semitrasparente.
		BufferedImage image = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2Img = image.createGraphics();
		g2Img.setColor(new Color(23, 43, 54, 140));
		g2Img.fillRect(0, 0, 48, 48);
		g2Img.dispose();
		sprites.put(ItemType.PLATFORM, image);
	}

	/**
	 * Restituisce l'immagine precaricata corrispondente alla tipologia di oggetto
	 * specificata.
	 *
	 * @param type la tipologia dell'oggetto ({@link ItemType}) di cui ottenere lo sprite
	 * @return l'oggetto {@link BufferedImage} associato alla tipologia richiesta
	 */
	public static BufferedImage getImage(ItemType type) {
		return sprites.get(type);
	}
}