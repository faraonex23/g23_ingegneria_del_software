package it.unisa.aule.model;

import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @brief Anagrafica immutabile di un docente (ED-DOC-01, ED-DOC-02).
 *
 * @invariant l'e-mail ha formato valido ed è memorizzata in minuscolo; nome e cognome non sono vuoti.
 */
public final class Docente implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Formato minimo di un'e-mail: parte locale, @, dominio con almeno un punto. */
    private static final Pattern FORMATO_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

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
        String e = Vincoli.nonVuoto("email", email).toLowerCase(Locale.ROOT);
        if (!FORMATO_EMAIL.matcher(e).matches()) {
            throw new ValidazioneException("email", "Formato dell'e-mail non valido: " + e);
        }
        this.email = e;
        this.nome = Vincoli.nonVuoto("nome", nome);
        this.cognome = Vincoli.nonVuoto("cognome", cognome);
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

    /**
     * @brief Confronta campo per campo con un altro oggetto.
     * @param[in] o oggetto da confrontare.
     * @return true se @p o è un docente con gli stessi valori.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Docente)) {
            return false;
        }
        Docente altro = (Docente) o;
        return email.equals(altro.email) && nome.equals(altro.nome) && cognome.equals(altro.cognome);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     * @return il codice hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(email, nome, cognome);
    }

    /**
     * @brief Restituisce cognome, nome ed e-mail, usati anche negli elenchi a discesa della GUI.
     * @return la stringa "Cognome Nome (email)".
     */
    @Override
    public String toString() {
        return cognome + " " + nome + " (" + email + ")";
    }
}
