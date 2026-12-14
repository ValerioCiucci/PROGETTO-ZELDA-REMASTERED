package view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import model.EntityModel;

/**
 * Classe base per la rappresentazione grafica delle entità del gioco: gestisce
 * le dimensioni di rendering, le coordinate visive sullo schermo relative alla
 * telecamera, la mappa degli sprite suddivisi per direzione, il ciclo di
 * animazione dei fotogrammi e il disegno dell'entità sul contesto grafico.
 *
 * @author Valerio Ciucci
 */
public class EntityView {

	protected int dimX = 48;
	protected int dimY = 48;
	protected int visualX, visualY;

	protected int spriteNum = 1;
	protected int spriteCounter = 1;
	protected int spriteSize = 4;
	protected int contSwitcher = 0;
	EntityModel entitymodel;
	protected Map<String, BufferedImage[]> spriteMap = new HashMap<>();

	/**
	 * Costruttore della view dell'entità: associa la vista al corrispondente
	 * modello logico {@link EntityModel}.
	 *
	 * @param em il modello dell'entità da rappresentare graficamente
	 */
	public EntityView(EntityModel em) {
		this.entitymodel = em;
	}

	/**
	 * Restituisce il modello logico dell'entità associato a questa vista.
	 *
	 * @return l'oggetto {@link EntityModel} collegato
	 */
	public EntityModel getEntityModel() {
		return entitymodel;
	}

	/**
	 * Restituisce la coordinata orizzontale di disegno dell'entità sullo schermo.
	 *
	 * @return la posizione visiva sull'asse X
	 */
	public int getVisualX() {
		return visualX;
	}

	/**
	 * Restituisce la coordinata verticale di disegno dell'entità sullo schermo.
	 *
	 * @return la posizione visiva sull'asse Y
	 */
	public int getVisualY() {
		return visualY;
	}

	/**
	 * Restituisce l'indice del fotogramma di animazione attualmente selezionato.
	 *
	 * @return il numero dello sprite corrente
	 */
	public int getSpriteNum() {
		return spriteNum;
	}

	/**
	 * Aggiorna i contatori interni per scandire ciclicamente i fotogrammi
	 * dell'animazione dell'entità ogni 10 cicli di rendering.
	 */
	public void drawAnimation() {
		contSwitcher++;
		if (contSwitcher % 10 == 0) {
			if (spriteCounter >= spriteSize) {
				spriteCounter = 1;
			} else {
				spriteCounter++;
			}
		}
		spriteNum = spriteCounter;
	}

	/**
	 * Disegna l'entità sulla tela selezionando lo sprite appropriato
	 * in base alla direzione e allo stato corrente (movimento, attacco o fermo),
	 * applica una colorazione rossa in caso di danno subito e avanza il ciclo
	 * di animazione.
	 *
	 * @param g2      il contesto grafico {@link Graphics2D} su cui effettuare il disegno
	 * @param em      il modello dell'entità da renderizzare
	 * @param cameraX l'offset orizzontale della telecamera nella mappa
	 * @param cameraY l'offset verticale della telecamera nella mappa
	 */
	public void draw(Graphics2D g2, EntityModel em, int cameraX, int cameraY) {
		String dir = em.getDirection().toUpperCase();
		BufferedImage[] frames = spriteMap.get(dir);

		if (frames != null && frames.length > 0) {
			BufferedImage image = null;

			// Movimento: fotogramma ciclico; attacco e fermo usano frame dedicati se presenti.
			if (em.getUp() || em.getRight() || em.getLeft() || em.getDown()) {
				int index = spriteNum - 1;
				if (index >= frames.length) {
					index = frames.length - 1;
				}
				image = frames[index];
			} else if (em.getAttack()) {
				if (frames.length > 4 && frames[4] != null) {
					image = frames[4];
				} else {
					image = frames[0];
				}
			} else {
				if (frames.length > 5 && frames[5] != null) {
					image = frames[5];
				} else {
					image = frames[0];
				}
			}

			// Coordinate mondo -> schermo: si sottrae l'offset della telecamera.
			visualX = em.getX() - cameraX;
			visualY = em.getY() - cameraY;

			if (em.gotDamaged()) {
				g2.drawImage(ImageTools.redColor(image), visualX, visualY, dimX, dimY, null);
			} else {
				g2.drawImage(image, visualX, visualY, dimX, dimY, null);
						}

			drawAnimation();
		}
	}

	/**
	 * Disegna direttamente uno specifico fotogramma dalla mappa degli sprite
	 * alle coordinate visive correnti dell'entità.
	 *
	 * @param g2       la tela {@link Graphics2D} su cui disegnare lo sprite
	 * @param cameraX   l'offset orizzontale della telecamera
	 * @param cameraY   l'offset verticale della telecamera
	 * @param direction la chiave della direzione nella mappa {@code spriteMap}
	 * @param num       l'indice dello sprite da disegnare
	 */
	public void drawSprite(Graphics2D g2, int cameraX, int cameraY, String direction, int num) {
	
		g2.drawImage(spriteMap.get(direction)[num], visualX, visualY, dimX, dimY, null);

	}

}