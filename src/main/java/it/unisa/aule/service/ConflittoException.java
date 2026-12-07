package it.unisa.aule.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Eccezione non controllata che segnala sovrapposizioni di aula o docente.
 *
 * @invariant la lista dei conflitti contiene almeno un elemento.
 */
public class ConflittoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final transient List<Conflitto> conflitti;

    /**
     * @brief Crea l'eccezione.
     * @param[in] conflitti conflitti individuati, almeno uno.
     * @pre conflitti non è vuota.
     */
    public ConflittoException(List<Conflitto> conflitti) {
        super("Conflitto con prenotazioni esistenti");
        this.conflitti = Collections.unmodifiableList(new ArrayList<>(conflitti));
    }

    /**
     * @brief Restituisce i conflitti, per mostrarne il dettaglio (IU-ERR-01).
     * @return lista non modificabile dei conflitti.
     */
    public List<Conflitto> getConflitti() {
        return conflitti;
    }
}
