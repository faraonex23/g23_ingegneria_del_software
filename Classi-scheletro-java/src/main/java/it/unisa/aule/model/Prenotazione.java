package it.unisa.aule.model;

import java.io.Serializable;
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce una copia della prenotazione associata a un'altra serie.
     * @param[in] s nuova serie di appartenenza, oppure null per renderla singola.
     * @return una nuova prenotazione con gli stessi dati e la serie indicata.
     * @post l'oggetto corrente non è modificato.
     */
    public Prenotazione conSerie(Serie s) {
        throw new UnsupportedOperationException("Da implementare");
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
}
