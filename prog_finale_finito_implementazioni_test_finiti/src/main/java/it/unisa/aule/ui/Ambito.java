package it.unisa.aule.ui;

/**
 * @brief Ambito di una modifica o eliminazione su una prenotazione ricorrente.
 */
public enum Ambito {
    SOLA_OCCORRENZA,     ///< Solo l'occorrenza selezionata.
    QUESTA_E_SUCCESSIVE  ///< L'occorrenza selezionata e tutte le successive della serie.
}
