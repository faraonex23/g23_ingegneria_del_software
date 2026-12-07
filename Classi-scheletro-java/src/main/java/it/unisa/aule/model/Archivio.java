package it.unisa.aule.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/**
 * @brief Insieme di aule, docenti e prenotazioni.
 *
 * Le collezioni sono esposte in sola lettura. L'unicità degli identificativi
 * è verificata dai Service: per Archivio è una precondizione dei metodi inserisci….
 * @invariant ogni prenotazione riferisce un'aula e un docente presenti (ED-VNC-04).
 */
public class Archivio implements Serializable {

    private static final long serialVersionUID = 1L;

    private final ArrayList<Aula> aule = new ArrayList<>();
    private final ArrayList<Docente> docenti = new ArrayList<>();
    private final ArrayList<Prenotazione> prenotazioni = new ArrayList<>();

    /**
     * @brief Crea un archivio vuoto.
     * @post aule(), docenti() e prenotazioni() sono vuote.
     */
    public Archivio() {
    }

    /**
     * @brief Restituisce le aule.
     * @return vista non modificabile delle aule.
     */
    public Collection<Aula> aule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce i docenti.
     * @return vista non modificabile dei docenti.
     */
    public Collection<Docente> docenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni.
     * @return vista non modificabile delle prenotazioni.
     */
    public Collection<Prenotazione> prenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca un'aula per codice.
     * @param[in] codice codice dell'aula.
     * @return l'aula, oppure un Optional vuoto se non esiste.
     */
    public Optional<Aula> aula(String codice) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca un docente per e-mail, senza distinguere maiuscole e minuscole.
     * @param[in] email e-mail del docente.
     * @return il docente, oppure un Optional vuoto se non esiste.
     */
    public Optional<Docente> docente(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca una prenotazione per identificativo.
     * @param[in] id identificativo della prenotazione.
     * @return la prenotazione, oppure un Optional vuoto se non esiste.
     */
    public Optional<Prenotazione> prenotazione(UUID id) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiunge un'aula.
     * @param[in] a aula da aggiungere.
     * @pre a != null e nessuna aula ha lo stesso codice (verificato da AulaService).
     * @post aula(a.getCodice()) restituisce @p a.
     */
    public void inserisciAula(Aula a) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiunge un docente.
     * @param[in] d docente da aggiungere.
     * @pre d != null e nessun docente ha la stessa e-mail (verificato da DocenteService).
     * @post docente(d.getEmail()) restituisce @p d.
     */
    public void inserisciDocente(Docente d) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiunge un insieme di prenotazioni; quelle con identificativo già presente
     *        sostituiscono l'esistente.
     * @param[in] p prenotazioni da aggiungere o sostituire.
     * @pre p != null; aule e docenti riferiti esistono.
     * @post tutte le prenotazioni di @p p sono presenti; l'archivio non contiene due
     *       prenotazioni con lo stesso identificativo.
     */
    public void inserisciPrenotazioni(Collection<Prenotazione> p) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Sostituisce un'aula con una nuova versione con lo stesso codice.
     *
     * Le prenotazioni collegate non vengono toccate.
     * @param[in] a nuova versione dell'aula.
     * @pre a != null ed esiste un'aula con codice a.getCodice().
     * @post aula(a.getCodice()) restituisce @p a; prenotazioni() è invariata.
     */
    public void sostituisciAula(Aula a) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Sostituisce un docente con una nuova versione con la stessa e-mail.
     *
     * Le prenotazioni collegate non vengono toccate.
     * @param[in] d nuova versione del docente.
     * @pre d != null ed esiste un docente con e-mail d.getEmail().
     * @post docente(d.getEmail()) restituisce @p d; prenotazioni() è invariata.
     */
    public void sostituisciDocente(Docente d) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove un'aula e, a cascata, le sue prenotazioni.
     * @param[in] codice codice dell'aula.
     * @post nessuna aula e nessuna prenotazione hanno codice @p codice.
     */
    public void rimuoviAula(String codice) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove un docente e, a cascata, le sue prenotazioni.
     * @param[in] email e-mail del docente.
     * @post nessun docente e nessuna prenotazione hanno e-mail @p email.
     */
    public void rimuoviDocente(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove le prenotazioni indicate.
     * @param[in] ids identificativi delle prenotazioni da rimuovere.
     * @post nessuna prenotazione ha un identificativo contenuto in @p ids.
     */
    public void rimuoviPrenotazioni(Collection<UUID> ids) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce una copia dell'archivio.
     *
     * Le liste sono duplicate, gli elementi (immutabili) sono condivisi.
     * @return un nuovo archivio con gli stessi elementi.
     * @post modificare la copia non modifica l'archivio corrente.
     */
    public Archivio copia() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Controlla l'integrità dopo il caricamento da file.
     *
     * Verifica campi, unicità degli identificativi, riferimenti a aule e docenti
     * e coerenza delle serie (stessa data di termine, nessuna occorrenza oltre il termine).
     * @post l'archivio non è modificato.
     * @throws ValidazioneException se un controllo fallisce.
     */
    public void verificaIntegrita() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
