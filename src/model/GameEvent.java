package model;

/**
 * Enum che definisce tutti gli eventi di gioco notificabili dal modello
 * agli observer (come la view e il gestore audio): comprende interazioni con
 * l'interfaccia e i salvataggi, azioni di combattimento, raccolta di oggetti,
 * attivazione di meccanismi ambientali e fasi dello scontro con il boss Ganon.
 *
 * @author Valerio Ciucci
 */
public enum GameEvent {
	START_BUTTON, SELECT_SOUND, TYPING_SOUND, ITEM_FOUND, HIT_ENEMY, SWORD_SLASH, KILL_ENEMY,
	RUPEE_FOUND, LINK_DAMAGED, LINK_DIE, GET_HEART, BOW, BOOMERANG,
	SECRET_FOUND, PRESSURE_PLATE, GANON_SPAWNED, GANON_DAMAGED, GANON_KILLED, SWORD_FOUND, FIRSTSTART, GAMESAVED, GAMENOTSAVED
}