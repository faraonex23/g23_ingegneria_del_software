package it.unisa.aule.service;

import it.unisa.aule.model.Aula;
import it.unisa.aule.model.Intervallo;
import java.util.List;
import java.util.function.Predicate;

/**
 * @brief Operazioni dei casi d'uso sulle aule (UC-02 – UC-05).
 *
 * Verifica l'unicità dei codici prima di inserire nell'archivio.
 */
public class AulaService {

    private final ContestoArchivio contesto;

    /**
     * @brief Crea il servizio.
     * @param[in] contesto contesto dell'archivio, non nullo.
     */
    public AulaService(ContestoArchivio contesto) {
        this.contesto = contesto;
    }

    /**
     * @brief Aggiunge un'aula (UC-02).
     * @param[in] a aula da aggiungere, non nulla.
     * @pre a != null.
     * @post l'aula è salvata nell'archivio.
     * @throws ValidazioneException se esiste già un'aula con lo stesso codice.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void aggiungi(Aula a) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica un'aula esistente sostituendola (UC-03).
     * @param[in] a nuova versione dell'aula, con lo stesso codice.
     * @pre a != null.
     * @post l'aula è sostituita; le prenotazioni collegate sono invariate.
     * @throws ValidazioneException se non esiste un'aula con quel codice.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void modifica(Aula a) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un'aula e le sue prenotazioni (UC-04).
     * @param[in] codice codice dell'aula.
     * @pre esiste un'aula con codice @p codice.
     * @post l'aula e tutte le sue prenotazioni sono rimosse.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void elimina(String codice) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conta le prenotazioni di un'aula, per la conferma di eliminazione (IU-CNF-02).
     * @param[in] codice codice dell'aula.
     * @return numero di prenotazioni collegate.
     */
    public int contaPrenotazioni(String codice) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule che soddisfano un filtro (UC-05).
     * @param[in] filtro criterio di ricerca.
     * @return le aule che soddisfano @p filtro, eventualmente nessuna.
     */
    public List<Aula> cerca(Predicate<Aula> filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il filtro delle aule libere in un intervallo (FI-AUL-07).
     * @param[in] i data e fascia oraria richieste.
     * @return un predicato vero per le aule senza prenotazioni sovrapposte a @p i.
     */
    public Predicate<Aula> disponibile(Intervallo i) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Filtro delle aule per nome (FI-AUL-04).
     * @param[in] nome testo da cercare nel nome, senza distinguere maiuscole e minuscole.
     * @return un predicato vero per le aule il cui nome contiene @p nome.
     */
    public Predicate<Aula> perNome(String nome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Filtro delle aule per codice identificativo (FI-AUL-05).
     * @param[in] codice codice da cercare.
     * @return un predicato vero per l'aula con codice @p codice.
     */
    public Predicate<Aula> perCodice(String codice) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Filtro delle aule per capienza minima (FI-AUL-06).
     * @param[in] n capienza minima richiesta.
     * @return un predicato vero per le aule con capienza maggiore o uguale a @p n.
     */
    public Predicate<Aula> capienzaMinima(int n) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
