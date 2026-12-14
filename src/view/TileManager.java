package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import model.GameModel;
import model.TileManagerModel;

/**
 * Gestisce il caricamento e il rendering grafico dei tile della
 * mappa di gioco: ritaglia i singoli sprite dal tileset {@code /tiles/tiles.png}
 * organizzandoli per tipologia ambientale (terreni percorribili, pareti rocciose,
 * acqua, altopiani, vegetazione e dungeon), rimappa gli identificativi logici o
 * di spawn ai rispettivi riferimenti visivi e disegna esclusivamente i tile
 * visibili all'interno dell'inquadratura corrente della telecamera.
 *
 * @author Valerio Ciucci
 */
public class TileManager {
	GameModel gm;
	EntityView entity;

	public BufferedImage[] tile = new BufferedImage[130];

	/**
	 * Costruttore del gestore grafico dei tile: associa il componente al
	 * modello principale del gioco {@link GameModel} e carica in memoria tutte
	 * le immagini dei tile tramite {@link #getTileImage()}.
	 *
	 * @param gm il modello principale del gioco
	 */
	public TileManager(GameModel gm) {
		this.gm = gm;
		getTileImage();
	}

	/**
	 * Carica il foglio sprite {@code /tiles/tiles.png} e popola l'array
	 * {@code tile} ritagliando i tile 16x16 pixel; alcuni tile speculari sono
	 * ottenuti ribaltando quelli gia' caricati con {@link ImageTools}.
	 */
	public void getTileImage() {
		try {
			BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/tiles/tiles.png"));

			
			// ============================================================
			tile[0]  = image.getSubimage(6 * 16, 7 * 16, 16, 16);   // Sabbia base
			tile[1]  = image.getSubimage(8 * 16, 7 * 16, 16, 16);   // Sabbia variante sasso 1
			tile[2]  = image.getSubimage(9 * 16, 7 * 16, 16, 16);   // Sabbia variante sasso 2
			tile[3]  = image.getSubimage(7 * 16, 7 * 16, 16, 16);   // Sabbia variante ciottoli
			tile[4]  = image.getSubimage(2 * 16, 2 * 16, 16, 16);   // Sabbia con ombra parete
			tile[5]  = image.getSubimage(11 * 16, 0 * 16, 16, 16);  // Prato
			tile[6]  = image.getSubimage(6 * 16, 0 * 16, 16, 16);   // Raccordo bordo prato
			tile[7]  = image.getSubimage(4 * 16, 2 * 16, 16, 16);   // Quadrato nero / raccordo base
			tile[15] = image.getSubimage(1 * 16, 2 * 16, 16, 16);   // Prato+sabbia
			tile[19] = image.getSubimage(7 * 16, 4 * 16, 16, 16);   // Pavimento  Ganon
			
			
			
			tile[20] = image.getSubimage(11 * 16, 1 * 16, 16, 16);  // Roccia piena verticale
			tile[22] = image.getSubimage(4 * 16, 1 * 16, 16, 16);   // Pendio basso-sinistra
			tile[23] = image.getSubimage(10 * 16, 2 * 16, 16, 16);  // Roccia/pendio variante
			tile[24] = image.getSubimage(15 * 16, 3 * 16, 16, 16);  // Pendio diagonale sinistro
			tile[25] = ImageTools.flipHorizontal(tile[24]);          // Pendio diagonale destro
			tile[26] = image.getSubimage(6 * 16, 2 * 16, 16, 16);   // Muro / pendio diagonale
			tile[29] = image.getSubimage(8 * 16, 8 * 16, 16, 16);   // Costa bordo alto
			tile[30] = image.getSubimage(14 * 16, 8 * 16, 16, 16);  // Costa angolo alto-dx
			tile[31] = image.getSubimage(6 * 16, 9 * 16, 16, 16);   // Costa bordo sx
			tile[32] = image.getSubimage(9 * 16, 9 * 16, 16, 16);   // Acqua profonda
			tile[33] = image.getSubimage(14 * 16, 9 * 16, 16, 16);  // Costa bordo DX
			tile[34] = image.getSubimage(7 * 16, 11 * 16, 16, 16);  // Costa angolo basso-sx
			tile[35] = image.getSubimage(8 * 16, 11 * 16, 16, 16);  // Costa bordo basso
			tile[36] = image.getSubimage(13 * 16, 11 * 16, 16, 16); // Costa angolo basso-dx
			tile[37] = image.getSubimage(1 * 16, 16 * 16, 16, 16);  // Riva sabbia-acqua alto-sx
			tile[38] = image.getSubimage(3 * 16, 16 * 16, 16, 16);  // Riva sabbia-acqua verticale SX
			tile[39] = image.getSubimage(9 * 16, 8 * 16, 16, 16);  // Riva sabbia-acqua orizzontale

		
			tile[40] = image.getSubimage(1 * 16, 0 * 16, 16, 16);   // Cima piana orizzontale
			tile[41] = image.getSubimage(2 * 16, 0 * 16, 16, 16);   // Cima piana variante
			tile[42] = image.getSubimage(0 * 16, 3 * 16, 16, 16);   // Cima arrotondata destra
			tile[43] = ImageTools.flipHorizontal(tile[42]);          // Cima arrotondata sinistra
			tile[44] = image.getSubimage(3 * 16, 0 * 16, 16, 16);   // Cima arrotondata sinistra alt
			tile[45] = image.getSubimage(1 * 16, 6 * 16, 16, 16);   // Pianoro liscio base
			tile[46] = image.getSubimage(2 * 16, 6 * 16, 16, 16);   // Pianoro variante sassi A
			tile[47] = image.getSubimage(3 * 16, 6 * 16, 16, 16);   // Pianoro variante sassi B
			tile[48] = image.getSubimage(4 * 16, 6 * 16, 16, 16);   // Pianoro variante sassi C
			tile[49] = image.getSubimage(11 * 16, 5 * 16, 16, 16);  // Raccordo angolo interno SX
			tile[50] = ImageTools.flipHorizontal(tile[49]);          // Raccordo angolo interno DX
			tile[51] = image.getSubimage(4 * 16, 4 * 16, 16, 16);   // Raccordo bordo verticale SX
			tile[52] = ImageTools.flipHorizontal(tile[51]);          // Raccordo bordo verticale DX
			tile[53] = image.getSubimage(2 * 16, 3 * 16, 16, 16);   // Raccordo variante A
			tile[54] = image.getSubimage(5 * 16, 0 * 16, 16, 16);   // Raccordo variante B
			tile[55] = image.getSubimage(10 * 16, 7 * 16, 16, 16);  // Ingresso grotta
			tile[57] = image.getSubimage(15 * 16, 28 * 16, 16, 16);  // Porta 
			tile[58] = image.getSubimage(14 * 16, 25 * 16, 16, 16);  // ingresso boss
			tile[59] = image.getSubimage(13 * 16, 25 * 16, 16, 16);  // arco dungeon sx

			
			tile[60] = image.getSubimage(13 * 16, 4 * 16, 16, 16);  // Albero  base
			tile[61] = image.getSubimage(2 * 16, 24 * 16, 16, 16);  // arco dungeon alto-SX
			tile[62] = image.getSubimage(3 * 16, 24 * 16, 16, 16);  // arco dungeon centro
			tile[63] = image.getSubimage(4 * 16, 24 * 16, 16, 16);  // arco dungeon alto-DX
			tile[64] = image.getSubimage(3 * 16, 25 * 16, 16, 16);  // Pilastro albero dungeon SX
			tile[65] = image.getSubimage(4 * 16, 25 * 16, 16, 16);  // Portale nero dungeon (ingresso)
			tile[66] = image.getSubimage(5 * 16, 25 * 16, 16, 16);  // Pilastro albero dungeon DX
			tile[67] = image.getSubimage(10 * 16, 6 * 16, 16, 16);  // Statua 
			tile[68] = image.getSubimage(12 * 16, 6 * 16, 16, 16);  // Lapide 
			tile[69] = image.getSubimage(14 * 16, 4 * 16, 16, 16);  // Masso singolo
			tile[70] = image.getSubimage(7 * 16, 6 * 16, 16, 16);   // Albero verde variante
			tile[71] = image.getSubimage(6 * 16, 5 * 16, 16, 16);   // Cespuglio basso foresta
			tile[72] = image.getSubimage(7 * 16, 2 * 16, 16, 16);   // Muro dungeon variante
			tile[73] = image.getSubimage(3 * 16, 7 * 16, 16, 16);   // Muro  crepato
			tile[74] = image.getSubimage(3 * 16, 26 * 16, 16, 16);  // Colonna SX
			tile[75] = image.getSubimage(6 * 16, 26 * 16, 16, 16);  // Colonna  DX
			tile[77] = image.getSubimage(11 * 16, 25 * 16, 16, 16); // Statua gargoyle
			tile[78] = image.getSubimage(10 * 16, 4 * 16, 16, 16);  // Vuoto nero esterno alle mura
			tile[86] = image.getSubimage(14 * 16, 11 * 16, 16, 16);  // Porta a sbarre arena boss
			tile[80] = image.getSubimage(15 * 16, 25 * 16, 16, 16);  // ingresso boss
			tile[81] = image.getSubimage(9 * 16, 24 * 16, 16, 16);  // ingresso boss
			tile[82] = image.getSubimage(8 * 16, 24 * 16, 16, 16);  // ingresso boss
			tile[83] = image.getSubimage(10 * 16, 24 * 16, 16, 16);  // ingresso boss
			tile[84] = image.getSubimage(10 * 16, 9 * 16, 16, 16);  // ingresso boss
			tile[87] = image.getSubimage(11 * 16, 6 * 16, 16, 16);  // Porta a sbarre arena boss
			tile[111] = ImageTools.flipVertical(tile[41]);  // Porta a sbarre arena boss
			tile[112] = ImageTools.flipVertical(tile[42]);  // Porta a sbarre arena boss
			tile[113] = ImageTools.flipVertical(tile[43]);  // Porta a sbarre arena boss
			tile[114] = ImageTools.flipHorizontal(tile[61]);  // Porta a sbarre arena boss
			tile[115] = image.getSubimage(14 * 16, 26 * 16, 16, 16);  // Porta a sbarre arena boss
			tile[116] = ImageTools.flipVertical(tile[43]);  // Porta a sbarre arena boss
			tile[117] = ImageTools.flipVertical(tile[44]);  // Porta a sbarre arena boss
			tile[118] = ImageTools.flipHorizontal(tile[44]);  // Porta a sbarre arena boss
			tile[119] = ImageTools.flipHorizontal(ImageTools.flipVertical(tile[44]));  // Porta a sbarre arena boss
			tile[120] = image.getSubimage(0 * 16, 7 * 16, 16, 16);  // Porta a sbarre arena boss
			tile[121] = ImageTools.flipVertical(tile[49]);   // Porta a sbarre arena boss
			tile[122] = ImageTools.flipVertical(tile[50]);   // Porta a sbarre arena boss
			tile[92] = image.getSubimage(7 * 16, 5 * 16, 16, 16);   // Totem teschio / demone

		

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	

	/**
	 * Disegna sulla tela i tile visibili della mappa corrente:
	 * calcola le coordinate a schermo sottraendo l'offset della telecamera,
	 * salta i tile fuori dall'inquadratura e rimappa gli identificativi logici
	 * o di spawn sul tile grafico corrispondente prima del rendering.
	 *
	 * @param g2 tela {@link Graphics2D} su cui effettuare il disegno
	 */
	public void draw(Graphics2D g2) {
		int cameraX = gm.getCameraManager().getCameraX();
		int cameraY = gm.getCameraManager().getCameraY();

		for (int i = 0; i < gm.getMapModel().getMap().size(); i++) {
			for (int y = 0; y < gm.getMapModel().getMap().get(i).size(); y++) {

				int worldX = y * TileManagerModel.tileSize;
				int worldY = i * TileManagerModel.tileSize;

				int screenX = worldX - cameraX;
				int screenY = worldY - cameraY;

				// Culling: disegna solo i tile che intersecano l'area visibile.
				if (screenX + TileManagerModel.tileSize > 0 && screenX < TileManagerModel.tileSize * 16 &&
					screenY + TileManagerModel.tileSize > 0 && screenY < TileManagerModel.tileSize * 10) {

					int tileIndex = (int) gm.getMapModel().getMap().get(i).get(y);
					

					// Id logici/di spawn diversi possono condividere lo stesso tile visivo.
					switch (tileIndex) {
					
						case 16:
						case 21:
						case 85:
							tileIndex = 0;
							break;

						
						case 10:
							tileIndex = 5;
							break;
						case 91:
							tileIndex=19;
						break;
						case 125:
							tileIndex=72;
							break;
						case 8:
						case 88:
						case 9:
						case 11:
						case 12:
						case 13:
						case 14:
						case 17:
						case 18:
						case 27:
						case 28:
						case 89:
						case 90:
						case 93:
						case 94:
						case 95:
						
							tileIndex = 7;
							break;
						case 124:
						case 56:
							tileIndex = 55;
							break;		
						case 123:
							tileIndex = 84;
							break;

					}

					if (tileIndex >= 0 && tileIndex < tile.length && tile[tileIndex] != null) {
						


						g2.drawImage(tile[tileIndex], screenX, screenY, TileManagerModel.tileSize, TileManagerModel.tileSize, null);
					}
				}
			}
		}
	}

	
}