package it.unisa.aule.service;

import it.unisa.aule.model.Prenotazione;
import java.util.Objects;

/**
 * @brief Coppia formata dalla prenotazione richiesta e da quella che la ostacola.
 *
 * Classe immutabile di soli dati.
 */
public final class Conflitto {

    private final Prenotazione richiesta;
    private final Prenotazione esistente;

    /**
     * @brief Crea un conflitto.
     * @param[in] richiesta prenotazione che si vorrebbe salvare.
     * @param[in] esistente prenotazione già presente che si sovrappone.
     */
    public Conflitto(Prenotazione richiesta, Prenotazione esistente) {
        this.richiesta = richiesta;
        this.esistente = esistente;
    }

    /**
     * @brief Restituisce la prenotazione richiesta.
     * @return la prenotazione che si vorrebbe salvare.
     */
    public Prenotazione getRichiesta() {
        return richiesta;
    }

    /**
     * @brief Restituisce la prenotazione esistente.
     * @return la prenotazione già presente che si sovrappone.
     */
    public Prenotazione getEsistente() {
        return esistente;
    }

    /**
     * @brief Confronta campo per campo con un altro oggetto.
     * @param[in] o oggetto da confrontare.
     * @return true se @p o è dello stesso tipo e ha gli stessi valori.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Conflitto)) {
            return false;
        }
        Conflitto altro = (Conflitto) o;
        return Objects.equals(richiesta, altro.richiesta)
                && Objects.equals(esistente, altro.esistente);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     * @return il codice hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(richiesta, esistente);
    }

    /**
     * @brief Restituisce una rappresentazione testuale, utile per il debug.
     * @return la stringa con i valori dei campi.
     */
    @Override
    public String toString() {
        return "Conflitto[richiesta=" + richiesta + ", esistente=" + esistente + "]";
    }
}
