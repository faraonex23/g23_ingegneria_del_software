package it.unisa.aule.model;

import static it.unisa.aule.Fixture.LUNEDI;
import static it.unisa.aule.Fixture.intervallo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di Intervallo, Serie e Prenotazione (ED-VNC-01, ED-PRE-01, ED-REC-01).
 */
class PrenotazioneTest {

    /** @brief L'ora di fine deve seguire strettamente quella di inizio. */
    @Test
    void intervalloConFineNonSuccessivaRifiutato() {
        assertEquals("fine", assertThrows(ValidazioneException.class,
                () -> intervallo(LUNEDI, 10, 10)).getCampo());
        assertEquals("fine", assertThrows(ValidazioneException.class,
                () -> intervallo(LUNEDI, 11, 9)).getCampo());
        assertEquals("data", assertThrows(ValidazioneException.class,
                () -> new Intervallo(null, LocalTime.NOON, LocalTime.MIDNIGHT)).getCampo());
        Intervallo minimo = new Intervallo(LUNEDI, LocalTime.of(9, 0), LocalTime.of(9, 1));
        assertEquals(LocalTime.of(9, 1), minimo.getFine());
    }

    /** @brief Fasce che si intersecano si sovrappongono, in entrambe le direzioni. */
    @Test
    void fasceIntersecateSiSovrappongono() {
        Intervallo a = intervallo(LUNEDI, 9, 11);
        assertTrue(a.siSovrappone(intervallo(LUNEDI, 10, 12)));
        assertTrue(intervallo(LUNEDI, 10, 12).siSovrappone(a));
        assertTrue(a.siSovrappone(intervallo(LUNEDI, 8, 12)));   // contiene
        assertTrue(a.siSovrappone(intervallo(LUNEDI, 9, 10)));   // contenuto
        assertTrue(a.siSovrappone(a));
    }

    /** @brief Fasce consecutive o in giorni diversi non si sovrappongono (Design 6.1). */
    @Test
    void fasceConsecutiveODiGiorniDiversiNonSiSovrappongono() {
        Intervallo a = intervallo(LUNEDI, 9, 11);
        assertFalse(a.siSovrappone(intervallo(LUNEDI, 11, 13)));
        assertFalse(intervallo(LUNEDI, 7, 9).siSovrappone(a));
        assertFalse(a.siSovrappone(intervallo(LUNEDI.plusDays(1), 9, 11)));
    }

    /** @brief spostato trasla la data senza modificare l'originale. */
    @Test
    void spostatoTraslaLaData() {
        Intervallo a = intervallo(LUNEDI, 9, 11);
        Intervallo b = a.spostato(-3);
        assertEquals(LUNEDI.minusDays(3), b.getData());
        assertEquals(a.getInizio(), b.getInizio());
        assertEquals(LUNEDI, a.getData());
        assertEquals(a, a.spostato(0));
    }

    /** @brief La serie richiede identificativo e data di termine. */
    @Test
    void serieRichiedeIdETermine() {
        assertThrows(ValidazioneException.class, () -> new Serie(null, LUNEDI));
        assertEquals("termine", assertThrows(ValidazioneException.class,
                () -> new Serie(UUID.randomUUID(), null)).getCampo());
    }

    /** @brief La prenotazione valida i campi obbligatori. */
    @Test
    void prenotazioneValidaICampi() {
        Intervallo i = intervallo(LUNEDI, 9, 11);
        UUID id = UUID.randomUUID();
        assertEquals("denominazione", assertThrows(ValidazioneException.class,
                () -> new Prenotazione(id, "P1", "a@b.it", TipoAttivita.ESAME, " ", i, null)).getCampo());
        assertEquals("tipo", assertThrows(ValidazioneException.class,
                () -> new Prenotazione(id, "P1", "a@b.it", null, "X", i, null)).getCampo());
        assertEquals("aula", assertThrows(ValidazioneException.class,
                () -> new Prenotazione(id, null, "a@b.it", TipoAttivita.ESAME, "X", i, null)).getCampo());
        assertEquals("intervallo", assertThrows(ValidazioneException.class,
                () -> new Prenotazione(id, "P1", "a@b.it", TipoAttivita.ESAME, "X", null, null)).getCampo());
        assertEquals("id", assertThrows(ValidazioneException.class,
                () -> new Prenotazione(null, "P1", "a@b.it", TipoAttivita.ESAME, "X", i, null)).getCampo());
    }

    /** @brief conSerie produce una copia con la nuova serie e lascia intatto l'originale. */
    @Test
    void conSerieProduceUnaCopia() {
        Prenotazione singola = new Prenotazione(UUID.randomUUID(), "P1", "A@B.it",
                TipoAttivita.SEMINARIO, "Seminario", intervallo(LUNEDI, 9, 11), null);
        assertEquals("a@b.it", singola.getEmailDocente());
        assertFalse(singola.getSerie().isPresent());

        Serie s = new Serie(UUID.randomUUID(), LocalDate.of(2050, 6, 30));
        Prenotazione inSerie = singola.conSerie(s);
        assertEquals(s, inSerie.getSerie().get());
        assertEquals(singola.getId(), inSerie.getId());
        assertFalse(singola.getSerie().isPresent());
        assertNotEquals(singola, inSerie);
        assertEquals(singola, inSerie.conSerie(null));
        assertEquals(singola.hashCode(), inSerie.conSerie(null).hashCode());
    }
}
