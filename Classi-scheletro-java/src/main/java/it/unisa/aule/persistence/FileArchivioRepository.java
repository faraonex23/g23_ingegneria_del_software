package it.unisa.aule.persistence;

import it.unisa.aule.model.Archivio;
import it.unisa.aule.service.ArchivioRepository;
import it.unisa.aule.service.PersistenzaException;
import java.nio.file.Path;

/**
 * @brief Implementazione di ArchivioRepository su file, con serializzazione Java.
 *
 * Il salvataggio scrive un file temporaneo nella stessa cartella e lo sostituisce
 * all'originale con Files.move e ATOMIC_MOVE.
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Scrive l'archivio sul file in modo atomico.
     * @param[in] a archivio da salvare.
     * @post il file contiene @p a, oppure è invariato in caso di errore.
     * @throws PersistenzaException se la scrittura o lo spostamento atomico non riescono.
     */
    @Override
    public void salva(Archivio a) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
