package Main;


import javax.swing.JFrame;
import javax.swing.WindowConstants;

import controller.GameController;
import model.GameModel;
import view.GamePanel;
import view.MainFrame;

public class JZelda {
/**
 * Classe principale del progetto: dichiara e inizializza i componenti dell'architettura MVC (Model,View e Controller), e avvia il gioco
 * @author Valerio Ciucci
 */


	public static void main(String[] args) {

		GameModel model=new GameModel();
		
		
		MainFrame mainFrame=new MainFrame(model);
		GameController controller=new GameController(model,mainFrame);
		
		
		controller.start();





	}

}
