package it.unisa.aule.service;

import static it.unisa.aule.Fixture.AULA_P1;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.aule.model.Archivio;
import it.unisa.aule.model.Aula;
import it.unisa.aule.model.ValidazioneException;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di ContestoArchivio: avvio e atomicità delle modifiche (NF-AFF-01).
 */
class ContestoArchivioTest {

    /** @brief Prima di avvia() l'archivio non è disponibile. */
    @Test
    void archivioPrimaDiAvvia() {
        ContestoArchivio contesto = new ContestoArchivio(new ArchivioInMemoria());
        assertThrows(IllegalStateException.class, contesto::archivio);
        assertThrows(IllegalStateException.class, () -> contesto.applica(a -> { }));
    }

    /** @brief avvia() rende disponibile l'archivio caricato. */
    @Test
    void avviaCaricaLArchivio() {
        Archivio iniziale = new Archivio();
        iniziale.inserisciAula(AULA_P1);
        ContestoArchivio contesto = new ContestoArchivio(new ArchivioInMemoria(iniziale));
        contesto.avvia();
        assertSame(AULA_P1, contesto.archivio().aula("P1").get());
    }

    /** @brief Un archivio incoerente è segnalato come PersistenzaException (UC-01). */
    @Test
    void archivioIncoerenteConvertitoInPersistenzaException() {
        Archivio incoerente = new Archivio();
        incoerente.inserisciAula(AULA_P1);
        incoerente.inserisciAula(AULA_P1);
        ContestoArchivio contesto = new ContestoArchivio(new ArchivioInMemoria(incoerente));
        PersistenzaException e = assertThrows(PersistenzaException.class, contesto::avvia);
        assertTrue(e.getCause() instanceof ValidazioneException);
        assertThrows(IllegalStateException.class, contesto::archivio);
    }

    /** @brief Un repository che restituisce null è segnalato come errore di persistenza. */
    @Test
    void repositorySenzaArchivio() {
        ContestoArchivio contesto = new ContestoArchivio(new ArchivioInMemoria(null));
        assertThrows(PersistenzaException.class, contesto::avvia);
    }

    /** @brief applica() salva la modifica e la rende visibile. */
    @Test
    void applicaSalvaERendeVisibile() {
        ArchivioInMemoria repository = new ArchivioInMemoria();
        ContestoArchivio contesto = new ContestoArchivio(repository);
        contesto.avvia();
        Archivio prima = contesto.archivio();
        contesto.applica(a -> a.inserisciAula(AULA_P1));
        assertTrue(contesto.archivio().aula("P1").isPresent());
        assertTrue(repository.getSalvato().aula("P1").isPresent());
        assertTrue(prima.aule().isEmpty());
    }

    /** @brief Se il salvataggio fallisce, archivio in memoria e file restano invariati. */
    @Test
    void salvataggioFallitoNonCambiaNulla() {
        ArchivioInMemoria repository = new ArchivioInMemoria();
        ContestoArchivio contesto = new ContestoArchivio(repository);
        contesto.avvia();
        Archivio prima = contesto.archivio();
        repository.setGuasto(true);
        assertThrows(PersistenzaException.class, () -> contesto.applica(a -> a.inserisciAula(AULA_P1)));
        assertSame(prima, contesto.archivio());
        assertTrue(contesto.archivio().aule().isEmpty());
        assertTrue(repository.getSalvato().aule().isEmpty());
    }

    /** @brief Se la modifica stessa fallisce, nulla viene salvato. */
    @Test
    void modificaFallitaNonSalva() {
        ArchivioInMemoria repository = new ArchivioInMemoria();
        ContestoArchivio contesto = new ContestoArchivio(repository);
        contesto.avvia();
        assertThrows(ValidazioneException.class, () -> contesto.applica(a -> {
            a.inserisciAula(AULA_P1);
            a.inserisciAula(new Aula("", "x", "x", 0, 1));
        }));
        assertTrue(contesto.archivio().aule().isEmpty());
        assertEquals(0, repository.getSalvataggi());
    }
}
