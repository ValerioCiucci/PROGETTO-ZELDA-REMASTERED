package view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

/**
 * Classe di utilità per la manipolazione delle immagini: fornisce
 * metodi statici per il caricamento delle immagini da file, il ritaglio di
 * singoli fotogrammi dagli spritesheet, le trasformazioni geometriche
 * (ribaltamento orizzontale e verticale, rotazione di 90 gradi,
 * ridimensionamento centrato) e l'applicazione di filtri  per il
 * feedback visivo dei danni.
 *
 * @author Valerio Ciucci
 */
public class ImageTools {
	private static Font zeldaFont;
	// Caricamento una tantum del font pixel; in caso di errore si usa un font di ripiego.
static {
	try {
	    zeldaFont = Font.createFont(
	        Font.TRUETYPE_FONT,
	        ImageTools.class.getResourceAsStream("/PressStart2P.ttf")
	    );
	    GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(zeldaFont);
	} catch (Exception e) {
	    zeldaFont = new Font("Monospaced", Font.BOLD, 18);
	}
}
	/**
	 * Restituisce il font utilizzato nelle interfacce grafiche del progetto,
	 * ridimensionato alla dimensione richiesta.
	 *
	 * @param size dimensione del font
	 * @return il font alla dimensione richiesta
	 */
public static Font getZeldaFont(float size) { 
	return zeldaFont.deriveFont(size); 
	}

	/**
	 * Carica un'immagine dal percorso delle risorse specificato.
	 *
	 * @param path percorso relativo della risorsa immagine nel classpath
	 * @return l'oggetto {@link BufferedImage} caricato, oppure {@code null} in caso di errore di lettura
	 */
	public static BufferedImage loadImg(String path) {

		try {
			return ImageIO.read(ImageTools.class.getResourceAsStream(path));
		} catch (IOException e) {
			// Risorsa non leggibile: il chiamante riceve null.
			e.printStackTrace();
		}
		return null;

	}

	/**
	 * Ritaglia una sotto-immagine quadrata di dimensione standard (32x32 pixel)
	 * da uno spritesheet in base agli indici di colonna e riga.
	 *
	 * @param img l'immagine sorgente ({@link BufferedImage}) da ritagliare
	 * @param x   l'indice della colonna nella griglia dello spritesheet
	 * @param y   l'indice della riga nella griglia dello spritesheet
	 * @return la sotto-immagine ritagliata di dimensioni 32x32 pixel
	 */
	public static BufferedImage cutImage(BufferedImage img, int x, int y) {
		int tileSize = 32;
		return img.getSubimage(x * tileSize, y * tileSize, tileSize, tileSize);

	}

	/**
	 * Ritaglia una sotto-immagine quadrata di dimensione personalizzata da uno
	 * spritesheet in base agli indici di colonna e riga specificati
	 *
	 * @param img      l'immagine sorgente ({@link BufferedImage}) da ritagliare
	 * @param x        l'indice della colonna nella griglia dello spritesheet
	 * @param y        l'indice della riga nella griglia dello spritesheet
	 * @param tileSize la dimensione in pixel (larghezza e altezza) del riquadro da estrarre
	 * @return la sotto-immagine ritagliata di dimensioni {@code tileSize x tileSize}
	 */
	public static BufferedImage customCutImage(BufferedImage img, int x, int y, int tileSize) {

		return img.getSubimage(x * tileSize, y * tileSize, tileSize, tileSize);

	}

	/**
	 * Restituisce una copia dell'immagine specchiata lungo l'asse orizzontale.
	 *
	 * @param img l'immagine sorgente da ribaltare orizzontalmente
	 * @return una nuova {@link BufferedImage} ribaltata orizzontalmente
	 */
	public static BufferedImage flipHorizontal(BufferedImage img) {
		int w = img.getWidth();
		int h = img.getHeight();
		BufferedImage flipped = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = flipped.createGraphics();
		g.drawImage(img, w, 0, -w, h, null);
		g.dispose();
		return flipped;
	}

	/**
	 * Restituisce una copia dell'immagine specchiata lungo l'asse verticale.
	 *
	 * @param img l'immagine sorgente da ribaltare verticalmente
	 * @return una nuova {@link BufferedImage} ribaltata verticalmente
	 */
	public static BufferedImage flipVertical(BufferedImage img) {
		int w = img.getWidth();

		int h = img.getHeight();
		BufferedImage flipped = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = flipped.createGraphics();
		g.drawImage(img, 0, w, w, -h, null);
		g.dispose();
		return flipped;
	}

	/**
	 * Ruota l'immagine di 90 gradi in senso orario invertendone larghezza e altezza.
	 *
	 * @param img l'immagine sorgente da ruotare
	 * @return una nuova {@link BufferedImage} ruotata di 90 gradi
	 */
	public static BufferedImage rotate90degrees(BufferedImage img) {
		int w = img.getWidth();
		int h = img.getHeight();
		BufferedImage rotated = new BufferedImage(h, w, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = rotated.createGraphics();
		g2.translate(h, 0);
		g2.rotate(Math.toRadians(90));
		g2.drawImage(img, 0, 0, null);
		g2.dispose();
		return rotated;
	}

	/**
	 * Applica un filtro rosso semitrasparente sui pixel opachi
	 * dell'immagine mediante composizione {@link AlphaComposite#SrcAtop}, utilizzata
	 * per segnalare visivamente quando un'entità subisce danno.
	 *
	 * @param img l'immagine sorgente da colorare
	 * @return una nuova {@link BufferedImage} con la tinta rossa applicata
	 */
	public static BufferedImage redColor(BufferedImage img) {
		BufferedImage res = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = res.createGraphics();
		g.drawImage(img, 0, 0, null);
		g.setComposite(AlphaComposite.SrcAtop);
		g.setColor(new Color(255, 0, 0, 128));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		g.dispose();
		return res;
	}

	/**
	 * Ridimensiona l'immagine secondo il fattore di scala specificato mantenendola
	 * centrata all'interno di un'immagine delle stesse dimensioni originali.
	 *
	 * @param img   l'immagine sorgente da ridimensionare
	 * @param scale il fattore moltiplicativo di scala da applicare
	 * @return una nuova {@link BufferedImage} contenente lo sprite ridimensionato al centro
	 */
	public static BufferedImage scaleCentered(BufferedImage img, double scale) {
		int w = img.getWidth();
		int h = img.getHeight();
		int newW = (int) (w * scale);
		int newH = (int) (h * scale);
		int offsetX = (w - newW) / 2;
		int offsetY = (h - newH) / 2;

		BufferedImage scaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = scaled.createGraphics();
		g2.drawImage(img, offsetX, offsetY, newW, newH, null);
		g2.dispose();
		return scaled;
	}

}