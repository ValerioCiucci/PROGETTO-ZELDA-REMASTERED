package model;

import java.awt.Rectangle;
/**
 * Gestisce il rilevamento delle collisioni nel modello di gioco:
 * verifica l'impatto delle entità con i tile solidi, le collisioni tra
 * giocatore e nemici, i proiettili, gli attacchi con la spada e la raccolta degli oggetti.
 *
 * @author Valerio Ciucci
 */
public class CollisionChecker {

    private GameModel gm;
    /**
     * Costruttore del gestore delle collisioni
     *
     * @param gm il modello  del gioco
     */
    public CollisionChecker(GameModel gm) {
        this.gm = gm;
    }
    /**
     * Controlla se la posizione successiva dell'entità nella direzione corrente
     * collide con un tile solido o esce dai confini della mappa, attivando
     * in tal caso il flag di collisione
     *
     * @param entity l'entità di cui verifica la collisione con i tile
     */

  
    public void checkTile(EntityModel entity) {
        int entityLeftW = entity.x + entity.solidArea.x;
        int entityRightW = entity.x + entity.solidArea.x + entity.solidArea.width - 1;
        int entityTopW = entity.y + entity.solidArea.y;
        int entityBottomW = entity.y + entity.solidArea.y + entity.solidArea.height;

        int entityLeftCol = entityLeftW / TileManagerModel.tileSize;
        int entityRightCol = entityRightW / TileManagerModel.tileSize;
        int entityTopRow = entityTopW / TileManagerModel.tileSize;
        int entityBottomRow = entityBottomW / TileManagerModel.tileSize;
        
        if (gm.getMapModel().getMap().isEmpty() ||
                entityTopRow < 0 || entityBottomRow >= gm.getMapModel().getMap().size() ||
                entityLeftCol < 0 ||
                entityRightCol >= gm.getMapModel().getMap().get(entityTopRow).size() ||
                entityRightCol >= gm.getMapModel().getMap().get(entityBottomRow).size()) {
                entity.setCollisionOn(true);
                return;
            }
        int tileNum1, tileNum2;
        // Si controllano i due tile sul lato di movimento: l'hitbox può
        // trovarsi a cavallo di due tile adiacenti.

        switch (entity.getDirection().toLowerCase()) {
            case "up" -> {
                int nextTopRow = (entityTopW - entity.speed) / TileManagerModel.tileSize;
                if (nextTopRow < 0) {
                    entity.setCollisionOn(true);
                } else {
                    tileNum1 = (int) gm.getMapModel().getMap().get(nextTopRow).get(entityLeftCol);
                    tileNum2 = (int) gm.getMapModel().getMap().get(nextTopRow).get(entityRightCol);
                    if(entity instanceof PlayerModel)
                    gm.checkEntrance(tileNum1,nextTopRow);
                  
                    if (gm.getTileManager().isTileSolid(tileNum1,entity) || gm.getTileManager().isTileSolid(tileNum2,entity)) {
                        entity.setCollisionOn(true);
                    }
                }
            }
            case "down" -> {
                int nextBottomRow = (entityBottomW + entity.speed) / TileManagerModel.tileSize;
                if (nextBottomRow >= gm.getMapModel().getMap().size()-1) {
                    entity.setCollisionOn(true);
                } else {
                    tileNum1 = (int) gm.getMapModel().getMap().get(nextBottomRow).get(entityLeftCol);
                    tileNum2 = (int) gm.getMapModel().getMap().get(nextBottomRow).get(entityRightCol);
                    if(entity instanceof PlayerModel)

                    gm.checkEntrance(tileNum1,nextBottomRow);
                    if (gm.getTileManager().isTileSolid(tileNum1,entity) || gm.getTileManager().isTileSolid(tileNum2,entity)) {
                        entity.setCollisionOn(true);
                    }
                }
            }
            case "left" -> {
                int nextLeftCol = (entityLeftW - entity.speed) / TileManagerModel.tileSize;
                if (nextLeftCol < 0 || nextLeftCol>gm.getMapModel().getMap().get(entityTopRow).size() || nextLeftCol>gm.getMapModel().getMap().get(entityBottomRow).size()) {
                    entity.setCollisionOn(true);
                } else {
                    tileNum1 = (int) gm.getMapModel().getMap().get(entityTopRow).get(nextLeftCol);
                    tileNum2 = (int) gm.getMapModel().getMap().get(entityBottomRow).get(nextLeftCol);
                    if (gm.getTileManager().isTileSolid(tileNum1,entity) || gm.getTileManager().isTileSolid(tileNum2,entity)) {
                        entity.setCollisionOn(true);
                    }
                }
            }
            case "right" -> {
                int nextRightCol = (entityRightW + entity.speed) / TileManagerModel.tileSize;
                if (nextRightCol >= gm.getMapModel().getMap().get(entityTopRow).size()) {
                	entity.setCollisionOn(true);
              }else {
               
                    tileNum1 = (int) gm.getMapModel().getMap().get(entityTopRow).get(nextRightCol);
                    tileNum2 = (int) gm.getMapModel().getMap().get(entityBottomRow).get(nextRightCol);
                    if (gm.getTileManager().isTileSolid(tileNum1,entity) || gm.getTileManager().isTileSolid(tileNum2,entity)) {
                        entity.setCollisionOn(true);
                    }
              }}}
            
        }
    
    /**
     * Controlla se il giocatore è dentro l'area di un oggetto presente nella mappa attiva.
     *
     * @param player il modello del giocatore
     * @return l'oggetto con cui è avvenuta la collisione, oppure {@code null} se non c'è stata una collisione
     */
   
    public Item checkItem(PlayerModel player) {
        Rectangle playerBox = new Rectangle(
            player.x + player.solidArea.x,
            player.y + player.solidArea.y,
            player.solidArea.width,
            player.solidArea.height
        );

        for (Item item : gm.getMapItems()) {
            if (item != null) {
                Rectangle itemBox = new Rectangle(
                    item.getX() + item.getSolidArea().x,
                    item.getY() + item.getSolidArea().y,
                    item.getSolidArea().width,
                    item.getSolidArea().height
                );

                if (itemBox.intersects(playerBox)) {
                    return item;
                }
            }
        }
        return null;
    }

    /**
     * Verifica le collisioni tra l'entità specificata e le altre entità presenti
     * nella mappa nella posizione successiva del movimento, gestendo eventuale danno
     * e attivando il flag di collisione
     *
     * @param entityModel l'entità che sta effettuando il movimento
     */
    public void checkPlayerWithEnemies(EntityModel entityModel) {
    	int nextX = entityModel.x + entityModel.solidArea.x;
        int nextY = entityModel.y + entityModel.solidArea.y;
        
        switch (entityModel.getDirection()) {
            case "up" -> nextY -= entityModel.speed;
            case "down" -> nextY += entityModel.speed;
            case "left" -> nextX -= entityModel.speed;
            case "right" -> nextX += entityModel.speed;
        }

        // Hitbox anticipata di un passo nella direzione corrente: la
        // collisione scatta prima che le due aree si sovrappongano del tutto.
        Rectangle nextBox = new Rectangle(nextX, nextY, entityModel.solidArea.width, entityModel.solidArea.height);

        for (EntityModel entity : gm.getMapEntities()) {
        	String direction=entityModel.getDirection();
            if (entity != entityModel && !(entity instanceof Projectile) ) {
            	
                Rectangle entityBox = new Rectangle(
                    entity.getX() + entity.solidArea.x,
                    entity.getY() + entity.solidArea.y,
                    entity.solidArea.width,
                    entity.solidArea.height
                );

                if (nextBox.intersects(entityBox)) {
                	if(entity.type!=entityModel.type) {
                 
                   
                 if(entity instanceof PlayerModel player) {
                	player.startKnockback(direction);
                 
                		
                	player.takeDamage(entityModel.getDamage());
                	
                 }else if((entityModel instanceof PlayerModel player)){
                	 player.startKnockback(entity.getDirection());
                     
             		
                 	player.takeDamage(entity.getDamage());
                	 
                 }
                	}
                	
                	
                    entityModel.setCollisionOn(true);
                    if(direction.equals("left")) {
                 		entity.setLeft(true);
                 		entity.setRight(false);
                 		entity.setDown(false);
                 		entity.setUp(false);


                 	}
                 	else if(direction.equals("right")) {
                 		entity.setLeft(false);
                 		entity.setRight(true);
                 		entity.setDown(false);
                 		entity.setUp(false);
                 		

                 	}
                 	else if(direction.equals("down")) {
                 		entity.setLeft(false);
                 		entity.setRight(false);
                 		entity.setDown(true);
                 		entity.setUp(false);
                 		

                 	}
                 	else if(direction.equals("up")) {
                 		entity.setLeft(false);
                 		entity.setRight(false);
                 		entity.setDown(false);
                 		entity.setUp(true);
                 		

                 	}
                }
            }
        }
    }
    /**
     * Controlla se il proiettile è dentro la hitbox di un bersaglio valido
     * (nemici per i proiettili del giocatore, oppure il giocatore per i proiettili nemici),
     * applicando il danno e attivando la collisione del proiettile
     *
     * @param projectile il proiettile da controllare
     * @param type il tipo di proiettile lanciato
     * @param damage la quantità di danno inflitta all'impatto
     */

    public void checkProjectile(Projectile projectile,EntityType type,float damage) {
		 PlayerModel player= gm.getPlayerM();
		 String direction=projectile.getDirection();
    	 Rectangle projectileBox = new Rectangle(
    	            projectile.x + projectile.solidArea.x,
    	            projectile.y + projectile.solidArea.y,
    	            projectile.solidArea.width,
    	            projectile.solidArea.height
    	        );
    	 // I proiettili nemici colpiscono solo Link; gli altri colpiscono i mob.
    	 if(type!=EntityType.FIREBALL && type!=EntityType.GANON_FIREBALL) {
    	
    		 for (EntityModel mob : gm.getMapEntities()) {
               

                 if (!( mob instanceof PlayerModel) && !(mob instanceof Projectile)) {
                	 
                     Rectangle mobBox = new Rectangle(
                         mob.getX() + mob.solidArea.x,
                         mob.getY() + mob.solidArea.y,
                         mob.solidArea.width,
                         mob.solidArea.height
                     );

                     if (projectileBox.intersects(mobBox)) {
                    
                         mob.takeDamage(damage);
                         projectile.setCollisionOn(true);
                         if(direction.equals("left")) {
                     		mob.setLeft(true);
                     		mob.setRight(false);
                     		mob.setDown(false);
                     		mob.setUp(false);


                     	}
                     	else if(direction.equals("right")) {
                     		mob.setLeft(false);
                     		mob.setRight(true);
                     		mob.setDown(false);
                     		mob.setUp(false);
                     		

                     	}
                     	else if(direction.equals("down")) {
                     		mob.setLeft(false);
                     		mob.setRight(false);
                     		mob.setDown(true);
                     		mob.setUp(false);
                     		

                     	}
                     	else if(direction.equals("up")) {
                     		mob.setLeft(false);
                     		mob.setRight(false);
                     		mob.setDown(false);
                     		mob.setUp(true);
                     		

                     	}
                         
                     }
                 }
             }
    		 
    		 
    	 }
    	 else {
    		 direction=projectile.getDirection();
    		 Rectangle playerBox = new Rectangle(
    		            player.x + player.solidArea.x,
    		            player.y + player.solidArea.y,
    		            player.solidArea.width,
    		            player.solidArea.height
    		        );
    		 
    		 if(projectileBox.intersects(playerBox)) {
    			 player.takeDamage(damage);
                 projectile.setCollisionOn(true);
                 if(direction.equals("left")) {
             		player.setLeft(true);
             		player.setRight(false);
             		player.setDown(false);
             		player.setUp(false);


             	}
             	else if(direction.equals("right")) {
             		player.setLeft(false);
             		player.setRight(true);
             		player.setDown(false);
             		player.setUp(false);
             		

             	}
             	else if(direction.equals("down")) {
             		player.setLeft(false);
             		player.setRight(false);
             		player.setDown(true);
             		player.setUp(false);
             		

             	}
             	else if(direction.equals("up")) {
             		player.setLeft(false);
             		player.setRight(false);
             		player.setDown(false);
             		player.setUp(true);
             		

             	}
    			 
    		 }
    		 
    	 }
    	 
    	 
    	 
    	
    	
    	
    }

    /**
     * Verifica quali nemici rientrano nell'area d'attacco della spada
     * e applica loro il relativo danno
     *
     * @param attackArea hitbox della spada
     */
    public void checkSwordAttack(Rectangle attackArea) {
    	String direction=gm.getPlayerM().getDirection();
        for (EntityModel entity : gm.getMapEntities()) {
        	
        		
        	
            if ( entity instanceof MobModel) {
            	MobModel mob=(MobModel)entity;
                Rectangle entityBox = new Rectangle(
                	mob.getX() + mob.solidArea.x,
                    mob.getY() + mob.solidArea.y,
                    mob.solidArea.width,
                    mob.solidArea.height
                );

                if (attackArea.intersects(entityBox)) {
                	mob.takeDamage(1);
                	
                	if(direction.equals("left")) {
                		mob.setLeft(true);
                		mob.setRight(false);
                		mob.setDown(false);
                		mob.setUp(false);


                	}
                	else if(direction.equals("right")) {
                		mob.setLeft(false);
                		mob.setRight(true);
                		mob.setDown(false);
                		mob.setUp(false);
                		

                	}
                	else if(direction.equals("down")) {
                		mob.setLeft(false);
                		mob.setRight(false);
                		mob.setDown(true);
                		mob.setUp(false);
                		

                	}
                	else if(direction.equals("up")) {
                		mob.setLeft(false);
                		mob.setRight(false);
                		mob.setDown(false);
                		mob.setUp(true);
                		

                	}
                	
                	
                    
                }
            }
        }
    }
}