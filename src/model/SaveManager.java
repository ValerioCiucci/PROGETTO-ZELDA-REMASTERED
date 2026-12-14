package model;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Gestisce i profili utente su disco tramite serializzazione
 * Java in file {@code .ser} all'interno della cartella {@code saves}.
 * Fornisce metodi statici per salvare, caricare ed elencare tutti i profili disponibili.
 *
 * @author Valerio Ciucci
 */
public class SaveManager {

	private static final String SAVE_DIR = "saves";

	/**
	 * Salva su file serializzato il profilo specificato, creando la cartella
	 * dei salvataggi qualora non esista ancora
	 *
	 * @param profile il profilo da salvare su disco
	 */
	public static void saveProfile(Profile profile) {
		Path saveDir = Paths.get(SAVE_DIR);
		try {
			if (!Files.exists(saveDir)) {
				Files.createDirectories(saveDir);
			}
			// Serializzazione Java: l'intero Profile finisce nel file .ser omonimo.
			Path filePath = saveDir.resolve(profile.getNick() + ".ser");
			try (OutputStream os = Files.newOutputStream(filePath);
					ObjectOutputStream oos = new ObjectOutputStream(os)) {
				oos.writeObject(profile);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Rimuove il salvataggio associato al nickname del profilo indicato
	 *
	 * @param nickname nickname del profilo
	 */
	public static void deleteSave(String nickname) {
		Path filePath = Paths.get(SAVE_DIR, nickname + ".ser");
		try {
			if (Files.deleteIfExists(filePath)) {
				System.out.print("Salvataggio eliminato");
			} else {
				System.out.print("Errore");
			}
		} catch (IOException e) {
			System.out.print("Errore");
		}
	}

	/**
	 * Carica e deserializza da disco il profilo corrispondente al nickname indicato.
	 *
	 * @param nickname il nome del profilo da caricare
	 * @return l'oggetto {@link Profile} caricato, oppure {@code null} se il file non esiste o non è leggibile
	 */
	public static Profile loadProfile(String nickname) {
		Path filePath = Paths.get(SAVE_DIR, nickname + ".ser");
		try (InputStream is = Files.newInputStream(filePath);
				ObjectInputStream ois = new ObjectInputStream(is)) {
			return (Profile) ois.readObject();
		} catch (Exception e) {
			System.out.println("Profilo non trovato in:" + filePath);
			return null;
		}
	}

	/**
	 * Recupera tutti i profili salvati nella directory {@code saves} leggendo
	 * i file {@code .ser} tramite {@link Stream} e completa la lista con slot
	 * di default {@code "NUOVA PARTITA"} fino a raggiungere almeno 3 elementi.
	 *
	 * @return la lista dei profili caricati ed eventuali slot vuoti per nuove partite
	 */
	public static List<Profile> getAllProfiles() {
		List<Profile> profiles = new ArrayList<>();
		Path savePath = Paths.get(SAVE_DIR);
		if (!Files.exists(savePath)) {
			try {
				Files.createDirectories(savePath);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		// Stream sui file .ser: filtro per estensione, nickname ricavato
		// dal nome del file e caricamento di ciascun profilo.
		try (Stream<Path> stream = Files.list(savePath)) {
			profiles = stream
					.filter(path -> path.getFileName().toString().endsWith(".ser"))
					.map(path -> {
						String fileName = path.getFileName().toString();
						String nickname = fileName.substring(0, fileName.lastIndexOf('.'));
						return loadProfile(nickname);
					})
					.collect(Collectors.toList());
		} catch (IOException e) {
			e.printStackTrace();
			return new ArrayList<>();
		}
		while (profiles.size() < 3) {
			profiles.add(new Profile("NUOVA PARTITA", -1));
		}
		return profiles;
	}
}