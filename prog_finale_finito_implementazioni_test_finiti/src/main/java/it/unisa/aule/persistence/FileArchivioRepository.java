package it.unisa.aule.persistence;

import it.unisa.aule.model.Archivio;
import it.unisa.aule.service.ArchivioRepository;
import it.unisa.aule.service.PersistenzaException;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/**
 * @brief Implementazione di ArchivioRepository su file, con serializzazione Java.
 *
 * Il salvataggio scrive un file temporaneo nella stessa cartella e lo sostituisce
 * all'originale con Files.move e ATOMIC_MOVE.
 *
 * Gli stream seguono il pattern Decorator di java.io: il node stream sul file
 * (FileInputStream / FileOutputStream) è avvolto da un BufferedInputStream /
 * BufferedOutputStream e poi da un ObjectInputStream / ObjectOutputStream.
 * Ogni anello della catena è dichiarato come risorsa del try-with-resources: le risorse
 * sono chiuse in ordine inverso e il file viene chiuso anche se un costruttore fallisce.
 */
public class FileArchivioRepository implements ArchivioRepository {

    private final Path percorso;

    /**
     * @brief Crea il repository.
     * @param[in] percorso percorso del file di archivio, non nullo.
     */
    public FileArchivioRepository(Path percorso) {
        this.percorso = percorso;
    }

    /**
     * @brief Legge l'archivio dal file.
     * @return l'archivio letto, oppure un archivio vuoto se il file non esiste.
     * @post il file non è modificato.
     * @throws PersistenzaException se il file è illeggibile o non contiene un Archivio.
     */
    @Override
    public Archivio carica() {
        if (!Files.exists(percorso)) {
            return new Archivio();
        }
        Object letto;
        // Ogni stream è una risorsa separata: se il costruttore di ObjectInputStream fallisce
        // (file corrotto), il FileInputStream già aperto viene comunque chiuso.
        try (FileInputStream file = new FileInputStream(percorso.toFile());
             BufferedInputStream buffer = new BufferedInputStream(file);
             ObjectInputStream in = new ObjectInputStream(buffer)) {
            letto = in.readObject();
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            throw new PersistenzaException("Impossibile leggere l'archivio " + percorso, e);
        }
        if (!(letto instanceof Archivio)) {
            throw new PersistenzaException("Il file " + percorso + " non contiene un archivio", null);
        }
        return (Archivio) letto;
    }

    /**
     * @brief Scrive l'archivio sul file in modo atomico.
     * @param[in] a archivio da salvare.
     * @post il file contiene @p a, oppure è invariato in caso di errore.
     * @throws PersistenzaException se la scrittura o lo spostamento atomico non riescono.
     */
    @Override
    public void salva(Archivio a) {
        Objects.requireNonNull(a, "a");
        Path cartella = percorso.toAbsolutePath().getParent();
        Path temporaneo = null;
        try {
            Files.createDirectories(cartella);
            temporaneo = Files.createTempFile(cartella, percorso.getFileName().toString(), ".tmp");
            try (FileOutputStream file = new FileOutputStream(temporaneo.toFile());
                 BufferedOutputStream buffer = new BufferedOutputStream(file);
                 ObjectOutputStream out = new ObjectOutputStream(buffer)) {
                out.writeObject(a);
            }
            Files.move(temporaneo, percorso, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            eliminaSilenziosamente(temporaneo);
            throw new PersistenzaException("Impossibile salvare l'archivio " + percorso, e);
        }
    }

    /**
     * @brief Rimuove il file temporaneo rimasto dopo un salvataggio fallito.
     *
     * Un errore in questa fase non deve nascondere quello originale, quindi viene ignorato.
     * @param[in] temporaneo file da rimuovere, oppure null.
     */
    private static void eliminaSilenziosamente(Path temporaneo) {
        if (temporaneo == null) {
            return;
        }
        try {
            Files.deleteIfExists(temporaneo);
        } catch (IOException ignorata) {
            // il file temporaneo resta, ma l'archivio originale è intatto
        }
    }
}
