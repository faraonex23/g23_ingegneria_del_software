package it.unisa.aule;

import static it.unisa.aule.Fixture.LUNEDI;
import static it.unisa.aule.Fixture.intervallo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.aule.model.Archivio;
import it.unisa.aule.model.Aula;
import it.unisa.aule.model.Docente;
import it.unisa.aule.model.Prenotazione;
import it.unisa.aule.model.TipoAttivita;
import it.unisa.aule.persistence.FileArchivioRepository;
import it.unisa.aule.service.AulaService;
import it.unisa.aule.service.ConflittoException;
import it.unisa.aule.service.ContestoArchivio;
import it.unisa.aule.service.DatiPrenotazione;
import it.unisa.aule.service.DocenteService;
import it.unisa.aule.service.GeneratoreRicorrenza;
import it.unisa.aule.service.PersistenzaException;
import it.unisa.aule.service.PrenotazioneService;
import it.unisa.aule.service.VerificaConflitti;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * @brief Test di integrazione: servizi, contesto e repository su file reale.
 */
class IntegrazioneTest {

    @TempDir
    Path cartella;

    /** @brief Insieme dei servizi composti come in App. */
    private static final class Sistema {
        final ContestoArchivio contesto;
        final AulaService aule;
        final DocenteService docenti;
        final PrenotazioneService prenotazioni;

        Sistema(Path file) {
            contesto = new ContestoArchivio(new FileArchivioRepository(file));
            contesto.avvia();
            aule = new AulaService(contesto);
            docenti = new DocenteService(contesto);
            prenotazioni = new PrenotazioneService(contesto, new VerificaConflitti(), new GeneratoreRicorrenza());
        }
    }

    /** @brief Scenario completo: i dati sopravvivono al riavvio e le eliminazioni a cascata sono persistite. */
    @Test
    void scenarioCompletoConRiavvio() {
        Path file = cartella.resolve("archivio.dat");
        Sistema s = new Sistema(file);
        s.aule.aggiungi(new Aula("P1", "Aula P1", "E", 0, 100));
        s.aule.aggiungi(new Aula("P2", "Aula P2", "E", 0, 50));
        s.docenti.aggiungi(new Docente("rossi@unisa.it", "Mario", "Rossi"));
        s.docenti.aggiungi(new Docente("bianchi@unisa.it", "Luca", "Bianchi"));
        s.prenotazioni.creaSerie(new DatiPrenotazione("P1", "rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi", intervallo(LUNEDI, 9, 11)), LUNEDI.plusWeeks(9));
        s.prenotazioni.creaSingola(new DatiPrenotazione("P2", "bianchi@unisa.it", TipoAttivita.ESAME,
                "Fisica", intervallo(LUNEDI, 9, 11)));
        assertThrows(ConflittoException.class, () -> s.prenotazioni.creaSingola(new DatiPrenotazione(
                "P2", "rossi@unisa.it", TipoAttivita.RIUNIONE, "Consiglio", intervallo(LUNEDI.plusWeeks(3), 10, 12))));

        Sistema riavviato = new Sistema(file);
        assertEquals(11, riavviato.prenotazioni.elenco(p -> true, riavviato.prenotazioni.perDataOra()).size());
        assertEquals(10, riavviato.aule.contaPrenotazioni("P1"));
        assertTrue(riavviato.aule.cerca(riavviato.aule.disponibile(intervallo(LUNEDI, 10, 11))).isEmpty());

        Prenotazione quinta = riavviato.prenotazioni.elenco(riavviato.prenotazioni.perAula("P1"),
                riavviato.prenotazioni.perDataOra()).get(4);
        riavviato.prenotazioni.eliminaDaQui(quinta.getId());
        riavviato.docenti.elimina("bianchi@unisa.it");

        Sistema terzo = new Sistema(file);
        assertEquals(4, terzo.prenotazioni.elenco(p -> true, terzo.prenotazioni.perDataOra()).size());
        assertFalse(terzo.contesto.archivio().docente("bianchi@unisa.it").isPresent());
    }

    /** @brief UC-01: un file corrotto impedisce l'avvio e non viene sovrascritto. */
    @Test
    void avvioConFileCorrotto() throws IOException {
        Path file = cartella.resolve("archivio.dat");
        Files.write(file, "testo qualsiasi".getBytes("UTF-8"));
        assertThrows(PersistenzaException.class, () -> new Sistema(file));
        assertEquals("testo qualsiasi", new String(Files.readAllBytes(file), "UTF-8"));
    }

    /** @brief NF-PRF-01: con 100 aule, 500 docenti e 5.000 prenotazioni le operazioni restano rapide. */
    @Test
    void prestazioniSulDatasetDiRiferimento() {
        Archivio a = new Archivio();
        for (int k = 0; k < 100; k++) {
            a.inserisciAula(new Aula("A" + k, "Aula " + k, "Edificio", k % 4, 20 + k));
        }
        for (int k = 0; k < 500; k++) {
            a.inserisciDocente(new Docente("docente" + k + "@unisa.it", "Nome" + k, "Cognome" + k));
        }
        List<Prenotazione> p = new ArrayList<>();
        for (int k = 0; k < 5000; k++) {
            // 100 aule x 50 giorni, una prenotazione al giorno per aula, docenti a rotazione
            p.add(new Prenotazione(UUID.randomUUID(), "A" + (k % 100), "docente" + (k % 500) + "@unisa.it",
                    TipoAttivita.LEZIONE, "Corso " + k, intervallo(LUNEDI.plusDays(k / 100), 8 + (k % 5) * 2, 9 + (k % 5) * 2), null));
        }
        a.inserisciPrenotazioni(p);
        Path file = cartella.resolve("grande.dat");
        new FileArchivioRepository(file).salva(a);

        assertTimeout(Duration.ofSeconds(2), () -> {
            Sistema s = new Sistema(file);
            assertEquals(5000, s.prenotazioni.elenco(x -> true, s.prenotazioni.perDataDocente()).size());
            assertEquals(50, s.prenotazioni.elenco(s.prenotazioni.perAula("A7"), s.prenotazioni.perDataOra()).size());
            assertTrue(s.aule.cerca(s.aule.disponibile(intervallo(LUNEDI, 8, 9))).size() < 100);
            s.prenotazioni.creaSerie(new DatiPrenotazione("A0", "docente0@unisa.it", TipoAttivita.SEMINARIO,
                    "Seminario", intervallo(LUNEDI.plusDays(200), 18, 19)), LUNEDI.plusDays(200).plusWeeks(10));
        });
    }
}
