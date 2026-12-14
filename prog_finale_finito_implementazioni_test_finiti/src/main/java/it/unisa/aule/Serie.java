package it.unisa.aule.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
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
        this.id = Vincoli.nonNullo("serie", id);
        this.dataTermine = Vincoli.nonNullo("termine", dataTermine);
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

    /**
     * @brief Confronta campo per campo con un altro oggetto.
     * @param[in] o oggetto da confrontare.
     * @return true se @p o è una serie con stesso identificativo e termine.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Serie)) {
            return false;
        }
        Serie altra = (Serie) o;
        return id.equals(altra.id) && dataTermine.equals(altra.dataTermine);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     * @return il codice hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, dataTermine);
    }

    /**
     * @brief Restituisce una rappresentazione testuale, utile per il debug.
     * @return la stringa con identificativo e termine.
     */
    @Override
    public String toString() {
        return "Serie[" + id + ", termine=" + dataTermine + "]";
    }
}
