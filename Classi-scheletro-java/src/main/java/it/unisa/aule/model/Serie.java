package it.unisa.aule.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

/**
 * @brief Identificativo comune e data di termine di una serie ricorrente (ED-REC-01).
 *
 * @invariant id e dataTermine non sono nulli.
 */
public final class Serie implements Serializable {

    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final LocalDate dataTermine;

    /**
     * @brief Crea una serie.
     * @param[in] id identificativo della serie, non nullo.
     * @param[in] dataTermine data dell'ultima occorrenza ammessa, non nulla.
     * @throws ValidazioneException se un parametro è nullo.
     */
    public Serie(UUID id, LocalDate dataTermine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'identificativo della serie.
     * @return l'identificativo condiviso dalle occorrenze.
     */
    public UUID getId() {
        return id;
    }

    /**
     * @brief Restituisce la data di termine.
     * @return la data di termine della serie.
     */
    public LocalDate getDataTermine() {
        return dataTermine;
    }
}
