package it.unisa.aule.service;

import it.unisa.aule.model.Prenotazione;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * @brief Individua le sovrapposizioni di aula o docente (ED-VNC-02, ED-VNC-03).
 *
 * Non conosce ContestoArchivio: riceve le collezioni da confrontare.
 */
public class VerificaConflitti {

    /**
     * @brief Crea il verificatore.
     */
    public VerificaConflitti() {
    }

    /**
     * @brief Trova i conflitti delle nuove prenotazioni.
     *
     * Confronta le nuove con le esistenti (escluse quelle indicate) e tra loro.
     * @param[in] nuove prenotazioni da salvare.
     * @param[in] esistenti prenotazioni già presenti.
     * @param[in] escluse identificativi da ignorare (occorrenze in modifica).
     * @return tutti i conflitti trovati, lista vuota se assenti.
     * @pre i parametri non sono nulli.
     * @post i dati ricevuti non sono modificati.
     */
    public List<Conflitto> trova(List<Prenotazione> nuove, Collection<Prenotazione> esistenti,
                                 Set<UUID> escluse) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
