package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import model.GameModel;
import model.Item;
import model.ItemType;

/**
 * Rappresenta l'interfaccia grafica di gioco (HUD - Heads-Up Display):
 * carica le risorse grafiche dal foglio sprite dell'interfaccia e gestisce
 * il rendering su schermo dei cuori relativi ai punti vita del giocatore,
 * del contatore delle rupie e degli slot dell'inventario con i relativi
 * oggetti equipaggiati, quantità di consumabili e indicatore di selezione
 *
 * @author Valerio Ciucci
 */
public class Hud {
	GameModel gm;
	BufferedImage heart;
	BufferedImage emptyheart;
	BufferedImage rupee;
	BufferedImage halfheart;

	/**
	 * Costruttore dell'HUD: associa l'interfaccia al modello principale del gioco
	 * {@link GameModel} e carica dallo spritesheet {@code /player/Hud1.png} le
	 * sotto-immagini relative ai cuori (intero, mezzo e vuoto) e all'icona delle rupie.
	 *
	 * @param gm il modello principale del gioco
	 */
	public Hud(GameModel gm) {
		this.gm = gm;

		try {
			int tileSize = 16;
			BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/player/Hud1.png"));
			heart = image.getSubimage(tileSize * 7, tileSize * 2, tileSize, tileSize);
			emptyheart = image.getSubimage(tileSize * 4, tileSize * 2, tileSize, tileSize);
			rupee = image.getSubimage(tileSize * 0, tileSize * 5, tileSize, tileSize);
			halfheart = image.getSubimage(tileSize * 7, tileSize * 1, tileSize, tileSize);
		} catch (IOException e) {
			// Se lo spritesheet HUD non si carica, i cuori restano non inizializzati.
			e.printStackTrace();
		}

	}

	/**
	 * Disegna tutti gli elementi dell'interfaccia utente sul contesto grafico:
	 * renderizza la barra dei cuori in base alla salute massima e corrente del
	 * giocatore, il contatore delle rupie in alto a destra, i quattro slot
	 * dell'inventario in basso a sinistra con le icone degli oggetti posseduti,
	 * il numero di frecce o pozioni disponibili ed evidenzia in rosso lo slot
	 * attualmente selezionato
	 *
	 * @param g2 il contesto grafico {@link Graphics2D} su cui effettuare il disegno
	 */
	public void draw(Graphics2D g2) {
		// Cuori: pieno, mezzo (salute con .5) o vuoto in base alla salute corrente.
		for (float i = 0; i < gm.getPlayerM().getFullHealth(); i++) {
			if (i + 1 <= gm.getPlayerM().getCurrentHealth()) {
				g2.drawImage(heart, ((int) i * 35) + 10, 10, 32, 32, null);
			} else if (i + 0.5 == gm.getPlayerM().getCurrentHealth()) {
				g2.drawImage(halfheart, ((int) i * 35) + 10, 10, 32, 32, null);

			} else {
				g2.drawImage(emptyheart, ((int) i * 35) + 10, 10, 32, 32, null);

			}
		}
		g2.setColor(Color.WHITE);
		g2.setStroke(new BasicStroke(2));
		

		
		g2.setFont(ImageTools.getZeldaFont(15));


		g2.drawString("x" + String.valueOf(gm.getPlayerM().getRupees()),
				(gm.getPlayerM().getRupees() < 10) ? gm.screenWidth - 70 : gm.screenWidth - 85, 50);

		g2.drawImage(rupee, gm.screenWidth - 50, 10, 48, 48, null);
		g2.setColor(Color.WHITE);
		int x = 10;
		int x2 = x + 48;
		int x3 = x2 + 48;
		int x4 = x3 + 48;
		int y = gm.screenHeight - 74;
		g2.setFont(ImageTools.getZeldaFont(7));

		if (gm.getPlayerM().getInventory().size() > 0) {

			for (int i = 0; i < gm.getPlayerM().getInventory().size(); i++) {
				// Chiave e Triforza non occupano gli slot visibili dell'inventario.
				if (gm.getPlayerM().getInventory().get(i).getType() != ItemType.KEY
						&& gm.getPlayerM().getInventory().get(i).getType() != ItemType.TRIFORCE) {
					Item item = gm.getPlayerM().getInventory().get(i);
					g2.drawImage(ItemView.getImage(item.getType()), x * 2 + (i * 46), y + 5, 32, 32, null);
				}
				if (gm.getPlayerM().getInventory().get(i).getType() == ItemType.BOW) {

					g2.drawString(String.valueOf(gm.getPlayerM().getArrows()), x * 2 + (i * 46) + 20, y + 40);
				}
				if (gm.getPlayerM().getInventory().get(i).getType() == ItemType.POTION) {

					g2.drawString(String.valueOf(gm.getPlayerM().getPotions()), x * 2 + (i * 46) + 20, y + 40);
				}

			}
		}

		g2.drawRoundRect(x, y, 48, 48, 0, 0);

		g2.drawRoundRect(x2, y, 48, 48, 0, 0);
		g2.drawRoundRect(x3, y, 48, 48, 0, 0);
		g2.drawRoundRect(x4, y, 48, 48, 0, 0);

		// Bordo rosso sullo slot dell'inventario attualmente selezionato.
		g2.setStroke(new BasicStroke(5));
		g2.setColor(Color.RED);
		if (gm.getPlayerM().getSelectedIndex() == 0) {

			g2.drawRoundRect(x, y, 48, 48, 0, 0);

		} else if (gm.getPlayerM().getSelectedIndex() == 1) {

			g2.drawRoundRect(x2, y, 48, 48, 0, 0);

		} else if (gm.getPlayerM().getSelectedIndex() == 2) {

			g2.drawRoundRect(x3, y, 48, 48, 0, 0);

		} else if (gm.getPlayerM().getSelectedIndex() == 3) {

			g2.drawRoundRect(x4, y, 48, 48, 0, 0);

		}

	}
}