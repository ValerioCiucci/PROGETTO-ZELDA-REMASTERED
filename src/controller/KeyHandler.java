package controller;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import model.GameModel;
import view.AudioManager;

/**
 * Gestore degli input da tastiera (e predisposizione per eventi del mouse) nel
 * package controller. Implementa {@link KeyListener} 
 * mantenendo lo stato booleano dei tasti premuti e l'ultimo carattere digitato
 * per {@link GameController}.
 *
 * @author Valerio Ciucci
 */
public class KeyHandler implements KeyListener {
	public boolean upPressed, downPressed, leftPressed, rightPressed, attackPressed, startPressed, backSpace, isWriting,
			pausePressed, f11pressed, escPressed, onePressed, twoPressed, threePressed, fheld, fourPressed,
			cPressed,ePressed = false;
	public char keyTyped;
	GameModel model;

	/**
	 * Costruttore del gestore degli input.
	 *
	 * @param model il modello di gioco associato
	 */

	public KeyHandler(GameModel model) {

		this.model = model;

	}

	/**
	 * Cattura il carattere digitato dall'utente durante l'inserimento di testo
	 * (escludendo invio, backspace ed esc) e aggiorna i relativi flag di scrittura.
	 *
	 * @param e l'evento di digitazione da tastiera
	 */
	@Override
	public void keyTyped(KeyEvent e) {
		if ((e.getKeyChar() != '\n') && (e.getKeyChar() != '\b') && (e.getKeyChar() != '\u001B')) {
			isWriting = true;
			if (isWriting) {

				keyTyped = e.getKeyChar();

			}
		}

	}

	/**
	 * Gestisce la pressione dei tasti di controllo (movimento WASD, attacco F,
	 * selezione slot 1-4, pausa P, conferma Invio, cancellazione Backspace,
	 * classifica C, uscita Esc e fullscreen F11) attivando i relativi flag.
	 *
	 * @param e l'evento di pressione del tasto
	 */
	@Override
	public void keyPressed(KeyEvent e) {
		int code = e.getKeyCode();

		
		if (code == KeyEvent.VK_1) {

			onePressed = true;

		}
		if (code == KeyEvent.VK_2) {

			twoPressed = true;

		}
		if (code == KeyEvent.VK_3) {

			threePressed = true;

		}
		if (code == KeyEvent.VK_4) {

			fourPressed = true;

		}

		// fheld blocca la ripetizione automatica di F: un solo attacco
		// finché il tasto non viene rilasciato.
		if (code == KeyEvent.VK_F) {
			if (!fheld) {
				fheld = true;
				attackPressed = true;

			}
		}
		if (code == KeyEvent.VK_ESCAPE) {
			escPressed = true;

		}
		if (code == KeyEvent.VK_W) {
			upPressed = true;

		}
		if (code == KeyEvent.VK_E) {
			ePressed = true;

		}
		if (code == KeyEvent.VK_A) {
			leftPressed = true;

		}

		if (code == KeyEvent.VK_S) {
			downPressed = true;

		}
		if (code == KeyEvent.VK_C) {
			cPressed = true;

		}
		if (code == KeyEvent.VK_D) {
			rightPressed = true;

		}
		if (code == KeyEvent.VK_ENTER) {

			startPressed = true;

		}
		if (code == KeyEvent.VK_BACK_SPACE) {
			backSpace = true;
		}
		if (code == KeyEvent.VK_P) {
			pausePressed = true;

		}
		if (code == KeyEvent.VK_F11) {
			f11pressed = true;

		}

	}

	/**
	 * Gestisce il rilascio dei tasti di controllo resettando i relativi flag
	 * booleani.
	 *
	 * @param e l'evento di rilascio del tasto
	 */
	@Override
	public void keyReleased(KeyEvent e) {
		int code = e.getKeyCode();
		if (code == KeyEvent.VK_F11) {
			f11pressed = false;

		}
		if (code == KeyEvent.VK_4) {

			fourPressed = false;

		}
		if (code == KeyEvent.VK_E) {
			ePressed = false;

		}
		if (code == KeyEvent.VK_ESCAPE) {
			escPressed = false;

		}
		if (code == KeyEvent.VK_W) {
			upPressed = false;

		}
		if (code == KeyEvent.VK_P) {
			pausePressed = false;

		}
		if (code == KeyEvent.VK_C) {
			cPressed = false;

		}
		if (code == KeyEvent.VK_A) {
			leftPressed = false;

		}
		if (code == KeyEvent.VK_S) {
			downPressed = false;

		}
		if (code == KeyEvent.VK_D) {
			rightPressed = false;

		}

		if (code == KeyEvent.VK_F) {

			fheld = false;

		}
		if (code == KeyEvent.VK_BACK_SPACE) {
			backSpace = false;
		}

		if (code == KeyEvent.VK_ENTER) {

			startPressed = false;

		}
		if (code == KeyEvent.VK_1) {

			onePressed = false;

		}
		if (code == KeyEvent.VK_2) {

			twoPressed = false;

		}
		if (code == KeyEvent.VK_3) {

			threePressed = false;

		}

	}

	/**
	 * Verifica se il tasto di attacco (F) è stato premuto e consuma l'evento
	 * riportando il flag a {@code false} per evitare ripetizioni continue.
	 *
	 * @return true se l'attacco è stato appena attivato, false altrimenti
	 */
	public boolean checkFpressed() {
		if (attackPressed) {
			attackPressed = false;
			return true;

		}
		return false;
	}

}
