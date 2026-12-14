package view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import java.io.IOException;


import javax.imageio.ImageIO;
import javax.swing.JPanel;

import controller.KeyHandler;
import model.GameModel;
import model.GameState;

/**
 * Pannello grafico dedicato alla schermata iniziale del titolo che estende
 * {@link JPanel} :
 * coordina l'animazione di dissolvenza in uscita e avvia la transizione
 * verso la schermata di selezione del profilo ({@link GameState#PROFILE_SELECTION}).
 *
 * @author Valerio Ciucci
 */
@SuppressWarnings("deprecation")
public class TitlePanel extends JPanel  {

	GameModel gm;
	KeyHandler k;

	BufferedImage titlescreen;
	int contSwitcher = 0;
	int sprite = 0;

	/**
	 * Costruttore del pannello della schermata del titolo: associa il
	 * componente al modello  del gioco {@link GameModel}.
	 *
	 * @param gm il modello  del gioco
	 */
	public TitlePanel(GameModel gm) {

		this.gm = gm;
	}

	/**
	 * Esegue il ridisegno del pannello invocando {@link #drawTitlescreen(Graphics2D)}
	 * sulla tela corrente e rilasciando le risorse grafiche al termine.
	 *
	 * @param g il contesto grafico {@link Graphics} fornito da Swing
	 */
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		drawTitlescreen(g2);
		g2.dispose();

	}

	/**
	 * Disegna la schermata del titolo sulla tela: applica il fattore
	 * di scala rispetto alle dimensioni della finestra, carica il fotogramma
	 * corrente della sequenza di dissolvenza in base all'indice {@code sprite},
	 * riempie lo sfondo di nero e centra l'immagine sullo schermo
	 *
	 * @param g2 tela {@link Graphics2D} su cui effettuare il disegno
	 */
	public void drawTitlescreen(Graphics2D g2) {
		double scaleX = (double) getWidth() / gm.screenWidth;
		double scaleY = (double) getHeight() / gm.screenHeight;
		g2.scale(scaleX, scaleY);
		String[] path = { "/titlescreen/title1.png", "/titlescreen/title1aFade.png", "/titlescreen/title1bFade.png",
				"/titlescreen/title1cFade.png", "/titlescreen/title1dFade.png", "/titlescreen/title1eFade.png",
				"/titlescreen/title1fFade.png", "/titlescreen/title1gFade.png" };

		try {
			titlescreen = ImageIO.read(getClass().getResourceAsStream(path[sprite]));
		} catch (IOException e) {
			
			e.printStackTrace();
		}

		g2.setColor(Color.black);

		g2.fillRect(0, 0, gm.screenWidth, gm.screenHeight);
		g2.setColor(Color.white);
		int x = (gm.screenWidth - titlescreen.getWidth()) / 2;

		int y = (gm.screenHeight - titlescreen.getHeight()) / 2;

		g2.drawImage(titlescreen, x, y, null);

	}



	/**
	 * Gestisce l'animazione di transizione e dissolvenza della schermata del
	 * titolo: incrementa il contatore dei fotogrammi avanzando lo sprite ogni
	 * quattro frame e, al raggiungimento dell'ultimo frame, cambia lo stato
	 * del gioco su {@link GameState#PROFILE_SELECTION}.
	 */
	public void loadingAnimation() {

		contSwitcher++;

		if (contSwitcher % 4 == 0) {
			sprite++;
			repaint();
		}
		// Ultimo fotogramma della dissolvenza: passaggio alla selezione profili.
		if (sprite == 7) {
			GameState state = GameState.PROFILE_SELECTION;

			gm.changeGameState(state);
		}

	}

	

	
}