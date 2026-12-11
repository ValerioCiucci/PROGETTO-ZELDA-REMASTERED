package model;

/**
 * Enum che definisce i possibili stati del ciclo di vita del gioco:
 * comprende la schermata iniziale, la selezione e la creazione dei profili
 * di salvataggio, le fasi di caricamento e di gioco attivo, la pausa,
 * la schermata di sconfitta e la sezione dedicata alla guida.
 *
 * @author Valerio Ciucci
 */
public enum GameState {
	TITLESCREEN, PROFILE_SELECTION, PLAYING, LOADING, TYPING, PAUSE, GAME_OVER, GUIDE
}