package it.unisa.aule.service;

import it.unisa.aule.model.Aula;
import it.unisa.aule.model.Intervallo;
import it.unisa.aule.model.Prenotazione;
import it.unisa.aule.model.ValidazioneException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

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
        Objects.requireNonNull(a, "a");
        if (contesto.archivio().aula(a.getCodice()).isPresent()) {
            throw new ValidazioneException("codice", "Esiste già un'aula con codice " + a.getCodice());
        }
        contesto.applica(archivio -> archivio.inserisciAula(a));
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
        Objects.requireNonNull(a, "a");
        richiediEsistente(a.getCodice());
        contesto.applica(archivio -> archivio.sostituisciAula(a));
    }

    /**
     * @brief Elimina un'aula e le sue prenotazioni (UC-04).
     * @param[in] codice codice dell'aula.
     * @pre esiste un'aula con codice @p codice.
     * @post l'aula e tutte le sue prenotazioni sono rimosse.
     * @throws ValidazioneException se l'aula non esiste.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void elimina(String codice) {
        richiediEsistente(codice);
        contesto.applica(archivio -> archivio.rimuoviAula(codice));
    }

    /**
     * @brief Conta le prenotazioni di un'aula, per la conferma di eliminazione (IU-CNF-02).
     * @param[in] codice codice dell'aula.
     * @return numero di prenotazioni collegate.
     */
    public int contaPrenotazioni(String codice) {
        return (int) contesto.archivio().prenotazioni().stream()
                .filter(p -> p.getCodiceAula().equals(codice))
                .count();
    }

    /**
     * @brief Cerca le aule che soddisfano un filtro (UC-05).
     * @param[in] filtro criterio di ricerca.
     * @return le aule che soddisfano @p filtro, ordinate per codice; eventualmente nessuna.
     */
    public List<Aula> cerca(Predicate<Aula> filtro) {
        return contesto.archivio().aule().stream()
                .filter(filtro)
                .sorted(Comparator.comparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * @brief Restituisce il filtro delle aule libere in un intervallo (FI-AUL-07).
     * @param[in] i data e fascia oraria richieste.
     * @return un predicato vero per le aule senza prenotazioni sovrapposte a @p i.
     */
    public Predicate<Aula> disponibile(Intervallo i) {
        Objects.requireNonNull(i, "i");
        Set<String> occupate = contesto.archivio().prenotazioni().stream()
                .filter(p -> p.getIntervallo().siSovrappone(i))
                .map(Prenotazione::getCodiceAula)
                .collect(Collectors.toSet());
        return a -> !occupate.contains(a.getCodice());
    }

    /**
     * @brief Filtro delle aule per nome (FI-AUL-04).
     * @param[in] nome testo da cercare nel nome, senza distinguere maiuscole e minuscole.
     * @return un predicato vero per le aule il cui nome contiene @p nome.
     */
    public Predicate<Aula> perNome(String nome) {
        String cercato = nome.trim().toLowerCase(Locale.ROOT);
        return a -> a.getNome().toLowerCase(Locale.ROOT).contains(cercato);
    }

    /**
     * @brief Filtro delle aule per codice identificativo (FI-AUL-05).
     * @param[in] codice codice da cercare, distinguendo maiuscole e minuscole.
     * @return un predicato vero per l'aula con codice @p codice.
     */
    public Predicate<Aula> perCodice(String codice) {
        String cercato = codice.trim();
        return a -> a.getCodice().equals(cercato);
    }

    /**
     * @brief Filtro delle aule per capienza minima (FI-AUL-06).
     * @param[in] n capienza minima richiesta.
     * @return un predicato vero per le aule con capienza maggiore o uguale a @p n.
     */
    public Predicate<Aula> capienzaMinima(int n) {
        return a -> a.getCapienza() >= n;
    }

    /**
     * @brief Verifica che esista un'aula con il codice indicato.
     * @param[in] codice codice dell'aula.
     * @throws ValidazioneException se l'aula non esiste.
     */
    private void richiediEsistente(String codice) {
        if (!contesto.archivio().aula(codice).isPresent()) {
            throw new ValidazioneException("codice", "Non esiste un'aula con codice " + codice);
        }
    }
}
