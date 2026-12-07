package it.unisa.aule.ui;

import it.unisa.aule.service.DocenteService;

/**
 * @brief Gestisce la sezione Docenti della GUI (UC-06 – UC-09).
 */
public class DocentiController {

    private final DocenteService docenteService;

    /**
     * @brief Crea il controller.
     * @param[in] docenteService servizio dei docenti, non nullo.
     */
    public DocentiController(DocenteService docenteService) {
        this.docenteService = docenteService;
    }

    /**
     * @brief Apre il modulo di inserimento e aggiunge il docente (UC-06).
     * @pre la sezione Docenti è visibile.
     * @post se i dati sono validi il docente è aggiunto e la tabella aggiornata; altrimenti viene mostrato l'errore e l'archivio resta invariato.
     */
    public void onAggiungi() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica il docente selezionato (UC-07).
     * @pre un docente è selezionato nella tabella.
     * @post se i dati sono validi il docente è aggiornato; altrimenti l'archivio resta invariato.
     */
    public void onModifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina il docente selezionato dopo conferma (UC-08).
     * @pre un docente è selezionato nella tabella.
     * @post il docente e le sue prenotazioni sono rimossi solo se l'utente conferma.
     */
    public void onElimina() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Applica i filtri di ricerca alla tabella dei docenti (UC-09).
     * @pre la sezione Docenti è visibile.
     * @post la tabella mostra solo i docenti che soddisfano i filtri; l'archivio non è modificato.
     */
    public void onCerca() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
