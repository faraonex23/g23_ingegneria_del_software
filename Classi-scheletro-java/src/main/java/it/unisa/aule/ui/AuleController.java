package it.unisa.aule.ui;

import it.unisa.aule.service.AulaService;

/**
 * @brief Gestisce la sezione Aule della GUI (UC-02 – UC-05).
 */
public class AuleController {

    private final AulaService aulaService;

    /**
     * @brief Crea il controller.
     * @param[in] aulaService servizio delle aule, non nullo.
     */
    public AuleController(AulaService aulaService) {
        this.aulaService = aulaService;
    }

    /**
     * @brief Apre il modulo di inserimento e aggiunge l'aula (UC-02).
     * @pre la sezione Aule è visibile.
     * @post se i dati sono validi l'aula è aggiunta e la tabella aggiornata; altrimenti viene mostrato l'errore e l'archivio resta invariato.
     */
    public void onAggiungi() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica l'aula selezionata (UC-03).
     * @pre un'aula è selezionata nella tabella.
     * @post se i dati sono validi l'aula è aggiornata; altrimenti l'archivio resta invariato.
     */
    public void onModifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina l'aula selezionata dopo conferma (UC-04).
     * @pre un'aula è selezionata nella tabella.
     * @post l'aula e le sue prenotazioni sono rimosse solo se l'utente conferma.
     */
    public void onElimina() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Applica i filtri di ricerca alla tabella delle aule (UC-05).
     * @pre la sezione Aule è visibile.
     * @post la tabella mostra solo le aule che soddisfano i filtri; l'archivio non è modificato.
     */
    public void onCerca() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
