package it.unisa.aule.service;

import static it.unisa.aule.Fixture.AULA_P1;
import static it.unisa.aule.Fixture.AULA_P2;
import static it.unisa.aule.Fixture.BIANCHI;
import static it.unisa.aule.Fixture.LAB;
import static it.unisa.aule.Fixture.LUNEDI;
import static it.unisa.aule.Fixture.ROSSI;
import static it.unisa.aule.Fixture.intervallo;
import static it.unisa.aule.Fixture.prenotazione;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.aule.model.Archivio;
import it.unisa.aule.model.Aula;
import it.unisa.aule.model.Docente;
import it.unisa.aule.model.ValidazioneException;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di AulaService e DocenteService (UC-02 – UC-09).
 */
class AnagraficheServiceTest {

    private ArchivioInMemoria repository;
    private ContestoArchivio contesto;
    private AulaService aule;
    private DocenteService docenti;

    /** @brief Tre aule, due docenti, due prenotazioni in P1 (una di Rossi, una di Bianchi). */
    @BeforeEach
    void prepara() {
        Archivio iniziale = new Archivio();
        iniziale.inserisciAula(AULA_P1);
        iniziale.inserisciAula(AULA_P2);
        iniziale.inserisciAula(LAB);
        iniziale.inserisciDocente(ROSSI);
        iniziale.inserisciDocente(BIANCHI);
        iniziale.inserisciPrenotazioni(Arrays.asList(
                prenotazione("P1", ROSSI.getEmail(), intervallo(LUNEDI, 9, 11)),
                prenotazione("P1", BIANCHI.getEmail(), intervallo(LUNEDI, 14, 16))));
        repository = new ArchivioInMemoria(iniziale);
        contesto = new ContestoArchivio(repository);
        contesto.avvia();
        aule = new AulaService(contesto);
        docenti = new DocenteService(contesto);
    }

    /** @brief UC-02: un'aula nuova viene salvata. */
    @Test
    void aggiungiAula() {
        Aula nuova = new Aula("Z1", "Aula Z", "Edificio Z", 3, 40);
        aule.aggiungi(nuova);
        assertSame(nuova, contesto.archivio().aula("Z1").get());
        assertTrue(repository.getSalvato().aula("Z1").isPresent());
        assertEquals(1, repository.getSalvataggi());
    }

    /** @brief UC-02: codice duplicato rifiutato, nulla viene salvato. */
    @Test
    void aggiungiAulaCodiceDuplicato() {
        ValidazioneException e = assertThrows(ValidazioneException.class,
                () -> aule.aggiungi(new Aula("P1", "Altra", "E", 0, 10)));
        assertEquals("codice", e.getCampo());
        assertEquals(0, repository.getSalvataggi());
        assertSame(AULA_P1, contesto.archivio().aula("P1").get());
    }

    /** @brief UC-03: la modifica sostituisce l'aula e conserva le prenotazioni. */
    @Test
    void modificaAula() {
        Aula modificata = new Aula("P1", "Aula Magna", "Edificio E", 0, 300);
        aule.modifica(modificata);
        assertSame(modificata, contesto.archivio().aula("P1").get());
        assertEquals(2, aule.contaPrenotazioni("P1"));
        assertThrows(ValidazioneException.class, () -> aule.modifica(new Aula("ZZ", "Z", "Z", 0, 1)));
    }

    /** @brief UC-04: l'eliminazione rimuove l'aula e le sue prenotazioni. */
    @Test
    void eliminaAulaACascata() {
        assertEquals(2, aule.contaPrenotazioni("P1"));
        aule.elimina("P1");
        assertFalse(contesto.archivio().aula("P1").isPresent());
        assertEquals(0, aule.contaPrenotazioni("P1"));
        assertTrue(contesto.archivio().prenotazioni().isEmpty());
        assertThrows(ValidazioneException.class, () -> aule.elimina("P1"));
    }

    /** @brief UC-05: ricerca per nome (parziale, senza maiuscole), codice e capienza minima. */
    @Test
    void cercaAule() {
        assertEquals(Collections.singletonList(LAB), aule.cerca(aule.perNome("labor")));
        assertEquals(Arrays.asList(AULA_P1, AULA_P2), aule.cerca(aule.perNome("AULA")));
        assertEquals(Collections.singletonList(AULA_P2), aule.cerca(aule.perCodice(" P2 ")));
        assertEquals(Arrays.asList(AULA_P1, AULA_P2), aule.cerca(aule.capienzaMinima(60)));
        assertEquals(Collections.singletonList(AULA_P1), aule.cerca(aule.capienzaMinima(61)));
        assertTrue(aule.cerca(aule.capienzaMinima(121)).isEmpty());
        assertEquals(3, aule.cerca(a -> true).size());
        assertEquals(Collections.singletonList(AULA_P2),
                aule.cerca(aule.perNome("aula").and(aule.capienzaMinima(50)).and(aule.perCodice("P2"))));
    }

    /** @brief FI-AUL-05: il codice distingue maiuscole e minuscole ("A1" e "a1" sono aule diverse). */
    @Test
    void cercaPerCodiceDistingueMaiuscole() {
        Aula maiuscola = new Aula("A1", "Aula A1", "Edificio E", 0, 40);
        Aula minuscola = new Aula("a1", "Aula a1", "Edificio E", 0, 40);
        aule.aggiungi(maiuscola);
        aule.aggiungi(minuscola);
        assertEquals(Collections.singletonList(minuscola), aule.cerca(aule.perCodice("a1")));
        assertEquals(Collections.singletonList(maiuscola), aule.cerca(aule.perCodice("A1")));
    }

    /** @brief FI-AUL-07: le aule occupate in una fascia sovrapposta non sono disponibili. */
    @Test
    void auleDisponibili() {
        assertEquals(Arrays.asList(LAB, AULA_P2), aule.cerca(aule.disponibile(intervallo(LUNEDI, 10, 12))));
        assertEquals(3, aule.cerca(aule.disponibile(intervallo(LUNEDI, 11, 14))).size());
        assertEquals(3, aule.cerca(aule.disponibile(intervallo(LUNEDI.plusDays(1), 9, 11))).size());
    }

    /** @brief UC-06: docente nuovo salvato; e-mail duplicata (anche con maiuscole) rifiutata. */
    @Test
    void aggiungiDocente() {
        Docente nuovo = new Docente("g.verdi@unisa.it", "Giulia", "Verdi");
        docenti.aggiungi(nuovo);
        assertSame(nuovo, contesto.archivio().docente("g.verdi@unisa.it").get());
        assertEquals("email", assertThrows(ValidazioneException.class,
                () -> docenti.aggiungi(new Docente("M.Rossi@UNISA.IT", "Marco", "Rossi"))).getCampo());
        assertEquals(1, repository.getSalvataggi());
    }

    /** @brief UC-07 e UC-08: modifica senza cascata, eliminazione con cascata. */
    @Test
    void modificaEdEliminaDocente() {
        Docente modificato = new Docente(ROSSI.getEmail(), "Mario", "De Rossi");
        docenti.modifica(modificato);
        assertSame(modificato, contesto.archivio().docente(ROSSI.getEmail()).get());
        assertEquals(1, docenti.contaPrenotazioni(ROSSI.getEmail()));

        docenti.elimina("M.ROSSI@unisa.it");
        assertFalse(contesto.archivio().docente(ROSSI.getEmail()).isPresent());
        assertEquals(1, contesto.archivio().prenotazioni().size());
        assertThrows(ValidazioneException.class, () -> docenti.elimina(ROSSI.getEmail()));
        assertThrows(ValidazioneException.class, () -> docenti.modifica(ROSSI));
    }

    /** @brief UC-09: ricerca per cognome ed e-mail; risultati ordinati per cognome e nome. */
    @Test
    void cercaDocentiOrdinati() {
        Docente anna = new Docente("a.rossi@unisa.it", "Anna", "rossi");
        docenti.aggiungi(anna);
        assertEquals(Arrays.asList(BIANCHI, anna, ROSSI), docenti.cerca(d -> true));
        assertEquals(Arrays.asList(anna, ROSSI), docenti.cerca(docenti.perCognome("ROS")));
        assertEquals(Collections.singletonList(BIANCHI), docenti.cerca(docenti.perEmail("L.Bianchi@unisa.it ")));
        assertTrue(docenti.cerca(docenti.perCognome("Neri")).isEmpty());
    }
}
