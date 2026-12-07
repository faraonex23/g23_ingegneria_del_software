package it.unisa.aule.ui;

import java.util.Optional;

/**
 * @brief Finestre di dialogo comuni: conferme, scelta dell'ambito, errori.
 *
 * Classe di utilità: non istanziabile.
 */
public final class Dialoghi {

    private Dialoghi() {
    }

    /**
     * @brief Chiede conferma di un'eliminazione (IU-CNF-01, IU-CNF-02).
     * @param[in] messaggio testo da mostrare, con l'eventuale numero di prenotazioni a cascata.
     * @return true se l'utente conferma.
     * @pre messaggio non nullo.
     * @post nessuna modifica ai dati; il risultato indica la scelta dell'utente.
     */
    public static boolean confermaEliminazione(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede se agire sulla sola occorrenza o anche sulle successive.
     * @return l'ambito scelto, oppure un Optional vuoto se l'utente annulla.
     * @pre la prenotazione selezionata appartiene a una serie.
     * @post nessuna modifica ai dati.
     */
    public static Optional<Ambito> chiediAmbito() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio di errore (IU-ERR-01).
     * @param[in] messaggio testo dell'errore.
     * @pre messaggio non nullo.
     * @post la finestra di errore è mostrata; nessuna modifica ai dati.
     */
    public static void mostraErrore(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
