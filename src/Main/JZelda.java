package Main;


import javax.swing.JFrame;
import javax.swing.WindowConstants;

import controller.GameController;
import model.GameModel;
import view.GamePanel;
import view.MainFrame;

/**
 * Classe principale di JZelda e punto di ingresso dell'applicazione.
 * Crea i componenti dell'architettura MVC (Model, View e Controller)
 * e ne avvia il funzionamento tramite il controller.
 *
 * @author Valerio Ciucci
 */
public class JZelda {
	/**
	 * Avvia il gioco creando prima il modello, poi la finestra principale
	 * (View) e infine il controller che li collega.
	 *
	 * @param args argomenti da riga di comando, non utilizzati
	 */


	public static void main(String[] args) {

		GameModel model=new GameModel();
		
		
		// La View riceve il modello e il controller riceve entrambi:
		// è questo passaggio che collega le tre parti dell'MVC.
		MainFrame mainFrame=new MainFrame(model);
		GameController controller=new GameController(model,mainFrame);
		
		
		controller.start();





	}

}
