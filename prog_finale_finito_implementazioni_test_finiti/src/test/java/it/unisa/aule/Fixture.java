package it.unisa.aule;

import it.unisa.aule.model.Aula;
import it.unisa.aule.model.Docente;
import it.unisa.aule.model.Intervallo;
import it.unisa.aule.model.Prenotazione;
import it.unisa.aule.model.Serie;
import it.unisa.aule.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * @brief Dati di prova condivisi dai test.
 *
 * Le date cadono nel 2050: il service rifiuta le prenotazioni nel passato, quindi
 * devono restare future qualunque sia la data di esecuzione.
 */
public final class Fixture {

    /** Lunedì 10 gennaio 2050, data base dei test. */
    public static final LocalDate LUNEDI = LocalDate.of(2050, 1, 10);

    public static final Aula AULA_P1 = new Aula("P1", "Aula P1", "Edificio E", 0, 120); ///< Aula grande.
    public static final Aula AULA_P2 = new Aula("P2", "Aula P2", "Edificio E", 1, 60); ///< Aula media.
    public static final Aula LAB = new Aula("L3", "Laboratorio 3", "Edificio F", 2, 30); ///< Laboratorio.

    public static final Docente ROSSI = new Docente("m.rossi@unisa.it", "Mario", "Rossi"); ///< Primo docente.
    public static final Docente BIANCHI = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi"); ///< Secondo docente.

    private Fixture() {
    }

    /**
     * @brief Crea un intervallo nella data indicata.
     * @param[in] data giorno.
     * @param[in] da ora di inizio (ore intere).
     * @param[in] a ora di fine (ore intere).
     * @return l'intervallo.
     */
    public static Intervallo intervallo(LocalDate data, int da, int a) {
        return new Intervallo(data, LocalTime.of(da, 0), LocalTime.of(a, 0));
    }

    /**
     * @brief Crea una prenotazione singola di una lezione.
     * @param[in] aula codice dell'aula.
     * @param[in] docente e-mail del docente.
     * @param[in] i intervallo.
     * @return la prenotazione con identificativo casuale.
     */
    public static Prenotazione prenotazione(String aula, String docente, Intervallo i) {
        return prenotazione(aula, docente, i, null);
    }

    /**
     * @brief Crea una prenotazione di una lezione, eventualmente in una serie.
     * @param[in] aula codice dell'aula.
     * @param[in] docente e-mail del docente.
     * @param[in] i intervallo.
     * @param[in] serie serie di appartenenza, oppure null.
     * @return la prenotazione con identificativo casuale.
     */
    public static Prenotazione prenotazione(String aula, String docente, Intervallo i, Serie serie) {
        return new Prenotazione(UUID.randomUUID(), aula, docente, TipoAttivita.LEZIONE,
                "Ingegneria del Software", i, serie);
    }
}
