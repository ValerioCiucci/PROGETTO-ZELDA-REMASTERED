package view;

import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import model.GameModel;
import model.GameState;

/**
 * Finestra principale dell'applicazione che estende {@link JFrame} e implementa
 * il pattern {@link Observer}: gestisce il contenitore principale tramite
 * {@link CardLayout} per alternare le schermate del gioco (schermata del titolo,
 * selezione profilo e sessione di gioco), configura l'aspetto della finestra
 * (icona, cursore personalizzato trasparente, modalità a schermo intero) e
 * coordina il focus dei pannelli attivi.
 *
 * @author Valerio Ciucci
 */
@SuppressWarnings("deprecation")
public class MainFrame extends JFrame implements Observer {
	private CardLayout cardLayout;
	private JPanel container;
	private TitlePanel titlePanel;
	private ProfilePanel profilePanel;
	private boolean fullscreen = false;

	private GamePanel gamePanel;

	/**
	 * Riceve le notifiche di cambio stato dal modello osservato ({@link Observable})
	 * e cambia il pannello visualizzato nel {@link CardLayout} in base al nuovo
	 * {@link GameState} ({@code TITLESCREEN}, {@code PLAYING} o {@code PROFILE_SELECTION}),
	 * assegnando il focus al pannello corrispondente
	 *
	 * @param o   l'oggetto osservabile che ha inviato la notifica
	 * @param arg il nuovo stato del gioco ({@link GameState}) notificato dal modello
	 */
	@Override
	public void update(Observable o, Object arg) {
		if (arg != null) {
			if (arg instanceof GameState) {

				GameState state = (GameState) arg;

				// CardLayout: mostra la schermata dello stato e le assegna il focus.
				switch (state) {
				case TITLESCREEN:
					cardLayout.show(container, "TITLESCREEN");
					titlePanel.requestFocusInWindow();
					break;

				case PLAYING:
					cardLayout.show(container, "IN GAME");
					gamePanel.requestFocusInWindow();
					break;

				case PROFILE_SELECTION:
					cardLayout.show(container, "PROFILE");
					profilePanel.requestFocusInWindow();
					break;

				}

			}

		}

	}

	/**
	 * Costruttore della finestra principale: registra la finestra come observer del
	 * {@link GameModel}, inizializza il {@link CardLayout} e i pannelli principali
	 * ({@link TitlePanel}, {@link GamePanel} e {@link ProfilePanel}), imposta l'icona
	 * dell'applicazione, nasconde il cursore del mouse tramite un cursore trasparente
	 * e configura dimensione, titolo e visibilità del frame.
	 *
	 * @param model il modello  del gioco ({@link GameModel})
	 */
	public MainFrame(GameModel model) {

		model.addObserver(this);
		cardLayout = new CardLayout();
		container = new JPanel(cardLayout);
		gamePanel = new GamePanel(model);
		titlePanel = new TitlePanel(model);
		profilePanel = new ProfilePanel(model);

		container.add(titlePanel, "TITLESCREEN");
		container.add(gamePanel, "IN GAME");
		container.add(profilePanel, "PROFILE");
		BufferedImage Icon = ImageTools.loadImg("/titlescreen/zelda_icon.png");
		setIconImage(Icon);
		// Cursore trasparente: durante il gioco il puntatore del mouse resta nascosto.
		BufferedImage cursorImg = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Cursor blankCursor = Toolkit.getDefaultToolkit().createCustomCursor(cursorImg, new Point(0, 0), "blank cursor");
		this.setCursor(blankCursor);
		setTitle("JZelda Remastered");
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		setResizable(true);
		add(container);
		pack();
		setLocationRelativeTo(null);
		setVisible(true);

	}

	/**
	 * Attiva o disattiva la modalità a schermo intero
	 */
	public void toggleFullscreen() {
		fullscreen = !fullscreen;
		dispose();
		if (fullscreen) {
			setUndecorated(true);
			setExtendedState(JFrame.MAXIMIZED_BOTH);
		} else {
			setUndecorated(false);
			setExtendedState(JFrame.NORMAL);
			pack();
			setLocationRelativeTo(null);
		}

		setVisible(true);

	}

	/**
	 * Richiede l'aggiornamento del ciclo di animazione del giocatore all'interno
	 * del pannello di gioco ({@link GamePanel}).
	 */
	public void updateGamePanelAnimations() {
		gamePanel.updatePlayerAnimations();
	}

	/**
	 * Restituisce il pannello dedicato alla selezione e gestione dei profili.
	 *
	 * @return l'istanza di {@link ProfilePanel}
	 */
	public ProfilePanel getProfilePanel() {
		return profilePanel;

	}

	/**
	 * Restituisce il pannello grafico principale in cui si svolge il gameplay.
	 *
	 * @return l'istanza di {@link GamePanel}
	 */
	public GamePanel getGamePanel() {
		return gamePanel;
	}

	/**
	 * Restituisce il pannello della schermata iniziale del titolo.
	 *
	 * @return l'istanza di {@link TitlePanel}
	 */
	public TitlePanel getTitlePanel() {
		return titlePanel;
	}

}