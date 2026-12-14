package it.unisa.aule.service;

import it.unisa.aule.model.Archivio;
import it.unisa.aule.model.Docente;
import it.unisa.aule.model.Intervallo;
import it.unisa.aule.model.Prenotazione;
import it.unisa.aule.model.Serie;
import it.unisa.aule.model.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @brief Operazioni dei casi d'uso sulle prenotazioni (UC-10 – UC-13).
 *
 * Ambito singolo e serie futura hanno metodi distinti; filtri e ordinamenti
 * sono forniti come Predicate e Comparator.
 */
public class PrenotazioneService {

    private final ContestoArchivio contesto;
    private final VerificaConflitti verifica;
    private final GeneratoreRicorrenza generatore;

    /**
     * @brief Crea il servizio.
     * @param[in] contesto contesto dell'archivio, non nullo.
     * @param[in] verifica verificatore dei conflitti, non nullo.
     * @param[in] generatore generatore delle ricorrenze, non nullo.
     */
    public PrenotazioneService(ContestoArchivio contesto, VerificaConflitti verifica,
                               GeneratoreRicorrenza generatore) {
        this.contesto = contesto;
        this.verifica = verifica;
        this.generatore = generatore;
    }

    /**
     * @brief Crea una prenotazione singola (UC-10).
     * @param[in] d dati della prenotazione.
     * @pre d != null.
     * @post la prenotazione è salvata, oppure nulla cambia.
     * @throws ValidazioneException se aula o docente non esistono.
     * @throws ConflittoException in caso di sovrapposizione.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void creaSingola(DatiPrenotazione d) {
        Objects.requireNonNull(d, "d");
        richiediNonPassato(d.getIntervallo());
        Prenotazione nuova = nuovaPrenotazione(d, d.getIntervallo(), null);
        salva(Collections.singletonList(nuova), Collections.<Prenotazione>emptyList());
    }

    /**
     * @brief Crea una serie settimanale (UC-10, FI-PRE-02).
     * @param[in] d dati della prima occorrenza.
     * @param[in] termine data di termine della serie.
     * @pre d != null e termine != null.
     * @post tutte le occorrenze sono salvate con la stessa serie, oppure nessuna.
     * @throws ValidazioneException se aula o docente non esistono o @p termine precede la data iniziale.
     * @throws ConflittoException se almeno un'occorrenza si sovrappone.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void creaSerie(DatiPrenotazione d, LocalDate termine) {
        Objects.requireNonNull(d, "d");
        richiediDato("intervallo", d.getIntervallo());
        richiediNonPassato(d.getIntervallo());
        List<Intervallo> intervalli = generatore.genera(d.getIntervallo(), termine);
        Serie serie = new Serie(UUID.randomUUID(), termine);
        List<Prenotazione> nuove = new ArrayList<>();
        for (Intervallo i : intervalli) {
            nuove.add(nuovaPrenotazione(d, i, serie));
        }
        salva(nuove, Collections.<Prenotazione>emptyList());
    }

    /**
     * @brief Modifica una sola occorrenza (UC-11); l'occorrenza resta nella serie.
     * @param[in] id identificativo della prenotazione.
     * @param[in] m nuovi valori.
     * @pre esiste una prenotazione con identificativo @p id.
     * @post aggiornata solo l'occorrenza scelta; in caso di conflitto nulla cambia.
     * @throws ValidazioneException se la prenotazione è in una serie e la nuova data è
     *         successiva al termine della serie.
     * @throws ConflittoException in caso di sovrapposizione.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void modificaSingola(UUID id, ModificaPrenotazione m) {
        Objects.requireNonNull(m, "m");
        Prenotazione originale = richiedi(id);
        richiediNonPassato(m.getIntervallo());
        Prenotazione modificata = new Prenotazione(id, originale.getCodiceAula(),
                originale.getEmailDocente(), m.getTipo(), m.getDenominazione(),
                m.getIntervallo(), originale.getSerie().orElse(null));
        Optional<Serie> serie = originale.getSerie();
        if (serie.isPresent() && m.getIntervallo().getData().isAfter(serie.get().getDataTermine())) {
            throw new ValidazioneException("data",
                    "La nuova data non può essere successiva al termine della serie ("
                    + serie.get().getDataTermine() + ")");
        }
        salva(Collections.singletonList(modificata), Collections.<Prenotazione>emptyList());
    }

    /**
     * @brief Modifica l'occorrenza scelta e le successive della serie (UC-11).
     * @param[in] id identificativo dell'occorrenza scelta.
     * @param[in] m nuovi valori.
     * @param[in] termine nuova data di termine della serie.
     * @pre la prenotazione appartiene a una serie; @p termine non precede la nuova data.
     * @post aggiornate l'occorrenza scelta e le successive; le precedenti, con il nuovo
     *       termine, sostituiscono le esistenti (stesso identificativo, nessun duplicato);
     *       in caso di conflitto nulla cambia.
     * @throws ValidazioneException se @p termine precede la nuova data.
     * @throws ConflittoException in caso di sovrapposizione.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void modificaDaQui(UUID id, ModificaPrenotazione m, LocalDate termine) {
        Objects.requireNonNull(m, "m");
        Prenotazione scelta = richiedi(id);
        Serie serie = richiediSerie(scelta);
        Intervallo nuovoIntervallo = richiediDato("intervallo", m.getIntervallo());
        richiediNonPassato(nuovoIntervallo);
        if (termine == null || termine.isBefore(nuovoIntervallo.getData())) {
            throw new ValidazioneException("termine",
                    "La data di termine non può precedere la nuova data dell'occorrenza");
        }
        LocalDate dataScelta = scelta.getIntervallo().getData();
        long spostamento = ChronoUnit.DAYS.between(dataScelta, nuovoIntervallo.getData());
        List<Prenotazione> future = occorrenze(serie, p -> !p.getIntervallo().getData().isBefore(dataScelta));
        List<Prenotazione> precedenti = occorrenze(serie, p -> p.getIntervallo().getData().isBefore(dataScelta));

        // Se restano occorrenze precedenti la serie si divide: le modificate ricevono una nuova serie.
        Serie serieModificate = precedenti.isEmpty()
                ? new Serie(serie.getId(), termine)
                : new Serie(UUID.randomUUID(), termine);

        List<Prenotazione> nuove = new ArrayList<>();
        for (Prenotazione f : future) {
            LocalDate data = f.getIntervallo().getData().plusDays(spostamento);
            if (!data.isAfter(termine)) {
                Intervallo i = new Intervallo(data, nuovoIntervallo.getInizio(), nuovoIntervallo.getFine());
                nuove.add(new Prenotazione(f.getId(), f.getCodiceAula(), f.getEmailDocente(),
                        m.getTipo(), m.getDenominazione(), i, serieModificate));
            }
        }
        // Termine posticipato: nuove occorrenze settimanali dopo l'ultima e dopo il vecchio
        // termine (traslato come le altre date), senza far ricomparire le date eliminate
        // in precedenza, comprese quelle in coda alla serie.
        if (termine.isAfter(serie.getDataTermine())) {
            Prenotazione ultima = nuove.get(nuove.size() - 1);
            LocalDate vecchioTermine = serie.getDataTermine().plusDays(spostamento);
            List<Intervallo> estensione = generatore.genera(ultima.getIntervallo(), termine);
            for (Intervallo i : estensione.subList(1, estensione.size())) {
                if (i.getData().isAfter(vecchioTermine)) {
                    nuove.add(new Prenotazione(UUID.randomUUID(), ultima.getCodiceAula(),
                            ultima.getEmailDocente(), m.getTipo(), m.getDenominazione(), i, serieModificate));
                }
            }
        }
        salva(nuove, conNuovoTermine(precedenti), identificativi(future));
    }

    /**
     * @brief Elimina una sola occorrenza (UC-12).
     * @param[in] id identificativo della prenotazione.
     * @pre esiste una prenotazione con identificativo @p id.
     * @post la prenotazione è rimossa.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void eliminaSingola(UUID id) {
        richiedi(id);
        contesto.applica(archivio -> archivio.rimuoviPrenotazioni(Collections.singleton(id)));
    }

    /**
     * @brief Elimina l'occorrenza scelta e le successive della serie (UC-12).
     * @param[in] id identificativo dell'occorrenza scelta.
     * @pre la prenotazione appartiene a una serie.
     * @post rimosse l'occorrenza scelta e le successive; le precedenti,
     *       con il nuovo termine (data dell'ultima rimasta), sostituiscono le esistenti.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void eliminaDaQui(UUID id) {
        Prenotazione scelta = richiedi(id);
        Serie serie = richiediSerie(scelta);
        LocalDate dataScelta = scelta.getIntervallo().getData();
        Set<UUID> future = identificativi(
                occorrenze(serie, p -> !p.getIntervallo().getData().isBefore(dataScelta)));
        List<Prenotazione> precedenti = conNuovoTermine(
                occorrenze(serie, p -> p.getIntervallo().getData().isBefore(dataScelta)));
        contesto.applica(archivio -> {
            archivio.rimuoviPrenotazioni(future);
            archivio.inserisciPrenotazioni(precedenti);
        });
    }

    /**
     * @brief Restituisce le prenotazioni filtrate e ordinate (UC-13).
     * @param[in] filtro criterio di selezione.
     * @param[in] ordine criterio di ordinamento.
     * @return le prenotazioni che soddisfano @p filtro, ordinate secondo @p ordine.
     */
    public List<Prenotazione> elenco(Predicate<Prenotazione> filtro, Comparator<Prenotazione> ordine) {
        return contesto.archivio().prenotazioni().stream()
                .filter(filtro)
                .sorted(ordine)
                .collect(Collectors.toList());
    }

    /**
     * @brief Filtro delle prenotazioni di un'aula (FI-PRE-06).
     * @param[in] codice codice dell'aula.
     * @return un predicato vero per le prenotazioni dell'aula @p codice.
     */
    public Predicate<Prenotazione> perAula(String codice) {
        return p -> p.getCodiceAula().equals(codice);
    }

    /**
     * @brief Filtro delle prenotazioni di un docente (FI-PRE-07).
     * @param[in] email e-mail del docente.
     * @return un predicato vero per le prenotazioni del docente @p email.
     */
    public Predicate<Prenotazione> perDocente(String email) {
        return p -> p.getEmailDocente().equalsIgnoreCase(email);
    }

    /**
     * @brief Ordinamento predefinito per data e ora di inizio (FI-PRE-05).
     * @return il comparatore per data e ora di inizio.
     */
    public Comparator<Prenotazione> perDataOra() {
        return Comparator.comparing((Prenotazione p) -> p.getIntervallo().getData())
                .thenComparing(p -> p.getIntervallo().getInizio())
                .thenComparing(p -> p.getIntervallo().getFine())
                .thenComparing(Prenotazione::getCodiceAula);
    }

    /**
     * @brief Ordinamento per data e cognome/nome del docente (FI-PRE-08).
     * @return il comparatore per data e docente.
     */
    public Comparator<Prenotazione> perDataDocente() {
        Map<String, Docente> docenti = new HashMap<>();
        for (Docente d : contesto.archivio().docenti()) {
            docenti.put(d.getEmail(), d);
        }
        Function<Prenotazione, String> cognomeNome = p -> {
            Docente d = docenti.get(p.getEmailDocente());
            return d == null ? p.getEmailDocente() : d.getCognome() + " " + d.getNome();
        };
        return Comparator.comparing((Prenotazione p) -> p.getIntervallo().getData())
                .thenComparing(cognomeNome, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(p -> p.getIntervallo().getInizio());
    }

    /**
     * @brief Crea una nuova occorrenza dopo aver verificato che aula e docente esistano.
     * @param[in] d dati della prenotazione.
     * @param[in] i intervallo dell'occorrenza.
     * @param[in] serie serie di appartenenza, oppure null.
     * @return la nuova prenotazione, con identificativo generato.
     * @throws ValidazioneException se aula o docente non esistono o un campo non è valido.
     */
    private Prenotazione nuovaPrenotazione(DatiPrenotazione d, Intervallo i, Serie serie) {
        Archivio archivio = contesto.archivio();
        if (d.getCodiceAula() == null || !archivio.aula(d.getCodiceAula()).isPresent()) {
            throw new ValidazioneException("aula", "Aula inesistente: " + d.getCodiceAula());
        }
        Optional<Docente> docente = d.getEmailDocente() == null
                ? Optional.<Docente>empty() : archivio.docente(d.getEmailDocente());
        if (!docente.isPresent()) {
            throw new ValidazioneException("docente", "Docente inesistente: " + d.getEmailDocente());
        }
        return new Prenotazione(UUID.randomUUID(), d.getCodiceAula(), docente.get().getEmail(),
                d.getTipo(), d.getDenominazione(), i, serie);
    }

    /**
     * @brief Salva nuove prenotazioni, senza escluderne alcuna dal controllo dei conflitti.
     * @param[in] nuove prenotazioni da inserire o sostituire.
     * @param[in] daReinserire prenotazioni esistenti da reinserire senza controlli (es. con nuovo termine).
     */
    private void salva(List<Prenotazione> nuove, List<Prenotazione> daReinserire) {
        salva(nuove, daReinserire, identificativi(nuove));
    }

    /**
     * @brief Verifica i conflitti e, se non ce ne sono, applica la modifica in modo atomico.
     *
     * Le prenotazioni con identificativo in @p escluse sono ignorate nel controllo e
     * rimosse dall'archivio prima dell'inserimento di @p nuove e @p daReinserire.
     * @param[in] nuove prenotazioni da inserire o sostituire.
     * @param[in] daReinserire prenotazioni esistenti da reinserire senza controlli.
     * @param[in] escluse identificativi delle prenotazioni sostituite.
     * @throws ConflittoException se una nuova prenotazione si sovrappone a un'altra.
     */
    private void salva(List<Prenotazione> nuove, List<Prenotazione> daReinserire, Set<UUID> escluse) {
        List<Conflitto> conflitti = verifica.trova(nuove, contesto.archivio().prenotazioni(), escluse);
        if (!conflitti.isEmpty()) {
            throw new ConflittoException(conflitti);
        }
        List<Prenotazione> tutte = new ArrayList<>(daReinserire);
        tutte.addAll(nuove);
        contesto.applica(archivio -> {
            archivio.rimuoviPrenotazioni(escluse);
            archivio.inserisciPrenotazioni(tutte);
        });
    }

    /**
     * @brief Restituisce la prenotazione con l'identificativo indicato.
     * @param[in] id identificativo cercato.
     * @return la prenotazione.
     * @throws ValidazioneException se non esiste.
     */
    private Prenotazione richiedi(UUID id) {
        Optional<Prenotazione> p = id == null
                ? Optional.<Prenotazione>empty() : contesto.archivio().prenotazione(id);
        if (!p.isPresent()) {
            throw new ValidazioneException("id", "Prenotazione inesistente: " + id);
        }
        return p.get();
    }

    /**
     * @brief Restituisce la serie di una prenotazione che deve appartenervi.
     * @param[in] p prenotazione.
     * @return la serie di @p p.
     * @throws ValidazioneException se @p p è una prenotazione singola.
     */
    private static Serie richiediSerie(Prenotazione p) {
        Optional<Serie> serie = p.getSerie();
        if (!serie.isPresent()) {
            throw new ValidazioneException("serie", "La prenotazione non appartiene a una serie");
        }
        return serie.get();
    }

    /**
     * @brief Restituisce le occorrenze di una serie che soddisfano un criterio, in ordine di data.
     * @param[in] serie serie di riferimento.
     * @param[in] criterio criterio sulle occorrenze.
     * @return le occorrenze trovate, ordinate per data.
     */
    private List<Prenotazione> occorrenze(Serie serie, Predicate<Prenotazione> criterio) {
        return contesto.archivio().prenotazioni().stream()
                .filter(p -> p.getSerie().map(s -> s.getId().equals(serie.getId())).orElse(false))
                .filter(criterio)
                .sorted(Comparator.comparing(p -> p.getIntervallo().getData()))
                .collect(Collectors.toList());
    }

    /**
     * @brief Assegna alle occorrenze precedenti di una serie divisa il nuovo termine.
     *
     * Il termine diventa la data dell'ultima occorrenza rimasta; l'identificativo della serie non cambia.
     * @param[in] precedenti occorrenze precedenti, ordinate per data.
     * @return le stesse occorrenze con il nuovo termine (lista vuota se @p precedenti è vuota).
     */
    private static List<Prenotazione> conNuovoTermine(List<Prenotazione> precedenti) {
        if (precedenti.isEmpty()) {
            return precedenti;
        }
        Prenotazione ultima = precedenti.get(precedenti.size() - 1);
        Serie accorciata = new Serie(ultima.getSerie().get().getId(), ultima.getIntervallo().getData());
        return precedenti.stream().map(p -> p.conSerie(accorciata)).collect(Collectors.toList());
    }

    /**
     * @brief Raccoglie gli identificativi di un elenco di prenotazioni.
     * @param[in] prenotazioni prenotazioni.
     * @return l'insieme dei loro identificativi.
     */
    private static Set<UUID> identificativi(List<Prenotazione> prenotazioni) {
        return prenotazioni.stream().map(Prenotazione::getId).collect(Collectors.toSet());
    }

    /**
     * @brief Verifica che un dato obbligatorio sia presente.
     * @param[in] campo nome del campo, riportato nell'eccezione.
     * @param[in] valore valore da controllare.
     * @return @p valore.
     * @throws ValidazioneException se @p valore è nullo.
     */
    /**
     * @brief Rifiuta un intervallo che inizia prima dell'istante corrente.
     *
     * Vale per creazioni e modifiche: non si prenota né si sposta un'attività nel passato.
     * Il controllo non è in Intervallo perché le prenotazioni già trascorse devono
     * restare valide quando l'archivio viene ricaricato (verificaIntegrita).
     * Le occorrenze successive di una serie cadono dopo la prima, quindi basta controllare questa.
     * @param[in] i intervallo da controllare; se null il controllo è lasciato ai costruttori.
     * @throws ValidazioneException se data e ora di inizio sono già passate.
     */
    private static void richiediNonPassato(Intervallo i) {
        if (i != null && LocalDateTime.of(i.getData(), i.getInizio()).isBefore(LocalDateTime.now())) {
            throw new ValidazioneException("data",
                    "Non si può prenotare per una data e un orario già passati");
        }
    }

    private static <T> T richiediDato(String campo, T valore) {
        if (valore == null) {
            throw new ValidazioneException(campo, "Il campo " + campo + " è obbligatorio");
        }
        return valore;
    }
}
