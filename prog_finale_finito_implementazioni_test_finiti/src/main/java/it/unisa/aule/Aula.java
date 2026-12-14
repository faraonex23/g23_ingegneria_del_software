package it.unisa.aule.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @brief Anagrafica immutabile di un'aula (ED-AUL-01, ED-AUL-02).
 *
 * @invariant codice è una stringa alfanumerica non vuota; nome ed edificio sono stringhe non vuote; capienza > 0.
 */
public final class Aula implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Pattern FORMATO_CODICE = Pattern.compile("^[\\p{L}\\p{N}]+$");

    private final String codice;
    private final String nome;
    private final String edificio;
    private final int piano;
    private final int capienza;

    /**
     * @brief Crea un'aula validandone i campi.
     * @param[in] codice codice identificativo univoco, alfanumerico e non vuoto.
     * @param[in] nome nome descrittivo, non vuoto.
     * @param[in] edificio edificio, non vuoto.
     * @param[in] piano piano (intero, anche negativo).
     * @param[in] capienza numero di posti, maggiore di zero.
     * @pre nessuna.
     * @post l'aula rispetta l'invariante della classe.
     * @throws ValidazioneException se un campo è vuoto, il codice non è alfanumerico o la capienza non è positiva.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = Vincoli.nonVuoto("codice", codice);
        if (!FORMATO_CODICE.matcher(this.codice).matches()) {
            throw new ValidazioneException("codice", "Il codice può contenere solo lettere e cifre");
        }
        this.nome = Vincoli.nonVuoto("nome", nome);
        this.edificio = Vincoli.nonVuoto("edificio", edificio);
        if (capienza <= 0) {
            throw new ValidazioneException("capienza", "La capienza deve essere maggiore di zero");
        }
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce il codice identificativo.
     * @return il codice dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome.
     * @return il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio.
     * @return l'edificio in cui si trova l'aula.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano.
     * @return il piano dell'aula.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza.
     * @return il numero di posti, maggiore di zero.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Confronta campo per campo con un altro oggetto.
     * @param[in] o oggetto da confrontare.
     * @return true se @p o è un'aula con gli stessi valori.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Aula)) {
            return false;
        }
        Aula altra = (Aula) o;
        return piano == altra.piano && capienza == altra.capienza
                && codice.equals(altra.codice) && nome.equals(altra.nome)
                && edificio.equals(altra.edificio);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     * @return il codice hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(codice, nome, edificio, piano, capienza);
    }

    /**
     * @brief Restituisce codice e nome, usati anche negli elenchi a discesa della GUI.
     * @return la stringa "codice - nome".
     */
    @Override
    public String toString() {
        return codice + " - " + nome;
    }
}
