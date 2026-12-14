package it.unisa.aule.model;

/**
 * @brief Controlli comuni sui campi delle entità del dominio.
 *
 * Classe di utilità visibile solo nel package: evita di ripetere in ogni
 * costruttore gli stessi controlli e gli stessi messaggi di errore.
 */
final class Vincoli {

    private Vincoli() {
    }

    /**
     * @brief Verifica che un valore non sia nullo.
     * @param[in] campo nome del campo, riportato nell'eccezione.
     * @param[in] valore valore da controllare.
     * @return @p valore, per poterlo assegnare direttamente.
     * @throws ValidazioneException se @p valore è nullo.
     */
    static <T> T nonNullo(String campo, T valore) {
        if (valore == null) {
            throw new ValidazioneException(campo, "Il campo " + campo + " è obbligatorio");
        }
        return valore;
    }

    /**
     * @brief Verifica che una stringa non sia nulla né composta da soli spazi.
     * @param[in] campo nome del campo, riportato nell'eccezione.
     * @param[in] valore stringa da controllare.
     * @return @p valore senza spazi iniziali e finali.
     * @throws ValidazioneException se @p valore è nullo o vuoto.
     */
    static String nonVuoto(String campo, String valore) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new ValidazioneException(campo, "Il campo " + campo + " non può essere vuoto");
        }
        return valore.trim();
    }
}
