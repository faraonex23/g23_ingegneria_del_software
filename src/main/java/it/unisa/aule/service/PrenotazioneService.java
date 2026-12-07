package it.unisa.aule.service;

import it.unisa.aule.model.Prenotazione;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina una sola occorrenza (UC-12).
     * @param[in] id identificativo della prenotazione.
     * @pre esiste una prenotazione con identificativo @p id.
     * @post la prenotazione è rimossa.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void eliminaSingola(UUID id) {
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni filtrate e ordinate (UC-13).
     * @param[in] filtro criterio di selezione.
     * @param[in] ordine criterio di ordinamento.
     * @return le prenotazioni che soddisfano @p filtro, ordinate secondo @p ordine.
     */
    public List<Prenotazione> elenco(Predicate<Prenotazione> filtro, Comparator<Prenotazione> ordine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Filtro delle prenotazioni di un'aula (FI-PRE-06).
     * @param[in] codice codice dell'aula.
     * @return un predicato vero per le prenotazioni dell'aula @p codice.
     */
    public Predicate<Prenotazione> perAula(String codice) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Filtro delle prenotazioni di un docente (FI-PRE-07).
     * @param[in] email e-mail del docente.
     * @return un predicato vero per le prenotazioni del docente @p email.
     */
    public Predicate<Prenotazione> perDocente(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ordinamento predefinito per data e ora di inizio (FI-PRE-05).
     * @return il comparatore per data e ora di inizio.
     */
    public Comparator<Prenotazione> perDataOra() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ordinamento per data e cognome/nome del docente (FI-PRE-08).
     * @return il comparatore per data e docente.
     */
    public Comparator<Prenotazione> perDataDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
