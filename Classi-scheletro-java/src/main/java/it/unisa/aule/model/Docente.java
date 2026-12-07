package it.unisa.aule.model;

import java.io.Serializable;

/**
 * @brief Anagrafica immutabile di un docente (ED-DOC-01, ED-DOC-02).
 *
 * @invariant l'e-mail ha formato valido ed è memorizzata in minuscolo; nome e cognome non sono vuoti.
 */
public final class Docente implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String email;
    private final String nome;
    private final String cognome;

    /**
     * @brief Crea un docente validandone i campi.
     * @param[in] email e-mail istituzionale; viene convertita in minuscolo.
     * @param[in] nome nome, non vuoto.
     * @param[in] cognome cognome, non vuoto.
     * @post getEmail() restituisce @p email in minuscolo.
     * @throws ValidazioneException se l'e-mail non è valida o nome e cognome sono vuoti.
     */
    public Docente(String email, String nome, String cognome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'e-mail istituzionale, identificativo del docente.
     * @return l'e-mail in minuscolo.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome.
     * @return il nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome.
     * @return il cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }
}
