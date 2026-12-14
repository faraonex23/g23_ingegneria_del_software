package it.unisa.aule.service;

import static it.unisa.aule.Fixture.LUNEDI;
import static it.unisa.aule.Fixture.intervallo;
import static it.unisa.aule.Fixture.prenotazione;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.aule.model.Prenotazione;
import it.unisa.aule.model.TipoAttivita;
import org.junit.jupiter.api.Test;

/**
 * @brief Test dei dati di ingresso (DatiPrenotazione, ModificaPrenotazione) e di Conflitto.
 */
class DtoTest {

    private static DatiPrenotazione dati(String aula) {
        return new DatiPrenotazione(aula, "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso",
                intervallo(LUNEDI, 9, 11));
    }

    /** @brief DatiPrenotazione conserva i valori e confronta campo per campo. */
    @Test
    void datiPrenotazione() {
        DatiPrenotazione d = dati("P1");
        assertEquals("P1", d.getCodiceAula());
        assertEquals("m.rossi@unisa.it", d.getEmailDocente());
        assertEquals(TipoAttivita.LEZIONE, d.getTipo());
        assertEquals("Corso", d.getDenominazione());
        assertEquals(intervallo(LUNEDI, 9, 11), d.getIntervallo());
        assertEquals(d, d);
        assertEquals(d, dati("P1"));
        assertEquals(d.hashCode(), dati("P1").hashCode());
        assertNotEquals(d, dati("P2"));
        assertNotEquals(d, null);
        assertNotEquals(d, "P1");
        assertNotEquals(d, new DatiPrenotazione("P1", "x@unisa.it", TipoAttivita.LEZIONE, "Corso", intervallo(LUNEDI, 9, 11)));
        assertNotEquals(d, new DatiPrenotazione("P1", "m.rossi@unisa.it", TipoAttivita.ESAME, "Corso", intervallo(LUNEDI, 9, 11)));
        assertNotEquals(d, new DatiPrenotazione("P1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Altro", intervallo(LUNEDI, 9, 11)));
        assertNotEquals(d, new DatiPrenotazione("P1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso", intervallo(LUNEDI, 10, 11)));
        assertTrue(d.toString().contains("P1"));
    }

    /** @brief ModificaPrenotazione conserva i valori e confronta campo per campo. */
    @Test
    void modificaPrenotazione() {
        ModificaPrenotazione m = new ModificaPrenotazione(TipoAttivita.ESAME, "Esame", intervallo(LUNEDI, 9, 11));
        assertEquals(TipoAttivita.ESAME, m.getTipo());
        assertEquals("Esame", m.getDenominazione());
        assertEquals(intervallo(LUNEDI, 9, 11), m.getIntervallo());
        ModificaPrenotazione uguale = new ModificaPrenotazione(TipoAttivita.ESAME, "Esame", intervallo(LUNEDI, 9, 11));
        assertEquals(m, m);
        assertEquals(m, uguale);
        assertEquals(m.hashCode(), uguale.hashCode());
        assertNotEquals(m, null);
        assertNotEquals(m, "x");
        assertNotEquals(m, new ModificaPrenotazione(TipoAttivita.LEZIONE, "Esame", intervallo(LUNEDI, 9, 11)));
        assertNotEquals(m, new ModificaPrenotazione(TipoAttivita.ESAME, "Altro", intervallo(LUNEDI, 9, 11)));
        assertNotEquals(m, new ModificaPrenotazione(TipoAttivita.ESAME, "Esame", intervallo(LUNEDI, 10, 11)));
        assertTrue(m.toString().contains("Esame"));
    }

    /** @brief Conflitto conserva la coppia richiesta/esistente e confronta per valore. */
    @Test
    void conflitto() {
        Prenotazione r = prenotazione("P1", "m.rossi@unisa.it", intervallo(LUNEDI, 9, 11));
        Prenotazione e = prenotazione("P1", "l.bianchi@unisa.it", intervallo(LUNEDI, 10, 12));
        Conflitto c = new Conflitto(r, e);
        assertEquals(r, c.getRichiesta());
        assertEquals(e, c.getEsistente());
        assertEquals(c, c);
        assertEquals(c, new Conflitto(r, e));
        assertEquals(c.hashCode(), new Conflitto(r, e).hashCode());
        assertNotEquals(c, new Conflitto(e, r));
        assertNotEquals(c, new Conflitto(r, r));
        assertNotEquals(c, null);
        assertNotEquals(c, "x");
        assertTrue(c.toString().startsWith("Conflitto["));
    }
}
