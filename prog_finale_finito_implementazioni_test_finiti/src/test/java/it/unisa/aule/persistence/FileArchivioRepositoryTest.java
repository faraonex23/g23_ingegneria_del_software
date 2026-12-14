package it.unisa.aule.persistence;

import static it.unisa.aule.Fixture.AULA_P1;
import static it.unisa.aule.Fixture.LUNEDI;
import static it.unisa.aule.Fixture.ROSSI;
import static it.unisa.aule.Fixture.intervallo;
import static it.unisa.aule.Fixture.prenotazione;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.aule.model.Archivio;
import it.unisa.aule.model.Prenotazione;
import it.unisa.aule.model.Serie;
import it.unisa.aule.service.PersistenzaException;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * @brief Test di FileArchivioRepository su una cartella temporanea.
 */
class FileArchivioRepositoryTest {

    @TempDir
    Path cartella;

    /** @brief Se il file non esiste si ottiene un archivio vuoto e nessun file viene creato. */
    @Test
    void fileAssenteArchivioVuoto() {
        Path file = cartella.resolve("archivio.dat");
        Archivio a = new FileArchivioRepository(file).carica();
        assertTrue(a.aule().isEmpty());
        assertFalse(Files.exists(file));
    }

    /** @brief Ciò che viene salvato è riletto identico, serie comprese. */
    @Test
    void salvaERilegge() {
        Archivio a = new Archivio();
        a.inserisciAula(AULA_P1);
        a.inserisciDocente(ROSSI);
        Prenotazione p = prenotazione("P1", ROSSI.getEmail(), intervallo(LUNEDI, 9, 11),
                new Serie(UUID.randomUUID(), LUNEDI));
        a.inserisciPrenotazioni(Collections.singletonList(p));

        FileArchivioRepository repository = new FileArchivioRepository(cartella.resolve("sub/archivio.dat"));
        repository.salva(a);
        Archivio letto = repository.carica();
        assertEquals(AULA_P1, letto.aula("P1").get());
        assertEquals(ROSSI, letto.docente(ROSSI.getEmail()).get());
        assertEquals(p, letto.prenotazione(p.getId()).get());
    }

    /** @brief Un secondo salvataggio sostituisce il primo e non lascia file temporanei. */
    @Test
    void salvataggioSuccessivoSostituisce() throws IOException {
        FileArchivioRepository repository = new FileArchivioRepository(cartella.resolve("archivio.dat"));
        Archivio a = new Archivio();
        repository.salva(a);
        a.inserisciAula(AULA_P1);
        repository.salva(a);
        assertEquals(1, repository.carica().aule().size());
        try (Stream<Path> file = Files.list(cartella)) {
            assertEquals(1, file.count());
        }
    }

    /** @brief Un file corrotto genera PersistenzaException e non viene modificato (NF-AFF-02). */
    @Test
    void fileCorrotto() throws IOException {
        Path file = cartella.resolve("archivio.dat");
        byte[] contenuto = {1, 2, 3, 4, 5};
        Files.write(file, contenuto);
        assertThrows(PersistenzaException.class, () -> new FileArchivioRepository(file).carica());
        assertArrayEquals(contenuto, Files.readAllBytes(file));
    }

    /** @brief Un file che contiene un oggetto diverso da un Archivio è rifiutato. */
    @Test
    void fileConOggettoDiverso() throws IOException {
        Path file = cartella.resolve("archivio.dat");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject("non sono un archivio");
        }
        assertThrows(PersistenzaException.class, () -> new FileArchivioRepository(file).carica());
    }

    /** @brief Se la scrittura non è possibile l'errore è segnalato e il file esistente resta intatto. */
    @Test
    void scritturaImpossibile() throws IOException {
        // Il percorso del file è una cartella non vuota: lo spostamento finale non può riuscire.
        Path bersaglio = cartella.resolve("archivio.dat");
        Files.createDirectories(bersaglio.resolve("contenuto"));
        FileArchivioRepository repository = new FileArchivioRepository(bersaglio);
        assertThrows(PersistenzaException.class, () -> repository.salva(new Archivio()));
        assertTrue(Files.isDirectory(bersaglio.resolve("contenuto")));
        try (Stream<Path> file = Files.list(cartella)) {
            assertEquals(1, file.count());
        }
    }
}
