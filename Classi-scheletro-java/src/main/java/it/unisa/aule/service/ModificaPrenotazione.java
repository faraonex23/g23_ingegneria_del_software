package it.unisa.aule.service;

import it.unisa.aule.model.Intervallo;
import it.unisa.aule.model.TipoAttivita;
import java.util.Objects;

/**
 * @brief Nuovi valori per la modifica di una prenotazione (UC-11).
 *
 * Aula e docente non sono modificabili (FI-PRE-04). Classe immutabile di soli dati.
 */
public final class ModificaPrenotazione {

    private final TipoAttivita tipo;
    private final String denominazione;
    private final Intervallo intervallo;

    /**
     * @brief Crea i nuovi valori di una prenotazione.
     * @param[in] tipo nuovo tipo di attività.
     * @param[in] denominazione nuova denominazione.
     * @param[in] intervallo nuova data e fascia oraria dell'occorrenza scelta.
     */
    public ModificaPrenotazione(TipoAttivita tipo, String denominazione, Intervallo intervallo) {
        this.tipo = tipo;
        this.denominazione = denominazione;
        this.intervallo = intervallo;
    }

    /**
     * @brief Restituisce il nuovo tipo di attività.
     * @return il nuovo tipo di attività.
     */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce la nuova denominazione.
     * @return la nuova denominazione.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce il nuovo intervallo.
     * @return la nuova data e fascia oraria.
     */
    public Intervallo getIntervallo() {
        return intervallo;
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
        if (!(o instanceof ModificaPrenotazione)) {
            return false;
        }
        ModificaPrenotazione altro = (ModificaPrenotazione) o;
        return tipo == altro.tipo
                && Objects.equals(denominazione, altro.denominazione)
                && Objects.equals(intervallo, altro.intervallo);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     * @return il codice hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(tipo, denominazione, intervallo);
    }

    /**
     * @brief Restituisce una rappresentazione testuale, utile per il debug.
     * @return la stringa con i valori dei campi.
     */
    @Override
    public String toString() {
        return "ModificaPrenotazione[tipo=" + tipo + ", denominazione=" + denominazione
                + ", intervallo=" + intervallo + "]";
    }
}
