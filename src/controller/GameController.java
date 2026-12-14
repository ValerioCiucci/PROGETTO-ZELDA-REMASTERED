package controller;
import model.GameEvent;
import model.GameModel;
import model.GameState;
import model.SaveManager;
import view.GamePanel;
import view.MainFrame;

import java.util.Observer;

import javax.swing.Timer;

import view.AudioManager;

/**
 * Controller principale dell'architettura MVC di JZelda.
 * Collega il modello ({@link GameModel}) alle view ({@link MainFrame}),
 * registra gli Observer, gestisce il ciclo di aggiornamento tramite {@link Timer}
 * e traduce gli input da tastiera in azioni sul gioco.
 *
 * @author Valerio Ciucci
 */
@SuppressWarnings("deprecation")
public class GameController {
	
	private GameModel model;
	
	private Timer timer;
	private KeyHandler keyH;
	private MainFrame container;
	int keyCoolDown=0;
	int reverseKeyCoolDown=0;
	/**
	 * Costruttore del controller: associa il {@link KeyHandler} ai pannelli
	 * dell'interfaccia, registra gli Observer sul modello e inizializza il
	 * {@link Timer} principale che scandisce il ciclo di gioco ogni 25 ms.
	 *
	 * @param model il modello contenente stato e logica del gioco
	 * @param container la finestra principale contenente i pannelli grafici
	 */
	
	public GameController(GameModel model,MainFrame container) {
		this.model=model;
		this.container=container;
		 keyH=new KeyHandler(this.model);
		this.container.getGamePanel().addKeyListener(keyH);
		
		this.container.getTitlePanel().addKeyListener(keyH);
		this.container.getProfilePanel().addKeyListener(keyH);
		
		container.addKeyListener(keyH); 
		container.setFocusable(true);
		container.requestFocusInWindow();
	

		
		// Observer: pannelli, audio e sotto-view ricevono le notifiche
		// del modello e si aggiornano senza essere richiamati uno a uno.
		this.model.addObserver(container.getGamePanel());
		
		this.model.addObserver(container.getProfilePanel());


		this.model.addObserver(AudioManager.getInstance());
		this.model.addObserver(container.getGamePanel().getPlayerView());
		this.model.addObserver(container.getGamePanel().getGuideView());

		
	
		this.timer=new Timer(25,e->{
		
			// Game loop ogni 25 ms: prima si traducono gli input
			// correnti, poi si aggiorna il modello.
			Controls();
			
			model.update();
			
			switch(model.getGameState()) {
			
			case LOADING:
				container.getTitlePanel().loadingAnimation();
				
				
				break;
				
				

			}	
			// Il cooldown scende di un tick alla volta, così un tasto
			// tenuto premuto non ripete la stessa azione a ogni ciclo.
			if (keyCoolDown>0) {
				keyCoolDown--;
				
				
				
			}
			
			
			
		});
		
		
		
		
		}
	/**
	 * Avvia il gioco notificando agli Observer lo stato iniziale del modello
	 * e facendo partire il timer del game loop.
	 */
	public void start() {
		model.notifyState();
		timer.start();
		
	}
	
	/**
	 * Gestisce i controlli da tastiera in base allo stato corrente del gioco
	 * (schermata iniziale, selezione profilo, digitazione nome, partita attiva,
	 * pausa, game over e schermata guida),inclusa l'attivazione del fullscreen.
	 */
	public void Controls() {
		
		if(keyH.f11pressed) {
			
			container.toggleFullscreen();
			keyH.f11pressed=false;
			
		}
		
// Gli stessi flag di KeyHandler vengono tradotti in azioni diverse
// a seconda dello stato di gioco corrente.
switch(model.getGameState()) {
case PLAYING:
if(!model.getPlayerM().gotDamaged()) {
	model.getPlayerM().setUp((keyH.upPressed)? true:false);
	
	model.getPlayerM().setDown((keyH.downPressed)? true:false);

	model.getPlayerM().setLeft((keyH.leftPressed)? true:false);

	model.getPlayerM().setRight((keyH.rightPressed)? true:false);
}
	if (keyCoolDown==0) {
		if(keyH.checkFpressed()) {
	model.getPlayerM().setAttack(true);
	
	keyCoolDown=8;
		}
		else {
			model.getPlayerM().setAttack(false);

		}
	}

	
if(keyH.onePressed) {
	model.getPlayerM().setSelectedIndex(0);

}
else if(keyH.twoPressed) {
	model.getPlayerM().setSelectedIndex(1);
	
}
else if(keyH.threePressed) {
	model.getPlayerM().setSelectedIndex(2);
	
}
else if(keyH.fourPressed) {
	model.getPlayerM().setSelectedIndex(3);
	
}

	
	container.updateGamePanelAnimations();
	if(keyCoolDown==0) {
	if (keyH.pausePressed) {
		model.resetSelectedIndex();
		model.changeGameState(GameState.PAUSE);
		keyCoolDown=5;
	}
	}
	
	
	
	break;
case TITLESCREEN:
	
	if (keyH.startPressed) {
		
		
			

		
		if(keyCoolDown==0) {
		model.startEvent(GameEvent.START_BUTTON);
		keyCoolDown=10;
		}
		model.changeGameState(GameState.LOADING);
	
		}
	
		break;
	
case PROFILE_SELECTION: 
	model.loadAllProfiles();
	if(keyCoolDown==0) {
		model.resetTyped();
		if (keyH.upPressed) {
			
			model.selectNext();
			keyCoolDown=5;
		}
		else if(keyH.ePressed) {
			SaveManager.deleteSave(model.getProfileList().get(model.getSelectedIndex()).getNick());
			keyCoolDown=5;
		}
		else if(keyH.downPressed) {
			
			
			model.selectPrevious();
			keyCoolDown=5;

		}
		
		if(keyH.startPressed) {
			
			
			model.checkProfile();
			keyH.keyTyped='\n';
			keyH.startPressed=false;
		
		
		}
		
		if(keyH.cPressed) {
			
			
			model.setViewLeaderboard(true);
		

		}
		else {
			

			model.setViewLeaderboard(false);

		}
		
		
	}

		break;
case TYPING:
	if (keyH.isWriting) {
	model.type(keyH.keyTyped);
	keyH.isWriting=false;
	}
	if (keyH.backSpace) {
		if(keyCoolDown==0)

		model.removeLastChar();
		keyCoolDown=4;
		
	}
	
	if(keyH.startPressed) {
		
		
		model.saveProfile();
	
	}
	if(keyH.escPressed) {
		model.changeGameState(GameState.PROFILE_SELECTION);
		
	}
	
	
	break;
case GAME_OVER:
	
	if (keyH.upPressed) {
		if (keyCoolDown == 0)
			model.selectNext();
		keyCoolDown = 3;
	} else if (keyH.downPressed) {
		if (keyCoolDown == 0)
			model.selectPrevious();
		keyCoolDown = 3;
	}

	if (keyH.startPressed) {
		if (model.getSelectedIndex() == 0) {
			model.changeGameState(GameState.PROFILE_SELECTION);
			keyH.startPressed = false;
			keyCoolDown = 5;
		} else {
			System.exit(0);
		}
	}
	break;

case PAUSE:
	if (keyCoolDown == 0) {
		if (keyH.pausePressed) {
			model.changeGameState(GameState.PLAYING);
			keyCoolDown = 5;
		}
	}
	if (keyH.upPressed) {
		if (keyCoolDown == 0)
			model.selectNext();
		keyCoolDown = 3;
	} else if (keyH.downPressed) {
		if (keyCoolDown == 0)
			model.selectPrevious();
		keyCoolDown = 3;
	}

	if (keyH.startPressed) {
		if (model.getSelectedIndex() == 0) {
			if (keyCoolDown == 0) {
				model.saveProfile();
				keyCoolDown = 10;
			}
		} else if (model.getSelectedIndex() == 1) {
			model.changeGameState(GameState.PROFILE_SELECTION);
			keyCoolDown = 4;
		} else {
			System.exit(0);
		}
	}
	break;
case GUIDE:
	if(reverseKeyCoolDown>=0 &&!(model.getPlayerM().isTriforce()) ) {
		reverseKeyCoolDown++;
	}
	
	
	if (keyH.startPressed && keyCoolDown <= 0 && model.getPlayerM().isTriforce()) {
        model.resetSelectedIndex();
        model.saveProfile();
        model.changeGameState(GameState.PROFILE_SELECTION);
        keyH.startPressed = false;
        keyCoolDown = 30;
        
    }else if(reverseKeyCoolDown>=100 && !model.getPlayerM().isTriforce()) {
    	model.changeGameState(GameState.PLAYING);
    	reverseKeyCoolDown=0;
    	
    }
    
	
	
		break;
		
	

		
	

		
}}}

