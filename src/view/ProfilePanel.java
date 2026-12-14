package view;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Observable;
import java.util.Observer;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.List;

import model.EntityModel;
import model.GameModel;
import model.GameState;
import model.Profile;
import model.SaveManager;

/**
 * Pannello grafico dedicato alla selezione e gestione dei profili di gioco
 * che estende {@link JPanel} e implementa il pattern {@link Observer}:
 * gestisce il rendering dei tre slot di salvataggio (mostrando nickname,
 * inserimento testuale per nuovi profili e statistiche di partite vinte,
 * giocate, perse e punteggio record) oltre alla schermata della classifica
 * ordinata per punteggio.
 *
 * @author Valerio Ciucci
 */
@SuppressWarnings("deprecation")
public class ProfilePanel extends JPanel implements Observer {

	String nameField = "";

	GameModel gm;
	private BufferedImage[] avatars;
	private int xCursor = 0;
	private int yCursor = 0;

	/**
	 * Costruttore del pannello profili: associa il componente al modello
	 * del gioco {@link GameModel} e precarica gli avatar degli slot.
	 *
	 * @param model il modello del gioco
	 */
	public ProfilePanel(GameModel model) {
		gm = model;
		avatars = new BufferedImage[] {
				ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 0, 0),
				ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 4, 0),
				ImageTools.cutImage(ImageTools.loadImg("/tools/items.png"), 0, 2)
			};
		
		}
	

	/**
	 * Riceve gli aggiornamenti di stato dal modello osservato ({@link Observable})
	 * verificando l'ingresso nella schermata di selezione profilo
	 * ({@code PROFILE_SELECTION}).
	 *
	 * @param o   l'oggetto osservabile che ha inviato la notifica
	 * @param arg il nuovo stato del gioco ({@link GameState}) notificato dal modello
	 */
	@Override
	public void update(Observable o, Object arg) {
		if (arg instanceof GameState) {
			GameState state = (GameState) arg;

			if (state == GameState.PROFILE_SELECTION) {

			}

		}

	}

	/**
	 * Richiede il ridisegno grafico del pannello invocando {@link #repaint()}.
	 */
	public void paint() {
		repaint();

	}

	/**
	 * Esegue il rendering completo della schermata dei profili o della classifica:
	 * applica il fattore di scala rispetto alla finestra, disegna lo sfondo e
	 * mostra alternativamente i tre slot di salvataggio con il relativo cursore di
	 * selezione, l'anteprima del nome digitato e le statistiche, oppure l'elenco
	 * ordinato dei profili nella vista classifica.
	 *
	 * @param g tela {@link Graphics} fornita da Swing
	 */
	@Override
	protected void paintComponent(Graphics g) {

		super.paintComponent(g);

		Graphics2D g2 = (Graphics2D) g;
		double scaleX = (double) getWidth() / gm.screenWidth;
		double scaleY = (double) getHeight() / gm.screenHeight;
		g2.scale(scaleX, scaleY);
		BufferedImage titlescreen;
		try {
			g2.setColor(Color.black);

			g2.fillRect(0, 0, gm.screenWidth, gm.screenHeight);
			titlescreen = ImageIO.read(getClass().getResourceAsStream("/titlescreen/title1gFade.png"));
			g2.drawImage(titlescreen, (gm.screenWidth - titlescreen.getWidth()) / 2,
					(gm.screenHeight - titlescreen.getHeight()) / 2, null);

		} catch (IOException e) {
			
			e.printStackTrace();
		}
		
		if (!gm.isViewLeaderboard()) {
			g2.setColor(Color.WHITE);
			g2.setFont(ImageTools.getZeldaFont(20));
			g2.drawString("SELEZIONA PROFILO", 180, 60);

			int saveWidth = 400;
			int saveHeight = 80;
			int x = (gm.screenWidth - saveWidth) / 2;
			int y = 120;
			int y2 = y + 100;
			int y3 = y + 200;
			yCursor = (y + saveHeight / 2) + 5;
			xCursor = x - 25;
			g2.setStroke(new BasicStroke(5));
			g2.setColor(Color.WHITE);
			

			if (gm.getSelectedIndex() == 0) {
				g2.setColor(Color.red);
				yCursor = (y + saveHeight / 2) + 5;
				g.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 20));
				g2.drawString("\u27A4", xCursor, yCursor);

				g2.drawRoundRect(x, y, saveWidth, saveHeight, 15, 15);

				g2.setColor(Color.white);
				repaint();
			} else if (gm.getSelectedIndex() == 1) {
				g2.setColor(Color.red);

				yCursor = (y2 + saveHeight / 2) + 5;
				g.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 20));
				g2.drawRoundRect(x, y2, saveWidth, saveHeight, 15, 15);

				g2.drawString("\u27A4", xCursor, yCursor);
				g2.setColor(Color.white);

				repaint();
			} else {
				g2.setColor(Color.red);

				yCursor = (y3 + saveHeight / 2) + 5;
				g.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 20));
				g2.drawRoundRect(x, y3, saveWidth, saveHeight, 15, 15);

				g2.drawString("\u27A4", xCursor, yCursor);
				g2.setColor(Color.white);

				repaint();

			}

			String nick1 = gm.getProfileList().getFirst().getNick();
			int gamePlayed = gm.getProfileList().getFirst().getGamesPlayed();
			int gameWon = gm.getProfileList().getFirst().getGamesWon();
			int gameLose = gm.getProfileList().getFirst().getGamesLose();
			int score1 = gm.getProfileList().getFirst().getHighestScore();
			int av1 = gm.getProfileList().getFirst().getAvatarIndex();

			String nick2 = gm.getProfileList().get(1).getNick();
			int gamePlayed2 = gm.getProfileList().get(1).getGamesPlayed();
			int gameLose2 = gm.getProfileList().get(1).getGamesLose();
			int gameWon2 = gm.getProfileList().get(1).getGamesWon();
			int score2 = gm.getProfileList().get(1).getHighestScore();
			int av2 = gm.getProfileList().get(1).getAvatarIndex();

			String nick3 = gm.getProfileList().get(2).getNick();
			int gamePlayed3 = gm.getProfileList().get(2).getGamesPlayed();
			int gameWon3 = gm.getProfileList().get(2).getGamesWon();
			int gameLose3 = gm.getProfileList().get(2).getGamesLose();
			int score3 = gm.getProfileList().get(2).getHighestScore();
			int av3 = gm.getProfileList().get(2).getAvatarIndex();

			// In inserimento, il nickname dello slot selezionato mostra il testo digitato.
			if (gm.getGameState() == GameState.TYPING) {

				if (gm.getSelectedIndex() == 0) {
					nick1 = gm.getTyped();
				}

				else if (gm.getSelectedIndex() == 1) {
					nick2 = gm.getTyped();
				} else if (gm.getSelectedIndex() == 2) {
					nick3 = gm.getTyped();
				}

			}

			// Slot 1
			g2.fillRoundRect(x, y, saveWidth, saveHeight, 15, 15);

			g2.setColor(Color.BLACK);
			g2.setFont(ImageTools.getZeldaFont(18));
			g2.drawString(nick1, x + 20, y + 30);
			int xstats=x + saveWidth - 110;
			if (!nick1.equals("NUOVA PARTITA")) {
				g2.setFont(ImageTools.getZeldaFont(13));
				g2.drawString("PV:" + String.valueOf(gameWon), x + saveWidth - 70-(String.valueOf(gameWon).length()-1)*3, y + 25);
				g2.drawString("PG:" + String.valueOf(gamePlayed), x + saveWidth - 70-(String.valueOf(gamePlayed).length()-1)*3, y + 40);
				g2.drawString("PP:" + String.valueOf(gameLose), x + saveWidth - 70-(String.valueOf(gameLose).length()-1)*3, y + 55);
				g2.drawString("SCORE:" + String.valueOf(score1), xstats-(String.valueOf(score1).length()-1)*3, y + 70);
			}
			if (av1 >= 0 && av1 < avatars.length) {
				g2.drawImage(avatars[av1], x+10 , y + 35, 32, 32, null);
			}

			// Slot 2
			g2.setFont(ImageTools.getZeldaFont(18));

			g2.setColor(Color.WHITE);
			g2.fillRoundRect(x, y2, saveWidth, saveHeight, 15, 15);
			g2.setColor(Color.BLACK);
			g2.drawString(nick2, x + 20, y + 130);
			g2.setFont(ImageTools.getZeldaFont(13));
			if (!nick2.equals("NUOVA PARTITA")) {
				g2.drawString("PV:" + String.valueOf(gameWon2), x + saveWidth - 70-(String.valueOf(gameWon2).length()-1)*3, y + 125);

				g2.drawString("PG:" + String.valueOf(gamePlayed2), x + saveWidth - 70-(String.valueOf(gamePlayed2).length()-1)*3, y + 140);
				g2.drawString("PP:" + String.valueOf(gameLose2), x + saveWidth - 70-(String.valueOf(gameLose2).length()-1)*3, y + 155);
				g2.drawString("SCORE:" + String.valueOf(score2), xstats-(String.valueOf(score2).length()-1)*3, y + 170);
			}
			if (av2 >= 0 && av2 < avatars.length) {
				g2.drawImage(avatars[av2], x , y2 + 35, 32, 32, null);
			}

			// Slot 3
			g2.setColor(Color.WHITE);

			g2.fillRoundRect(x, y3, saveWidth, saveHeight, 15, 15);
			g2.setColor(Color.BLACK);
			g2.setFont(ImageTools.getZeldaFont(18));

			g2.drawString(nick3, x + 20, y + 230);
			g2.setFont(ImageTools.getZeldaFont(13));
			if (!nick3.equals("NUOVA PARTITA")) {
				g2.drawString("PV:" + String.valueOf(gameWon3), x + saveWidth - 70-(String.valueOf(gameWon3).length()-1)*3, y + 225);

				g2.drawString("PG:" + String.valueOf(gamePlayed3), x + saveWidth - 70-(String.valueOf(gamePlayed3).length()-1)*3, y + 240);
				g2.drawString("PP:" + String.valueOf(gameLose3), x + saveWidth - 70, y + 255);
				g2.drawString("SCORE:" + String.valueOf(score3), xstats-(String.valueOf(score3).length()-1)*3, y + 270);
			}
			if (av3 >= 0 && av3 < avatars.length) {
				g2.drawImage(avatars[av3], x+10 , y3 + 35, 32, 32, null);
			}

			g2.setColor(Color.WHITE);
			g2.setFont(ImageTools.getZeldaFont(9));
			g2.drawString("tieni premuto C per visualizzare la classifica", 180, y + 300);
			g2.drawString("premi E per eliminare il salvataggio selezionato", 180, y + 330);
		} else {
			// Classifica con stream: esclude gli slot vuoti e ordina per punteggio decrescente.
			List<Profile> leaderBoard = gm.getProfileList().stream()
					.filter(profile -> !(profile.getNick().equals("NUOVA PARTITA")))
					.sorted(Comparator.comparingInt(Profile::getScore).reversed()).toList();

			g2.setColor(Color.WHITE);
			g2.setFont(ImageTools.getZeldaFont(18));
			g2.drawString("CLASSIFICA", 180, 60);
			g2.setFont(ImageTools.getZeldaFont(20));
			g2.drawString("NOME", 220, 100);
			g2.drawString("SCORE", 400, 100);

			for (int i = 0; i < leaderBoard.size(); i++) {

				g2.setColor(Color.WHITE);
				g2.setFont(ImageTools.getZeldaFont(18));
				g2.drawString(String.valueOf(i + 1) + ")", 180, (i * 50) + 140);

				g2.drawString(leaderBoard.get(i).getNick(), 220, (i * 50) + 140);
				g2.drawString(String.valueOf(leaderBoard.get(i).getScore()),
						220 + (leaderBoard.get(i).getNick().length() * 20), (i * 50) + 140);

			}

			repaint();
		}

	}

}