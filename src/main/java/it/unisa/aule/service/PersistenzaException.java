package it.unisa.aule.service;

/**
 * @brief Eccezione non controllata che segnala un errore di lettura, scrittura o integrità dell'archivio.
 */
public class PersistenzaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione.
     * @param[in] messaggio descrizione dell'errore.
     * @param[in] causa eccezione originale, oppure null.
     */
    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
