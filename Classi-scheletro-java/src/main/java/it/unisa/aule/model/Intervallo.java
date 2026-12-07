package it.unisa.aule.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Data e fascia oraria di una prenotazione.
 *
 * Contiene l'unica implementazione della regola di sovrapposizione.
 * @invariant inizio precede strettamente fine (ED-VNC-01).
 */
public final class Intervallo implements Serializable {

    private static final long serialVersionUID = 1L;

    private final LocalDate data;
    private final LocalTime inizio;
    private final LocalTime fine;

    /**
     * @brief Crea un intervallo.
     * @param[in] data giorno della prenotazione, non nullo.
     * @param[in] inizio ora di inizio, non nulla.
     * @param[in] fine ora di fine, non nulla.
     * @post l'intervallo rispetta l'invariante della classe.
     * @throws ValidazioneException se un valore è nullo o @p inizio non precede @p fine.
     */
    public Intervallo(LocalDate data, LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se due intervalli si sovrappongono.
     *
     * Due intervalli si sovrappongono se hanno la stessa data e
     * inizio1 < fine2 e inizio2 < fine1; fasce consecutive non si sovrappongono.
     * @param[in] altro intervallo da confrontare, non nullo.
     * @return true se i due intervalli si sovrappongono.
     * @pre altro != null.
     */
    public boolean siSovrappone(Intervallo altro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce lo stesso intervallo spostato di un numero di giorni.
     * @param[in] giorni giorni di spostamento (anche negativi).
     * @return un nuovo intervallo con la stessa fascia oraria e data traslata.
     * @post l'oggetto corrente non è modificato.
     */
    public Intervallo spostato(long giorni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data.
     * @return la data dell'intervallo.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return l'ora di inizio.
     */
    public LocalTime getInizio() {
        return inizio;
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return l'ora di fine.
     */
    public LocalTime getFine() {
        return fine;
    }
}
