package it.unisa.aule.ui;

import it.unisa.aule.service.AulaService;
import it.unisa.aule.service.DocenteService;
import it.unisa.aule.service.PrenotazioneService;

/**
 * @brief Gestisce la sezione Prenotazioni e il modulo di inserimento rapido (UC-10 – UC-13).
 *
 * Usa i servizi di aule e docenti per gli elenchi a discesa filtrabili (IU-INP-01).
 */
public class PrenotazioniController {

    private final AulaService aulaService;
    private final DocenteService docenteService;
    private final PrenotazioneService prenotazioneService;

    /**
     * @brief Crea il controller.
     * @param[in] aulaService servizio delle aule, non nullo.
     * @param[in] docenteService servizio dei docenti, non nullo.
     * @param[in] prenotazioneService servizio delle prenotazioni, non nullo.
     */
    public PrenotazioniController(AulaService aulaService, DocenteService docenteService,
                                  PrenotazioneService prenotazioneService) {
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.prenotazioneService = prenotazioneService;
    }

    /**
     * @brief Crea una prenotazione singola o ricorrente (UC-10).
     * @pre la sezione Prenotazioni è visibile.
     * @post in assenza di conflitti le prenotazioni sono create; con conflitti nulla viene scritto e ne è mostrato il dettaglio.
     */
    public void onPrenota() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica la prenotazione selezionata, chiedendo l'ambito se è in una serie (UC-11).
     * @pre una prenotazione è selezionata nella tabella.
     * @post in assenza di conflitti la modifica è applicata; altrimenti i dati originali restano invariati.
     */
    public void onModifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina la prenotazione selezionata dopo conferma o scelta dell'ambito (UC-12).
     * @pre una prenotazione è selezionata nella tabella.
     * @post le occorrenze indicate sono rimosse solo se l'utente conferma.
     */
    public void onElimina() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna la tabella con il filtro e l'ordinamento scelti (UC-13).
     * @pre la sezione Prenotazioni è visibile.
     * @post la tabella mostra le prenotazioni secondo filtro e ordinamento scelti; l'archivio non è modificato.
     */
    public void onFiltra() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
