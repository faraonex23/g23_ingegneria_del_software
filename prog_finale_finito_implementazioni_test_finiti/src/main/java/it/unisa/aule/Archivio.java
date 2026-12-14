package it.unisa.aule.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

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
        return Collections.unmodifiableList(aule);
    }

    /**
     * @brief Restituisce i docenti.
     * @return vista non modificabile dei docenti.
     */
    public Collection<Docente> docenti() {
        return Collections.unmodifiableList(docenti);
    }

    /**
     * @brief Restituisce le prenotazioni.
     * @return vista non modificabile delle prenotazioni.
     */
    public Collection<Prenotazione> prenotazioni() {
        return Collections.unmodifiableList(prenotazioni);
    }

    /**
     * @brief Cerca un'aula per codice.
     * @param[in] codice codice dell'aula.
     * @return l'aula, oppure un Optional vuoto se non esiste.
     */
    public Optional<Aula> aula(String codice) {
        return aule.stream().filter(a -> a.getCodice().equals(codice)).findFirst();
    }

    /**
     * @brief Cerca un docente per e-mail, senza distinguere maiuscole e minuscole.
     * @param[in] email e-mail del docente.
     * @return il docente, oppure un Optional vuoto se non esiste.
     */
    public Optional<Docente> docente(String email) {
        return docenti.stream().filter(d -> d.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    /**
     * @brief Cerca una prenotazione per identificativo.
     * @param[in] id identificativo della prenotazione.
     * @return la prenotazione, oppure un Optional vuoto se non esiste.
     */
    public Optional<Prenotazione> prenotazione(UUID id) {
        return prenotazioni.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    /**
     * @brief Aggiunge un'aula.
     * @param[in] a aula da aggiungere.
     * @pre a != null e nessuna aula ha lo stesso codice (verificato da AulaService).
     * @post aula(a.getCodice()) restituisce @p a.
     */
    public void inserisciAula(Aula a) {
        aule.add(Objects.requireNonNull(a));
    }

    /**
     * @brief Aggiunge un docente.
     * @param[in] d docente da aggiungere.
     * @pre d != null e nessun docente ha la stessa e-mail (verificato da DocenteService).
     * @post docente(d.getEmail()) restituisce @p d.
     */
    public void inserisciDocente(Docente d) {
        docenti.add(Objects.requireNonNull(d));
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
        Set<UUID> ids = new HashSet<>();
        for (Prenotazione nuova : p) {
            ids.add(Objects.requireNonNull(nuova).getId());
        }
        prenotazioni.removeIf(esistente -> ids.contains(esistente.getId()));
        prenotazioni.addAll(p);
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
        sostituisci(aule, a, x -> x.getCodice().equals(a.getCodice()));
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
        sostituisci(docenti, d, x -> x.getEmail().equals(d.getEmail()));
    }

    /**
     * @brief Rimuove un'aula e, a cascata, le sue prenotazioni.
     * @param[in] codice codice dell'aula.
     * @post nessuna aula e nessuna prenotazione hanno codice @p codice.
     */
    public void rimuoviAula(String codice) {
        aule.removeIf(a -> a.getCodice().equals(codice));
        prenotazioni.removeIf(p -> p.getCodiceAula().equals(codice));
    }

    /**
     * @brief Rimuove un docente e, a cascata, le sue prenotazioni.
     * @param[in] email e-mail del docente.
     * @post nessun docente e nessuna prenotazione hanno e-mail @p email.
     */
    public void rimuoviDocente(String email) {
        docenti.removeIf(d -> d.getEmail().equalsIgnoreCase(email));
        prenotazioni.removeIf(p -> p.getEmailDocente().equalsIgnoreCase(email));
    }

    /**
     * @brief Rimuove le prenotazioni indicate.
     * @param[in] ids identificativi delle prenotazioni da rimuovere.
     * @post nessuna prenotazione ha un identificativo contenuto in @p ids.
     */
    public void rimuoviPrenotazioni(Collection<UUID> ids) {
        Set<UUID> daRimuovere = new HashSet<>(ids);
        prenotazioni.removeIf(p -> daRimuovere.contains(p.getId()));
    }

    /**
     * @brief Restituisce una copia dell'archivio.
     *
     * Le liste sono duplicate, gli elementi (immutabili) sono condivisi.
     * @return un nuovo archivio con gli stessi elementi.
     * @post modificare la copia non modifica l'archivio corrente.
     */
    public Archivio copia() {
        Archivio copia = new Archivio();
        copia.aule.addAll(aule);
        copia.docenti.addAll(docenti);
        copia.prenotazioni.addAll(prenotazioni);
        return copia;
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
        // La deserializzazione non richiama i costruttori: le liste stesse
        // potrebbero mancare e gli elementi violare le loro invarianti.
        if (aule == null || docenti == null || prenotazioni == null) {
            throw new ValidazioneException("archivio", "Archivio incompleto");
        }
        Set<String> codici = new HashSet<>();
        for (Aula a : aule) {
            Vincoli.nonNullo("aula", a);
            new Aula(a.getCodice(), a.getNome(), a.getEdificio(), a.getPiano(), a.getCapienza());
            if (!codici.add(a.getCodice())) {
                throw new ValidazioneException("codice", "Codice aula duplicato: " + a.getCodice());
            }
        }
        Set<String> email = new HashSet<>();
        for (Docente d : docenti) {
            Vincoli.nonNullo("docente", d);
            Docente controllato = new Docente(d.getEmail(), d.getNome(), d.getCognome());
            if (!controllato.getEmail().equals(d.getEmail()) || !email.add(d.getEmail())) {
                throw new ValidazioneException("email", "E-mail docente non valida o duplicata: " + d.getEmail());
            }
        }
        Set<UUID> ids = new HashSet<>();
        Map<UUID, LocalDate> terminiSerie = new HashMap<>();
        for (Prenotazione p : prenotazioni) {
            verificaPrenotazione(p, codici, email, ids, terminiSerie);
        }
    }

    /**
     * @brief Controlli di integrità su una singola prenotazione caricata.
     * @param[in] p prenotazione da controllare.
     * @param[in] codici codici delle aule presenti.
     * @param[in] email e-mail dei docenti presenti.
     * @param[in,out] ids identificativi già incontrati; vi aggiunge quello di @p p.
     * @param[in,out] terminiSerie termine registrato per ogni serie già incontrata.
     * @throws ValidazioneException se un controllo fallisce.
     */
    private static void verificaPrenotazione(Prenotazione p, Set<String> codici, Set<String> email,
                                             Set<UUID> ids, Map<UUID, LocalDate> terminiSerie) {
        Vincoli.nonNullo("prenotazione", p);
        Intervallo i = Vincoli.nonNullo("intervallo", p.getIntervallo());
        new Intervallo(i.getData(), i.getInizio(), i.getFine());
        Serie serie = p.getSerie().orElse(null);
        if (serie != null) {
            serie = new Serie(serie.getId(), serie.getDataTermine());
        }
        new Prenotazione(p.getId(), p.getCodiceAula(), p.getEmailDocente(), p.getTipo(),
                p.getDenominazione(), i, serie);
        if (!ids.add(p.getId())) {
            throw new ValidazioneException("id", "Identificativo di prenotazione duplicato: " + p.getId());
        }
        if (!codici.contains(p.getCodiceAula())) {
            throw new ValidazioneException("aula", "Prenotazione riferita a un'aula inesistente: " + p.getCodiceAula());
        }
        if (!email.contains(p.getEmailDocente())) {
            throw new ValidazioneException("docente", "Prenotazione riferita a un docente inesistente: " + p.getEmailDocente());
        }
        if (serie != null) {
            LocalDate termine = terminiSerie.putIfAbsent(serie.getId(), serie.getDataTermine());
            if (termine != null && !termine.equals(serie.getDataTermine())) {
                throw new ValidazioneException("termine", "Termini diversi nella stessa serie: " + serie.getId());
            }
            if (i.getData().isAfter(serie.getDataTermine())) {
                throw new ValidazioneException("termine", "Occorrenza successiva al termine della serie: " + serie.getId());
            }
        }
    }

    /**
     * @brief Sostituisce in una lista l'unico elemento che soddisfa un criterio.
     * @param[in,out] lista lista da modificare.
     * @param[in] nuovo elemento da inserire al posto di quello trovato.
     * @param[in] stessoId criterio che riconosce l'elemento con lo stesso identificativo.
     * @pre esiste un elemento che soddisfa @p stessoId.
     * @throws IllegalArgumentException se nessun elemento soddisfa @p stessoId.
     */
    private static <T> void sostituisci(List<T> lista, T nuovo, Predicate<T> stessoId) {
        Objects.requireNonNull(nuovo);
        for (int k = 0; k < lista.size(); k++) {
            if (stessoId.test(lista.get(k))) {
                lista.set(k, nuovo);
                return;
            }
        }
        throw new IllegalArgumentException("Elemento da sostituire inesistente");
    }
}
