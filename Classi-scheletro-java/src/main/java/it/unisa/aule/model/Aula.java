package it.unisa.aule.model;

import java.io.Serializable;

/**
 * @brief Anagrafica immutabile di un'aula (ED-AUL-01, ED-AUL-02).
 *
 * @invariant codice, nome ed edificio sono stringhe non vuote; capienza > 0.
 */
public final class Aula implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String codice;
    private final String nome;
    private final String edificio;
    private final int piano;
    private final int capienza;

    /**
     * @brief Crea un'aula validandone i campi.
     * @param[in] codice codice identificativo univoco, non vuoto.
     * @param[in] nome nome descrittivo, non vuoto.
     * @param[in] edificio edificio, non vuoto.
     * @param[in] piano piano (intero, anche negativo).
     * @param[in] capienza numero di posti, maggiore di zero.
     * @pre nessuna.
     * @post l'aula rispetta l'invariante della classe.
     * @throws ValidazioneException se un campo è vuoto o la capienza non è positiva.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        throw new UnsupportedOperationException("Da implementare");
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
}
