package it.unisa.aule.service;

import it.unisa.aule.model.Docente;
import it.unisa.aule.model.ValidazioneException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @brief Operazioni dei casi d'uso sui docenti (UC-06 – UC-09).
 *
 * Verifica l'unicità delle e-mail prima di inserire nell'archivio.
 */
public class DocenteService {

    /** Ordine alfabetico per cognome, poi nome, poi e-mail (FI-DOC-06). */
    public static final Comparator<Docente> PER_COGNOME_NOME =
            Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Docente::getEmail);

    private final ContestoArchivio contesto;

    /**
     * @brief Crea il servizio.
     * @param[in] contesto contesto dell'archivio, non nullo.
     */
    public DocenteService(ContestoArchivio contesto) {
        this.contesto = contesto;
    }

    /**
     * @brief Aggiunge un docente (UC-06).
     * @param[in] d docente da aggiungere, non nullo.
     * @pre d != null.
     * @post il docente è salvato nell'archivio.
     * @throws ValidazioneException se l'e-mail è già registrata.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void aggiungi(Docente d) {
        Objects.requireNonNull(d, "d");
        if (contesto.archivio().docente(d.getEmail()).isPresent()) {
            throw new ValidazioneException("email", "Esiste già un docente con e-mail " + d.getEmail());
        }
        contesto.applica(archivio -> archivio.inserisciDocente(d));
    }

    /**
     * @brief Modifica un docente esistente sostituendolo (UC-07).
     * @param[in] d nuova versione del docente, con la stessa e-mail.
     * @pre d != null.
     * @post il docente è sostituito; le prenotazioni collegate sono invariate.
     * @throws ValidazioneException se non esiste un docente con quell'e-mail.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void modifica(Docente d) {
        Objects.requireNonNull(d, "d");
        richiediEsistente(d.getEmail());
        contesto.applica(archivio -> archivio.sostituisciDocente(d));
    }

    /**
     * @brief Elimina un docente e le sue prenotazioni (UC-08).
     * @param[in] email e-mail del docente.
     * @pre esiste un docente con e-mail @p email.
     * @post il docente e tutte le sue prenotazioni sono rimossi.
     * @throws ValidazioneException se il docente non esiste.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void elimina(String email) {
        richiediEsistente(email);
        contesto.applica(archivio -> archivio.rimuoviDocente(email));
    }

    /**
     * @brief Conta le prenotazioni di un docente, per la conferma di eliminazione (IU-CNF-02).
     * @param[in] email e-mail del docente.
     * @return numero di prenotazioni collegate.
     */
    public int contaPrenotazioni(String email) {
        return (int) contesto.archivio().prenotazioni().stream()
                .filter(p -> p.getEmailDocente().equalsIgnoreCase(email))
                .count();
    }

    /**
     * @brief Cerca i docenti che soddisfano un filtro (UC-09).
     * @param[in] filtro criterio di ricerca.
     * @return i docenti che soddisfano @p filtro, ordinati per cognome e nome.
     */
    public List<Docente> cerca(Predicate<Docente> filtro) {
        return contesto.archivio().docenti().stream()
                .filter(filtro)
                .sorted(PER_COGNOME_NOME)
                .collect(Collectors.toList());
    }

    /**
     * @brief Filtro dei docenti per cognome (FI-DOC-05).
     * @param[in] cognome testo da cercare nel cognome, senza distinguere maiuscole e minuscole.
     * @return un predicato vero per i docenti il cui cognome contiene @p cognome.
     */
    public Predicate<Docente> perCognome(String cognome) {
        String cercato = cognome.trim().toLowerCase(Locale.ROOT);
        return d -> d.getCognome().toLowerCase(Locale.ROOT).contains(cercato);
    }

    /**
     * @brief Filtro dei docenti per e-mail istituzionale (FI-DOC-04).
     * @param[in] email e-mail da cercare, senza distinguere maiuscole e minuscole.
     * @return un predicato vero per il docente con e-mail @p email.
     */
    public Predicate<Docente> perEmail(String email) {
        String cercata = email.trim();
        return d -> d.getEmail().equalsIgnoreCase(cercata);
    }

    /**
     * @brief Verifica che esista un docente con l'e-mail indicata.
     * @param[in] email e-mail del docente.
     * @throws ValidazioneException se il docente non esiste.
     */
    private void richiediEsistente(String email) {
        if (!contesto.archivio().docente(email).isPresent()) {
            throw new ValidazioneException("email", "Non esiste un docente con e-mail " + email);
        }
    }
}
