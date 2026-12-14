package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

import model.GameModel;

/**
 * Rappresenta la view della schermata di Game Over: gestisce il rendering
 * grafico della schermata di sconfitta, mostrando il punteggio totalizzato
 * dal giocatore e le opzioni selezionabili per ricaricare l'ultimo salvataggio
 * o uscire dal gioco.
 *
 * @author Valerio Ciucci
 */
@SuppressWarnings("serial")
public class GameoverView {
	GameModel gm;

	/**
	 * Costruttore della view di Game Over: associa la view al riferimento del
	 * modello principale del gioco {@link GameModel}.
	 *
	 * @param gm il modello principale del gioco
	 */
	public GameoverView(GameModel gm) {
		this.gm = gm;

	}

	/**
	 * Disegna l'interfaccia della schermata di Game Over sulla tela:
	 * renderizza lo sfondo nero, il titolo, il punteggio ottenuto, i pulsanti
	 * per caricare la partita o uscire e l'indicatore grafico dell'opzione
	 * attualmente selezionata.
	 *
	 * @param g2 la tela {@link Graphics2D} su cui effettuare il disegno
	 */
	public void draw(Graphics2D g2) {
		g2.setColor(Color.BLACK);
		g2.fillRect(0, 0, gm.screenWidth, gm.screenHeight);
		g2.setColor(Color.WHITE);
		g2.setFont(ImageTools.getZeldaFont(30));

		g2.drawString("GAME OVER", gm.screenWidth / 2 - 130, 60);
	

		g2.setColor(Color.WHITE);
		g2.setFont(ImageTools.getZeldaFont(20));

		g2.drawString("Score: " + String.valueOf(gm.getPlayerM().getScore()), gm.screenWidth/2 - 80, 100);
		g2.setColor(Color.WHITE);
		

		int saveWidth = 200;
		int saveHeight = 40;
		int x = (gm.screenWidth - saveWidth) / 2;
		int y = 120;
		int y2 = y + 50;
		int y3 = y + 100;
		int yCursor = (y + saveHeight / 2) + 5;
		int xCursor = x - 25;
		g2.setStroke(new BasicStroke(5));
		g2.setColor(Color.WHITE);
		

		// Cursore e bordo rosso seguono l'opzione selezionata nel model.
		if (gm.getSelectedIndex() == 0) {
			g2.setColor(Color.red);

			yCursor = (y2 + saveHeight / 2) + 5;
			g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 20));
			g2.drawRoundRect(x, y2, saveWidth, saveHeight, 15, 15);

			g2.drawString("\u27A4", xCursor, yCursor);
			g2.setColor(Color.white);

		} else {

			g2.setColor(Color.red);

			yCursor = (y3 + saveHeight / 2) + 5;
			g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 20));
			g2.drawRoundRect(x, y3, saveWidth, saveHeight, 15, 15);

			g2.drawString("\u27A4", xCursor, yCursor);
			g2.setColor(Color.white);

		}
		g2.setFont(ImageTools.getZeldaFont(12));
		g2.setColor(Color.WHITE);
		g2.fillRoundRect(x, y2, saveWidth, saveHeight, 15, 15);
		g2.setColor(Color.BLACK);
		g2.drawString("CARICA PARTITA", x + 20, y2 + saveHeight / 2 + 5);
		g2.setColor(Color.WHITE);

		g2.fillRoundRect(x, y3, saveWidth, saveHeight, 15, 15);
		g2.setColor(Color.BLACK);
		g2.drawString("ESCI DAL GIOCO", x + 20, y3 + saveHeight / 2 + 5);
	}

}