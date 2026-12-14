package it.unisa.aule.model;

/**
 * @brief Eccezione non controllata che segnala un dato non valido.
 *
 * Indica il campo che viola il vincolo, così che la GUI possa evidenziarlo (IU-ERR-01).
 */
public class ValidazioneException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String campo;

    /**
     * @brief Crea l'eccezione.
     * @param[in] campo nome del campo non valido (ad esempio "codice").
     * @param[in] messaggio descrizione del vincolo violato.
     * @post getCampo() restituisce @p campo.
     */
    public ValidazioneException(String campo, String messaggio) {
        super(messaggio);
        this.campo = campo;
    }

    /**
     * @brief Restituisce il campo non valido.
     * @return il nome del campo che ha causato l'errore.
     */
    public String getCampo() {
        return campo;
    }
}
