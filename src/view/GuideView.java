package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JPanel;

import model.GameEvent;
import model.GameModel;

/**
 * Rappresenta la vista dedicata ai messaggi informativi, ai tutorial e alla
 * schermata finale di vittoria implementando il pattern {@link Observer}:
 * intercetta gli eventi di gioco ({@link GameEvent}) notificati dal modello
 * e disegna avvisi contestuali (esito del salvataggio, comandi di gioco).
 *
 * @author Valerio Ciucci
 */
@SuppressWarnings({ "serial", "deprecation" })
public class GuideView implements Observer {
	GameModel gm;
	GameEvent event;

	/**
	 * Costruttore della view guida: associa l'istanza al riferimento del
	 * modello principale del gioco {@link GameModel}.
	 *
	 * @param gm il modello principale del gioco
	 */
	public GuideView(GameModel gm) {
		this.gm = gm;

	}

	/**
	 * Disegna la schermata informativa o di vittoria sulla tela:
	 * mostra la schermata finale di completamento se il giocatore ha ottenuto la Triforza(scena che si aziona solamente al raggiungimento di Zelda)
	 * , oppure renderizza un pannello in sovrimpressione con il
	 * messaggio relativo all'ultimo {@link GameEvent} registrato (stato del
	 * salvataggio, obiettivo iniziale, istruzioni sull'uso degli oggetti o
	 * avviso di non ritorno).
	 *
	 * @param g2 il contesto grafico {@link Graphics2D} su cui effettuare il disegno
	 */
	public void draw(Graphics2D g2) {
		// La schermata di vittoria ha priorita' sui messaggi guida degli eventi.
		if (gm.getPlayerM().isTriforce()) {
			g2.setColor(Color.black);
			g2.fillRect(0, 0, gm.screenWidth, gm.screenHeight);
			g2.setColor(Color.green);
			g2.setFont(ImageTools.getZeldaFont(30));

			g2.drawString("HAI VINTO", gm.getPlayerM().getX() - 100, gm.getPlayerM().getY() - 130);
			g2.setColor(Color.white);
			g2.setFont(ImageTools.getZeldaFont(15));

			g2.drawString("grazie per aver giocato!", gm.getPlayerM().getX() - 140, gm.getPlayerM().getY() - 110);
			g2.setColor(Color.red);
			

			g2.drawString("PREMI START PER CONTINUARE", gm.getPlayerM().getX() - 160, gm.getPlayerM().getY() + 200);

		} else if (event == GameEvent.GAMENOTSAVED) {

			g2.setColor(new Color(0, 0, 0, 140));
			g2.fillRect(0, 0, gm.screenWidth, gm.screenHeight);
			g2.setColor(Color.ORANGE);
			g2.setFont(ImageTools.getZeldaFont(20));

			g2.drawString("NON PUOI SALVARE QUI DENTRO", gm.screenWidth / 2 - 250, gm.screenHeight / 2 - 200);

		} else if (event == GameEvent.GAMESAVED) {

			g2.setColor(new Color(0, 0, 0, 140));
			g2.fillRect(0, 0, gm.screenWidth, gm.screenHeight);
			g2.setColor(Color.ORANGE);
			g2.setFont(ImageTools.getZeldaFont(20));
			g2.drawString("PARTITA SALVATA", gm.screenWidth / 2 - 130, gm.screenHeight / 2 - 200);

		}

		else if (event == GameEvent.FIRSTSTART) {

			g2.setColor(new Color(0, 0, 0, 140));
			g2.fillRect(0, 0, gm.screenWidth, gm.screenHeight);
			g2.setColor(Color.ORANGE);
			g2.setFont(ImageTools.getZeldaFont(9));
			g2.drawString("IL TUO OBIETTIVO E' SCONFIGGERE LA CALAMITA' GANON E LIBERARE LA PRINCIPESSA ZELDA",
					gm.screenWidth / 2 - 360, gm.screenHeight / 2 - 200);
			g2.drawString("RECATI DENTRO LA CAVERNA PER INIZIARE(in caso di necessita' premi P per la pausa)",
					gm.screenWidth / 2 - 370, gm.screenHeight / 2 - 150);

		}

		else if (event == GameEvent.SWORD_FOUND) {
			g2.setColor(new Color(0, 0, 0, 140));
			g2.fillRect(0, 0, gm.screenWidth, gm.screenHeight);
			g2.setColor(Color.ORANGE);
			g2.setFont(ImageTools.getZeldaFont(15));
			g2.drawString("PREMI F PER USARE L'ITEM SELEZIONATO", gm.screenWidth / 2 - 230, gm.screenHeight / 2 - 200);
			g2.drawString("UTILIZZA I NUMERI PER CAMBIARE ITEM", gm.screenWidth / 2 - 230, gm.screenHeight / 2 - 150);

		}

		else {

			g2.setColor(new Color(0, 0, 0, 140));
			g2.fillRect(0, 0, gm.screenWidth, gm.screenHeight);
			g2.setColor(Color.WHITE);
			g2.setFont(ImageTools.getZeldaFont(13));

			g2.drawString("UNA VOLTA ENTRATO NON POTRAI PIU' USCIRE", gm.screenWidth / 2 - 140,
					gm.screenHeight / 2 - 180);

		}

	}

	/**
	 * Riceve gli aggiornamenti dal modello osservato ({@link Observable}) e
	 * memorizza l'evento corrente qualora la notifica sia un'istanza di
	 * {@link GameEvent}.
	 *
	 * @param o   l'oggetto osservabile che ha inviato la notifica
	 * @param arg l'argomento notificato dal modello
	 */
	@Override
	public void update(Observable o, Object arg) {
		if (arg instanceof GameEvent) {
			event = (GameEvent) arg;

		}

	}
}