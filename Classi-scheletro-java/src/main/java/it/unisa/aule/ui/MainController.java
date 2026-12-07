package it.unisa.aule.ui;

/**
 * @brief Schermata principale: navigazione tra le sezioni Aule, Docenti e Prenotazioni (IU-GEN-02).
 */
public class MainController {

    private final AuleController auleController;
    private final DocentiController docentiController;
    private final PrenotazioniController prenotazioniController;

    /**
     * @brief Crea il controller principale.
     * @param[in] auleController controller della sezione Aule.
     * @param[in] docentiController controller della sezione Docenti.
     * @param[in] prenotazioniController controller della sezione Prenotazioni.
     */
    public MainController(AuleController auleController, DocentiController docentiController,
                          PrenotazioniController prenotazioniController) {
        this.auleController = auleController;
        this.docentiController = docentiController;
        this.prenotazioniController = prenotazioniController;
    }

    /**
     * @brief Mostra una sezione della schermata principale.
     * @param[in] nome nome della sezione ("Aule", "Docenti" o "Prenotazioni").
     * @pre nome è "Aule", "Docenti" o "Prenotazioni".
     * @post la sezione richiesta è visibile.
     */
    public void mostraSezione(String nome) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
