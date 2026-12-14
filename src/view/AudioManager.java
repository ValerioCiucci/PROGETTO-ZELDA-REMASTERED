package view;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import java.util.Observable;
import java.util.Observer;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

import model.GameEvent;
import model.GameState;
import model.MapLabel;

/**
 * Gestisce il comparto sonoro del gioco implementando i pattern Singleton e
 * {@link Observer}: si occupa della riproduzione in loop delle tracce musicali
 * di sottofondo in base allo stato e alla mappa attiva, nonché dell'esecuzione
 * degli effetti sonori legati agli eventi di gioco.
 *
 * @author Valerio Ciucci
 */
@SuppressWarnings("deprecation")
public class AudioManager implements Observer {
	Clip clip;
	String filename = "";

	GameState state;
	GameEvent event;
	private static AudioManager instance;

	/**
	 * Restituisce l'unica istanza condivisa di {@link AudioManager}, creandola
	 * qualora non sia stata ancora inizializzata (pattern Singleton).
	 *
	 * @return l'istanza univoca del gestore audio
	 */
	public static AudioManager getInstance() {
		if (instance == null) {
			instance = new AudioManager();
		}
		return instance;
	}

	/**
	 * Costruttore privato per impedire l'istanziazione diretta dall'esterno
	 * secondo il pattern Singleton.
	 */
	private AudioManager() {

	}

	/**
	 * Carica e avvia la riproduzione in loop continuo di una traccia musicale
	 * di sottofondo dal file specificato, evitando di riavviare l'audio se la
	 * stessa traccia è già attiva.
	 *
	 * @param filename percorso del file audio da riprodurre in loop
	 */
	public void play(String filename) {

		// Evita di riavviare la stessa traccia di sottofondo gia' in loop.
		if (!this.filename.equals(filename)) {
			this.filename = filename;

			try {

				InputStream in = new BufferedInputStream(new FileInputStream(filename));

				AudioInputStream audioIn = AudioSystem.getAudioInputStream(in);

				clip = AudioSystem.getClip();

				if (clip.isRunning()) {
					return;
				} else {

					clip.open(audioIn);

				

					clip.start();
					clip.loop(Clip.LOOP_CONTINUOUSLY);

				}

			} catch (FileNotFoundException e1) {
				e1.printStackTrace();
			} catch (IOException e1) {
				e1.printStackTrace();
			} catch (UnsupportedAudioFileException e1) {
				e1.printStackTrace();
			} catch (LineUnavailableException e1) {
				e1.printStackTrace();
			}
		}
	}

	/**
	 * Carica e riproduce una singola volta un effetto sonoro (Sound Effect)
	 * dal file specificato, registrando un listener per chiudere automaticamente
	 * la clip al termine dell'esecuzione.
	 *
	 * @param filename percorso del file audio dell'effetto sonoro
	 */
	public void playSA(String filename) {

		try {

			InputStream in = new BufferedInputStream(new FileInputStream(filename));

			AudioInputStream audioIn = AudioSystem.getAudioInputStream(in);

			Clip clip = AudioSystem.getClip();

			if (clip.isRunning()) {
				return;
			} else {

				clip.open(audioIn);
				FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

				// gainControl.setValue(-30.0f);
				clip.addLineListener(event -> {
					if (event.getType() == LineEvent.Type.STOP) {
						clip.close();
					}
				});

				clip.start();

			}

		} catch (FileNotFoundException e1) {
			e1.printStackTrace();
		} catch (IOException e1) {
			e1.printStackTrace();
		} catch (UnsupportedAudioFileException e1) {
			e1.printStackTrace();
		} catch (LineUnavailableException e1) {
			e1.printStackTrace();
		}
	}

	/**
	 * Interrompe la riproduzione della traccia musicale di sottofondo corrente.
	 */
	public void stop() {
		if(clip!=null)
		clip.stop();

	}

	/**
	 * Riceve gli aggiornamenti notificati dal modello osservato ({@link Observable})
	 * e gestisce il cambio delle musiche di sottofondo o la riproduzione degli
	 * effetti sonori in base al tipo di notifica ricevuta ({@link GameState},
	 * {@link GameEvent} o {@link MapLabel}).
	 *
	 * @param o   l'oggetto osservabile che ha inviato la notifica
	 * @param arg il parametro dell'evento o del nuovo stato notificato
	 */
	@Override
	public void update(Observable o, Object arg) {
		// Observer: il tipo di arg distingue stato, evento sonoro e cambio mappa.
		String filename = "";
		if (arg != null) {
			if (arg instanceof GameState) {

				state = (GameState) arg;

				switch (state) {
				case PLAYING:


					break;
				case PROFILE_SELECTION:
					filename = "audio/SelectScreen.wav";
					if (!this.filename.equals(filename))
						stop();

					play(filename);
					break;
				case TITLESCREEN:
					filename = "audio/TitleTheme.wav";

					play(filename);
					break;
				case PAUSE:
					filename = "audio/SelectScreen.wav";
					if (!this.filename.equals(filename))
						stop();

					play(filename);
					break;
				case GAME_OVER:
					filename = "audio/GameOver.wav";
					if (!this.filename.equals(filename))
						stop();

					play("audio/GameOver.wav");

					break;

				}

			} else if (arg instanceof GameEvent) {
				GameEvent event = (GameEvent) arg;
				switch (event) {
				case START_BUTTON:
					stop();
					playSA("audio/start.wav");
					break;

				case SELECT_SOUND:

					playSA("audio/selectSound.wav");
					break;
				case TYPING_SOUND:
					playSA("audio/TextTyping.wav");
					break;
				case ITEM_FOUND:
					playSA("audio/GotAnItem.wav");
					break;
				case HIT_ENEMY:
					playSA("audio/HitEnemy.wav");
					break;
				case SWORD_SLASH:
					playSA("audio/SwordSlash.wav");
					break;
				case KILL_ENEMY:
					playSA("audio/KillEnemy.wav");
					break;
				case RUPEE_FOUND:
					playSA("audio/GetRupee.wav");
					break;
				case LINK_DAMAGED:
					playSA("audio/LinkDamage.wav");

					break;
				case LINK_DIE:
					playSA("audio/LinkDie.wav");
					break;
				case GET_HEART:
					playSA("audio/GetHeart.wav");
					break;
				case BOW:
					playSA("audio/Bow.wav");
					break;
				case BOOMERANG:
					playSA("audio/Boomerang.wav");
					break;
				case SECRET_FOUND:
					playSA("audio/SecretFound.wav");
					break;
				case PRESSURE_PLATE:
					playSA("audio/pressure_plate.wav");
					break;
				case GANON_SPAWNED:
					playSA("audio/GanonAppears.wav");
					break;
				case GANON_DAMAGED:
					playSA("audio/BossHurt.wav");
					break;
				case GANON_KILLED:
					playSA("audio/BossScream3.wav");
					this.event = event;

					break;

				}

			} else if (arg instanceof MapLabel) {
				// La musica di mappa cambia solo durante la partita (PLAYING).
				MapLabel label = (MapLabel) arg;
				if (state == GameState.PLAYING) {
					switch (label) {
					case OVERWORLD:
						event=null;
						filename = "audio/OverworldTheme.wav";

						if (!this.filename.equals(filename))
							stop();
						play(filename);
						break;
					case DUNGEON:
						filename = "audio/DungeonTheme.wav";

						if (!this.filename.equals(filename))
							stop();
						play(filename);
						break;
					case SHOPMAP:
						filename = "audio/undertaleshop.wav";

						if (!this.filename.equals(filename))
							stop();
						play(filename);
						break;
					case TREASUREMAP:
						filename = "audio/treasureAsgore.wav";

						if (!this.filename.equals(filename))
							stop();
						play(filename);
						break;
					case BOSSBATTLEMAP:
						
						// Dopo la sconfitta di Ganon, nella stessa mappa parte il tema finale.
						if (event!=null && event == GameEvent.GANON_KILLED ) {
							filename = "audio/Ending.wav";
							if (!this.filename.equals(filename))
								stop();

							play(filename);
						} else {

							filename = "audio/GanonsLair.wav";

							if (!this.filename.equals(filename))
								stop();
							play(filename);

						}
						break;

					}
				}
			}

		

		}

	}
}