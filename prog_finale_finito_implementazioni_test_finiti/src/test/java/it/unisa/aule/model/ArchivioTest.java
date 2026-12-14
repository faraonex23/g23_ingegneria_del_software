package it.unisa.aule.model;

import static it.unisa.aule.Fixture.AULA_P1;
import static it.unisa.aule.Fixture.AULA_P2;
import static it.unisa.aule.Fixture.BIANCHI;
import static it.unisa.aule.Fixture.LUNEDI;
import static it.unisa.aule.Fixture.ROSSI;
import static it.unisa.aule.Fixture.intervallo;
import static it.unisa.aule.Fixture.prenotazione;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di Archivio: ricerca, inserimento, sostituzione, cascata, copia e integrità.
 */
class ArchivioTest {

    private Archivio archivio;
    private Prenotazione diP1;
    private Prenotazione diP2;

    /** @brief Archivio con due aule, due docenti e una prenotazione per aula. */
    @BeforeEach
    void prepara() {
        archivio = new Archivio();
        archivio.inserisciAula(AULA_P1);
        archivio.inserisciAula(AULA_P2);
        archivio.inserisciDocente(ROSSI);
        archivio.inserisciDocente(BIANCHI);
        diP1 = prenotazione("P1", ROSSI.getEmail(), intervallo(LUNEDI, 9, 11));
        diP2 = prenotazione("P2", BIANCHI.getEmail(), intervallo(LUNEDI, 9, 11));
        archivio.inserisciPrenotazioni(Arrays.asList(diP1, diP2));
    }

    /** @brief Un archivio nuovo è vuoto e coerente. */
    @Test
    void archivioNuovoVuoto() {
        Archivio vuoto = new Archivio();
        assertTrue(vuoto.aule().isEmpty());
        assertTrue(vuoto.docenti().isEmpty());
        assertTrue(vuoto.prenotazioni().isEmpty());
        assertDoesNotThrow(vuoto::verificaIntegrita);
    }

    /** @brief Le ricerche per identificativo trovano gli elementi; l'e-mail ignora le maiuscole. */
    @Test
    void ricerchePerIdentificativo() {
        assertSame(AULA_P1, archivio.aula("P1").get());
        assertFalse(archivio.aula("p1").isPresent());
        assertSame(ROSSI, archivio.docente("M.ROSSI@unisa.it").get());
        assertSame(diP2, archivio.prenotazione(diP2.getId()).get());
        assertFalse(archivio.prenotazione(UUID.randomUUID()).isPresent());
    }

    /** @brief Le collezioni esposte non sono modificabili. */
    @Test
    void collezioniInSolaLettura() {
        assertThrows(UnsupportedOperationException.class, () -> archivio.aule().clear());
        assertThrows(UnsupportedOperationException.class, () -> archivio.docenti().add(ROSSI));
        assertThrows(UnsupportedOperationException.class, () -> archivio.prenotazioni().remove(diP1));
    }

    /** @brief Una prenotazione con identificativo già presente sostituisce l'esistente. */
    @Test
    void inserisciPrenotazioniSostituisceStessoId() {
        Prenotazione spostata = new Prenotazione(diP1.getId(), "P1", ROSSI.getEmail(),
                TipoAttivita.ESAME, "Esame", intervallo(LUNEDI, 14, 16), null);
        archivio.inserisciPrenotazioni(Collections.singletonList(spostata));
        assertEquals(2, archivio.prenotazioni().size());
        assertSame(spostata, archivio.prenotazione(diP1.getId()).get());
    }

    /** @brief La sostituzione di un'anagrafica non tocca le prenotazioni. */
    @Test
    void sostituzioneSenzaCascata() {
        Aula ampliata = new Aula("P1", "Aula P1 ristrutturata", "Edificio E", 0, 200);
        archivio.sostituisciAula(ampliata);
        assertSame(ampliata, archivio.aula("P1").get());
        assertEquals(2, archivio.aule().size());
        assertEquals(2, archivio.prenotazioni().size());

        Docente rinominato = new Docente(ROSSI.getEmail(), "Mario", "Rossi-Verdi");
        archivio.sostituisciDocente(rinominato);
        assertSame(rinominato, archivio.docente(ROSSI.getEmail()).get());
        assertEquals(2, archivio.prenotazioni().size());
        assertThrows(IllegalArgumentException.class,
                () -> archivio.sostituisciAula(new Aula("ZZ", "Z", "Z", 0, 1)));
    }

    /** @brief La rimozione di un'aula o di un docente elimina a cascata le prenotazioni. */
    @Test
    void rimozioneACascata() {
        archivio.rimuoviAula("P1");
        assertFalse(archivio.aula("P1").isPresent());
        assertEquals(Collections.singletonList(diP2), archivio.prenotazioni());

        archivio.rimuoviDocente("L.Bianchi@unisa.it");
        assertFalse(archivio.docente(BIANCHI.getEmail()).isPresent());
        assertTrue(archivio.prenotazioni().isEmpty());
        assertEquals(1, archivio.docenti().size());
    }

    /** @brief rimuoviPrenotazioni rimuove solo gli identificativi indicati; quelli assenti sono ignorati. */
    @Test
    void rimuoviPrenotazioni() {
        archivio.rimuoviPrenotazioni(Arrays.asList(diP1.getId(), UUID.randomUUID()));
        assertEquals(Collections.singletonList(diP2), archivio.prenotazioni());
    }

    /** @brief Modificare la copia non modifica l'originale; gli elementi sono condivisi. */
    @Test
    void copiaIndipendente() {
        Archivio copia = archivio.copia();
        copia.rimuoviAula("P1");
        copia.inserisciDocente(new Docente("nuovo@unisa.it", "N", "N"));
        assertEquals(2, archivio.aule().size());
        assertEquals(2, archivio.docenti().size());
        assertEquals(2, archivio.prenotazioni().size());
        assertSame(archivio.aula("P2").get(), copia.aula("P2").get());
    }

    /** @brief Un archivio coerente supera il controllo di integrità. */
    @Test
    void integritaArchivioCoerente() {
        Serie s = new Serie(UUID.randomUUID(), LUNEDI.plusWeeks(1));
        archivio.inserisciPrenotazioni(Arrays.asList(
                prenotazione("P1", ROSSI.getEmail(), intervallo(LUNEDI.plusDays(1), 9, 11), s),
                prenotazione("P1", ROSSI.getEmail(), intervallo(LUNEDI.plusWeeks(1), 9, 11), s)));
        assertDoesNotThrow(archivio::verificaIntegrita);
    }

    /** @brief Codici di aula duplicati violano l'integrità. */
    @Test
    void integritaCodiceDuplicato() {
        archivio.inserisciAula(new Aula("P1", "Doppione", "E", 0, 1));
        assertEquals("codice", assertThrows(ValidazioneException.class, archivio::verificaIntegrita).getCampo());
    }

    /** @brief E-mail duplicate violano l'integrità. */
    @Test
    void integritaEmailDuplicata() {
        archivio.inserisciDocente(new Docente(ROSSI.getEmail(), "Altro", "Rossi"));
        assertEquals("email", assertThrows(ValidazioneException.class, archivio::verificaIntegrita).getCampo());
    }

    /** @brief Riferimenti ad aule o docenti inesistenti violano l'integrità (ED-VNC-04). */
    @Test
    void integritaRiferimenti() {
        Archivio a = archivio.copia();
        a.inserisciPrenotazioni(Collections.singletonList(
                prenotazione("XX", ROSSI.getEmail(), intervallo(LUNEDI, 15, 16))));
        assertEquals("aula", assertThrows(ValidazioneException.class, a::verificaIntegrita).getCampo());

        Archivio b = archivio.copia();
        b.inserisciPrenotazioni(Collections.singletonList(
                prenotazione("P1", "ignoto@unisa.it", intervallo(LUNEDI, 15, 16))));
        assertEquals("docente", assertThrows(ValidazioneException.class, b::verificaIntegrita).getCampo());
    }

    /** @brief Occorrenze di una serie con termini diversi o oltre il termine violano l'integrità. */
    @Test
    void integritaSerie() {
        UUID id = UUID.randomUUID();
        Archivio a = archivio.copia();
        a.inserisciPrenotazioni(Arrays.asList(
                prenotazione("P1", ROSSI.getEmail(), intervallo(LUNEDI, 14, 15), new Serie(id, LUNEDI.plusWeeks(2))),
                prenotazione("P1", ROSSI.getEmail(), intervallo(LUNEDI.plusWeeks(1), 14, 15), new Serie(id, LUNEDI.plusWeeks(3)))));
        assertEquals("termine", assertThrows(ValidazioneException.class, a::verificaIntegrita).getCampo());

        Archivio b = archivio.copia();
        b.inserisciPrenotazioni(Collections.singletonList(
                prenotazione("P1", ROSSI.getEmail(), intervallo(LUNEDI.plusWeeks(2), 14, 15), new Serie(id, LUNEDI.plusWeeks(1)))));
        assertEquals("termine", assertThrows(ValidazioneException.class, b::verificaIntegrita).getCampo());
    }
}
