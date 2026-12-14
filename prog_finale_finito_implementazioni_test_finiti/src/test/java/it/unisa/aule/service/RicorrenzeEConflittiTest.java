package it.unisa.aule.service;

import static it.unisa.aule.Fixture.LUNEDI;
import static it.unisa.aule.Fixture.intervallo;
import static it.unisa.aule.Fixture.prenotazione;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.aule.model.Intervallo;
import it.unisa.aule.model.Prenotazione;
import it.unisa.aule.model.ValidazioneException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di GeneratoreRicorrenza e VerificaConflitti.
 */
class RicorrenzeEConflittiTest {

    private final GeneratoreRicorrenza generatore = new GeneratoreRicorrenza();
    private final VerificaConflitti verifica = new VerificaConflitti();

    /** @brief Termine uguale alla data iniziale: una sola occorrenza (valore limite). */
    @Test
    void termineUgualeAllaDataIniziale() {
        Intervallo primo = intervallo(LUNEDI, 9, 11);
        List<Intervallo> serie = generatore.genera(primo, LUNEDI);
        assertEquals(Collections.singletonList(primo), serie);
    }

    /** @brief Occorrenze a distanza di sette giorni, l'ultima non oltre il termine. */
    @Test
    void occorrenzeSettimanaliFinoAlTermine() {
        Intervallo primo = intervallo(LUNEDI, 9, 11);
        List<Intervallo> serie = generatore.genera(primo, LUNEDI.plusDays(20));
        assertEquals(3, serie.size());
        assertSame(primo, serie.get(0));
        assertEquals(LUNEDI.plusDays(14), serie.get(2).getData());
        assertEquals(4, generatore.genera(primo, LUNEDI.plusDays(21)).size());
    }

    /** @brief Un termine precedente la data iniziale è rifiutato. */
    @Test
    void terminePrecedenteRifiutato() {
        assertEquals("termine", assertThrows(ValidazioneException.class,
                () -> generatore.genera(intervallo(LUNEDI, 9, 11), LUNEDI.minusDays(1))).getCampo());
        assertThrows(ValidazioneException.class, () -> generatore.genera(intervallo(LUNEDI, 9, 11), null));
    }

    /** @brief Stessa aula e fascia sovrapposta: conflitto (ED-VNC-02). */
    @Test
    void conflittoDiAula() {
        Prenotazione esistente = prenotazione("P1", "a@unisa.it", intervallo(LUNEDI, 9, 11));
        Prenotazione nuova = prenotazione("P1", "b@unisa.it", intervallo(LUNEDI, 10, 12));
        List<Conflitto> c = verifica.trova(Collections.singletonList(nuova),
                Collections.singletonList(esistente), Collections.<UUID>emptySet());
        assertEquals(Collections.singletonList(new Conflitto(nuova, esistente)), c);
    }

    /** @brief Stesso docente in aule diverse con fascia sovrapposta: conflitto (ED-VNC-03). */
    @Test
    void conflittoDiDocente() {
        Prenotazione esistente = prenotazione("P1", "a@unisa.it", intervallo(LUNEDI, 9, 11));
        Prenotazione nuova = prenotazione("P2", "A@unisa.it", intervallo(LUNEDI, 10, 12));
        assertEquals(1, verifica.trova(Collections.singletonList(nuova),
                Collections.singletonList(esistente), Collections.<UUID>emptySet()).size());
    }

    /** @brief Risorse diverse, fasce consecutive o date diverse non danno conflitto. */
    @Test
    void nessunConflitto() {
        Prenotazione esistente = prenotazione("P1", "a@unisa.it", intervallo(LUNEDI, 9, 11));
        List<Prenotazione> nuove = Arrays.asList(
                prenotazione("P2", "b@unisa.it", intervallo(LUNEDI, 9, 11)),
                prenotazione("P1", "a@unisa.it", intervallo(LUNEDI, 11, 13)),
                prenotazione("P1", "a@unisa.it", intervallo(LUNEDI.plusDays(1), 9, 11)));
        assertTrue(verifica.trova(nuove, Collections.singletonList(esistente),
                Collections.<UUID>emptySet()).isEmpty());
    }

    /** @brief Le prenotazioni escluse (in modifica) non sono confrontate. */
    @Test
    void escluseIgnorate() {
        Prenotazione esistente = prenotazione("P1", "a@unisa.it", intervallo(LUNEDI, 9, 11));
        Prenotazione spostata = new Prenotazione(esistente.getId(), "P1", "a@unisa.it",
                esistente.getTipo(), "X", intervallo(LUNEDI, 10, 12), null);
        assertTrue(verifica.trova(Collections.singletonList(spostata), Collections.singletonList(esistente),
                new HashSet<>(Collections.singletonList(esistente.getId()))).isEmpty());
    }

    /** @brief Le nuove prenotazioni sono confrontate anche tra loro; i dati non sono modificati. */
    @Test
    void conflittiTraNuove() {
        Prenotazione prima = prenotazione("P1", "a@unisa.it", intervallo(LUNEDI, 9, 11));
        Prenotazione seconda = prenotazione("P2", "a@unisa.it", intervallo(LUNEDI, 10, 11));
        List<Prenotazione> nuove = new ArrayList<>(Arrays.asList(prima, seconda));
        List<Conflitto> c = verifica.trova(nuove, Collections.<Prenotazione>emptyList(),
                Collections.<UUID>emptySet());
        assertEquals(Collections.singletonList(new Conflitto(seconda, prima)), c);
        assertEquals(Arrays.asList(prima, seconda), nuove);
    }

    /** @brief Sono restituiti tutti i conflitti, non solo il primo. */
    @Test
    void tuttiIConflitti() {
        List<Prenotazione> esistenti = Arrays.asList(
                prenotazione("P1", "x@unisa.it", intervallo(LUNEDI, 9, 10)),
                prenotazione("P2", "a@unisa.it", intervallo(LUNEDI, 10, 11)));
        Prenotazione nuova = prenotazione("P1", "a@unisa.it", intervallo(LUNEDI, 9, 11));
        assertEquals(2, verifica.trova(Collections.singletonList(nuova), esistenti,
                Collections.<UUID>emptySet()).size());
    }
}
