package it.unisa.aule.model;

import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * @brief Singola occorrenza di una prenotazione (ED-PRE-01).
 *
 * Riferisce aula e docente per identificativo (codice e e-mail), non per oggetto.
 * @invariant id, codiceAula, emailDocente, tipo e intervallo non sono nulli; denominazione non è vuota.
 */
public final class Prenotazione implements Serializable {

    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final String codiceAula;
    private final String emailDocente;
    private final TipoAttivita tipo;
    private final String denominazione;
    private final Intervallo intervallo;
    private final Serie serie;

    /**
     * @brief Crea una prenotazione.
     * @param[in] id identificativo generato dal sistema, non nullo.
     * @param[in] codiceAula codice dell'aula prenotata.
     * @param[in] emailDocente e-mail del docente responsabile.
     * @param[in] tipo tipo di attività.
     * @param[in] denominazione denominazione dell'attività, non vuota.
     * @param[in] intervallo data e fascia oraria.
     * @param[in] serie serie di appartenenza, oppure null per una prenotazione singola.
     * @post la prenotazione rispetta l'invariante della classe.
     * @throws ValidazioneException se un campo obbligatorio è nullo o vuoto.
     */
    public Prenotazione(UUID id, String codiceAula, String emailDocente, TipoAttivita tipo,
                        String denominazione, Intervallo intervallo, Serie serie) {
        this.id = Vincoli.nonNullo("id", id);
        this.codiceAula = Vincoli.nonVuoto("aula", codiceAula);
        this.emailDocente = Vincoli.nonVuoto("docente", emailDocente).toLowerCase(Locale.ROOT);
        this.tipo = Vincoli.nonNullo("tipo", tipo);
        this.denominazione = Vincoli.nonVuoto("denominazione", denominazione);
        this.intervallo = Vincoli.nonNullo("intervallo", intervallo);
        this.serie = serie;
    }

    /**
     * @brief Restituisce una copia della prenotazione associata a un'altra serie.
     * @param[in] s nuova serie di appartenenza, oppure null per renderla singola.
     * @return una nuova prenotazione con gli stessi dati e la serie indicata.
     * @post l'oggetto corrente non è modificato.
     */
    public Prenotazione conSerie(Serie s) {
        return new Prenotazione(id, codiceAula, emailDocente, tipo, denominazione, intervallo, s);
    }

    /**
     * @brief Restituisce l'identificativo.
     * @return l'identificativo della prenotazione.
     */
    public UUID getId() {
        return id;
    }

    /**
     * @brief Restituisce il codice dell'aula.
     * @return il codice dell'aula prenotata.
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
     * @brief Restituisce la denominazione dell'attività.
     * @return la denominazione.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce data e fascia oraria.
     * @return l'intervallo della prenotazione.
     */
    public Intervallo getIntervallo() {
        return intervallo;
    }

    /**
     * @brief Restituisce la serie di appartenenza.
     * @return la serie, oppure un Optional vuoto se la prenotazione è singola.
     */
    public Optional<Serie> getSerie() {
        return Optional.ofNullable(serie);
    }

    /**
     * @brief Confronta campo per campo con un altro oggetto.
     * @param[in] o oggetto da confrontare.
     * @return true se @p o è una prenotazione con gli stessi valori, serie compresa.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Prenotazione)) {
            return false;
        }
        Prenotazione altra = (Prenotazione) o;
        return id.equals(altra.id) && codiceAula.equals(altra.codiceAula)
                && emailDocente.equals(altra.emailDocente) && tipo == altra.tipo
                && denominazione.equals(altra.denominazione)
                && intervallo.equals(altra.intervallo) && Objects.equals(serie, altra.serie);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     * @return il codice hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, codiceAula, emailDocente, tipo, denominazione, intervallo, serie);
    }

    /**
     * @brief Restituisce una rappresentazione testuale, utile per il debug.
     * @return la stringa con i valori principali.
     */
    @Override
    public String toString() {
        return "Prenotazione[" + intervallo + ", aula=" + codiceAula + ", docente=" + emailDocente
                + ", " + tipo + " \"" + denominazione + "\"" + (serie == null ? "" : ", " + serie) + "]";
    }
}
