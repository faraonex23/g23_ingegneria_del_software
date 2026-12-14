package it.unisa.aule.model;

import static it.unisa.aule.Fixture.LUNEDI;
import static it.unisa.aule.Fixture.intervallo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di uguaglianza, hash e rappresentazione testuale delle classi del modello.
 */
class IdentitaTest {

    /** @brief Serie: accessori, uguaglianza per identificativo e termine. */
    @Test
    void serie() {
        UUID id = UUID.randomUUID();
        Serie s = new Serie(id, LUNEDI);
        assertEquals(id, s.getId());
        assertEquals(LUNEDI, s.getDataTermine());
        assertEquals(s, s);
        assertEquals(s, new Serie(id, LUNEDI));
        assertEquals(s.hashCode(), new Serie(id, LUNEDI).hashCode());
        assertNotEquals(s, new Serie(UUID.randomUUID(), LUNEDI));
        assertNotEquals(s, new Serie(id, LUNEDI.plusDays(1)));
        assertNotEquals(s, null);
        assertNotEquals(s, "x");
        assertTrue(s.toString().contains(id.toString()));
    }

    /** @brief Docente: uguaglianza campo per campo e toString. */
    @Test
    void docente() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        assertEquals(d, d);
        assertEquals(d, new Docente("M.Rossi@unisa.it", "Mario", "Rossi"));
        assertEquals(d.hashCode(), new Docente("m.rossi@unisa.it", "Mario", "Rossi").hashCode());
        assertNotEquals(d, new Docente("x.rossi@unisa.it", "Mario", "Rossi"));
        assertNotEquals(d, new Docente("m.rossi@unisa.it", "Luigi", "Rossi"));
        assertNotEquals(d, new Docente("m.rossi@unisa.it", "Mario", "Verdi"));
        assertNotEquals(d, null);
        assertNotEquals(d, "x");
        assertEquals("Rossi Mario (m.rossi@unisa.it)", d.toString());
    }

    /** @brief Aula: ogni campo incide sull'uguaglianza; toString mostra codice e nome. */
    @Test
    void aula() {
        Aula a = new Aula("P1", "Aula P1", "E", 0, 10);
        assertEquals(a.hashCode(), new Aula("P1", "Aula P1", "E", 0, 10).hashCode());
        assertNotEquals(a, new Aula("P2", "Aula P1", "E", 0, 10));
        assertNotEquals(a, new Aula("P1", "Altra", "E", 0, 10));
        assertNotEquals(a, new Aula("P1", "Aula P1", "F", 0, 10));
        assertNotEquals(a, new Aula("P1", "Aula P1", "E", 1, 10));
        assertNotEquals(a, new Aula("P1", "Aula P1", "E", 0, 11));
        assertNotEquals(a, null);
        assertNotEquals(a, "x");
        assertEquals("P1 - Aula P1", a.toString());
    }

    /** @brief Intervallo: uguaglianza, hash e toString; sovrapposizione con data nulla impossibile. */
    @Test
    void intervalloIdentita() {
        Intervallo i = intervallo(LUNEDI, 9, 11);
        assertEquals(i, i);
        assertEquals(i, intervallo(LUNEDI, 9, 11));
        assertEquals(i.hashCode(), intervallo(LUNEDI, 9, 11).hashCode());
        assertNotEquals(i, intervallo(LUNEDI.plusDays(1), 9, 11));
        assertNotEquals(i, intervallo(LUNEDI, 8, 11));
        assertNotEquals(i, intervallo(LUNEDI, 9, 12));
        assertNotEquals(i, null);
        assertNotEquals(i, "x");
        assertEquals(LUNEDI, i.getData());
        assertEquals(LocalTime.of(9, 0), i.getInizio());
        assertEquals(LocalTime.of(11, 0), i.getFine());
        assertTrue(i.toString().contains("09:00-11:00"));
        // contenimento e minuti: 9:00-11:00 e 9:30-10:00 si sovrappongono (in entrambi i versi)
        Intervallo interno = new Intervallo(LUNEDI, LocalTime.of(9, 30), LocalTime.of(10, 0));
        assertTrue(i.siSovrappone(interno));
        assertTrue(interno.siSovrappone(i));
    }

    /** @brief Prenotazione: ogni campo incide sull'uguaglianza; toString mostra i valori principali. */
    @Test
    void prenotazione() {
        UUID id = UUID.randomUUID();
        Serie s = new Serie(UUID.randomUUID(), LUNEDI);
        Intervallo i = intervallo(LUNEDI, 9, 11);
        Prenotazione p = new Prenotazione(id, "P1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso", i, s);
        assertEquals(p, p);
        assertEquals(p, new Prenotazione(id, "P1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso", i, s));
        assertEquals(p.hashCode(), new Prenotazione(id, "P1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso", i, s).hashCode());
        assertNotEquals(p, new Prenotazione(UUID.randomUUID(), "P1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso", i, s));
        assertNotEquals(p, new Prenotazione(id, "P2", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso", i, s));
        assertNotEquals(p, new Prenotazione(id, "P1", "x@unisa.it", TipoAttivita.LEZIONE, "Corso", i, s));
        assertNotEquals(p, new Prenotazione(id, "P1", "m.rossi@unisa.it", TipoAttivita.ESAME, "Corso", i, s));
        assertNotEquals(p, new Prenotazione(id, "P1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Altro", i, s));
        assertNotEquals(p, new Prenotazione(id, "P1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso", intervallo(LUNEDI, 10, 11), s));
        assertNotEquals(p, new Prenotazione(id, "P1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso", i, null));
        assertNotEquals(p, null);
        assertNotEquals(p, "x");
        assertTrue(p.toString().contains("aula=P1"));
        assertTrue(p.toString().contains("Serie["));
        assertTrue(p.conSerie(null).toString().indexOf("Serie[") < 0);
    }
}
