package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JPanel;

import model.GameModel;

/**
 * Rappresenta la view del menu di pausa: gestisce il rendering grafico
 * della schermata durante la sospensione della partita,
 * mostrando il titolo, il suggerimento per la modalità a schermo intero,
 * le statistiche del giocatore (punteggio) e le opzioni selezionabili per
 * salvare la partita, caricare un salvataggio o uscire dal gioco.
 *
 * @author Valerio Ciucci
 */
@SuppressWarnings("serial")
public class PauseView {
	GameModel gm;

	/**
	 * Costruttore della view di pausa: associa la view al riferimento del
	 * modello  del gioco {@link GameModel}.
	 *
	 * @param gm il modello  del gioco
	 */
	public PauseView(GameModel gm) {
		this.gm = gm;

	}

	/**
	 * Disegna l'interfaccia del menu di pausa sulla tela: renderizza
	 * lo sfondo semitrasparente, l'intestazione, info sul tasto F11,
	 * il punteggio corrente nella sezione statistiche, i pulsanti delle azioni
	 * disponibili e l'indicatore grafico dell'opzione attualmente selezionata.
	 *
	 * @param g2 tela {@link Graphics2D} su cui effettuare il disegno
	 */
	public void draw(Graphics2D g2) {
		g2.setColor(new Color(0, 0, 0, 140));
		g2.fillRect(0, 0, gm.screenWidth, gm.screenHeight);
		g2.setColor(Color.RED);
		g2.setFont(ImageTools.getZeldaFont(30));
		g2.drawString("PAUSA", gm.screenWidth / 2 - 70, 60);
		g2.setColor(Color.WHITE);

		g2.setFont(ImageTools.getZeldaFont(15));
		g2.drawString("FULLSCREEN:F11", 30, 60);
		g2.setFont(ImageTools.getZeldaFont(15));
		g2.setColor(Color.RED);

		g2.drawString("STATISTICHE", gm.screenWidth - 200, 60);
		g2.setColor(Color.WHITE);
		g2.setFont(ImageTools.getZeldaFont(14));
		g2.drawString("Score: " + String.valueOf(gm.getPlayerM().getScore()), gm.screenWidth - 200, 100);
		g2.setColor(Color.WHITE);
		g2.setFont(ImageTools.getZeldaFont(15));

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
		// g2.drawRoundRect(x, y, saveWidth, saveHeight, 15, 15);

		// Cursore e bordo rosso seguono l'opzione selezionata nel model.
		if (gm.getSelectedIndex() == 0) {
			g2.setColor(Color.red);
			yCursor = (y + saveHeight / 2) + 5;
			g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 20));
			g2.drawString("\u27A4", xCursor, yCursor);

			g2.drawRoundRect(x, y, saveWidth, saveHeight, 15, 15);

			g2.setColor(Color.white);

		} else if (gm.getSelectedIndex() == 1) {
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
		g2.fillRoundRect(x, y, saveWidth, saveHeight, 15, 15);
		g2.setColor(Color.BLACK);
		g2.drawString("SALVA PARTITA", x + 20, y + saveHeight / 2 + 5);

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