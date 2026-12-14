package it.unisa.aule.service;

import it.unisa.aule.model.Intervallo;
import it.unisa.aule.model.TipoAttivita;
import java.util.Objects;

/**
 * @brief Dati di ingresso per la creazione di una prenotazione (UC-10).
 *
 * Classe immutabile di soli dati.
 */
public final class DatiPrenotazione {

    private final String codiceAula;
    private final String emailDocente;
    private final TipoAttivita tipo;
    private final String denominazione;
    private final Intervallo intervallo;

    /**
     * @brief Crea i dati di una nuova prenotazione.
     * @param[in] codiceAula codice dell'aula da prenotare.
     * @param[in] emailDocente e-mail del docente responsabile.
     * @param[in] tipo tipo di attività.
     * @param[in] denominazione denominazione dell'attività.
     * @param[in] intervallo data e fascia oraria (della prima occorrenza, per una serie).
     */
    public DatiPrenotazione(String codiceAula, String emailDocente, TipoAttivita tipo,
                            String denominazione, Intervallo intervallo) {
        this.codiceAula = codiceAula;
        this.emailDocente = emailDocente;
        this.tipo = tipo;
        this.denominazione = denominazione;
        this.intervallo = intervallo;
    }

    /**
     * @brief Restituisce il codice dell'aula.
     * @return il codice dell'aula da prenotare.
     */
    public String getCodiceAula() {
        return codiceAula;
    }

    /**
     * @brief Restituisce l'e-mail del docente.
     * @return l'e-mail del docente responsabile.
     */
    public String getEmailDocente() {
        return emailDocente;
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return il tipo di attività.
     */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce la denominazione.
     * @return la denominazione dell'attività.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce l'intervallo.
     * @return data e fascia oraria della (prima) occorrenza.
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
        if (!(o instanceof DatiPrenotazione)) {
            return false;
        }
        DatiPrenotazione altro = (DatiPrenotazione) o;
        return Objects.equals(codiceAula, altro.codiceAula)
                && Objects.equals(emailDocente, altro.emailDocente)
                && tipo == altro.tipo
                && Objects.equals(denominazione, altro.denominazione)
                && Objects.equals(intervallo, altro.intervallo);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     * @return il codice hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(codiceAula, emailDocente, tipo, denominazione, intervallo);
    }

    /**
     * @brief Restituisce una rappresentazione testuale, utile per il debug.
     * @return la stringa con i valori dei campi.
     */
    @Override
    public String toString() {
        return "DatiPrenotazione[codiceAula=" + codiceAula + ", emailDocente=" + emailDocente
                + ", tipo=" + tipo + ", denominazione=" + denominazione
                + ", intervallo=" + intervallo + "]";
    }
}
