package it.unisa.aule.model;

/**
 * @brief Insieme chiuso dei tipi di attività ammessi per una prenotazione (ED-PRE-02).
 */
public enum TipoAttivita {
    LEZIONE,   ///< Lezione di un corso.
    ESAME,     ///< Prova d'esame.
    SEMINARIO, ///< Seminario.
    RIUNIONE,  ///< Riunione.
    ALTRO      ///< Qualsiasi altra attività.
}
