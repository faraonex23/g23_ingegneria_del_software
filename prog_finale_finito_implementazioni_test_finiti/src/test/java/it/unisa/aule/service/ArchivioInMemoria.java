package it.unisa.aule.service;

import it.unisa.aule.model.Archivio;

/**
 * @brief Implementazione di ArchivioRepository in memoria, per i test (NF-TST-02).
 *
 * Conserva una copia dell'ultimo archivio salvato e può simulare un errore di scrittura.
 */
public class ArchivioInMemoria implements ArchivioRepository {

    private Archivio salvato;
    private boolean guasto;
    private int salvataggi;

    /**
     * @brief Crea un repository vuoto: carica() restituisce un archivio vuoto.
     */
    public ArchivioInMemoria() {
        this(new Archivio());
    }

    /**
     * @brief Crea un repository che contiene già un archivio.
     * @param[in] iniziale archivio restituito da carica().
     */
    public ArchivioInMemoria(Archivio iniziale) {
        this.salvato = iniziale;
    }

    /**
     * @brief Restituisce una copia dell'archivio salvato.
     * @return l'archivio salvato.
     */
    @Override
    public Archivio carica() {
        return salvato == null ? null : salvato.copia();
    }

    /**
     * @brief Salva una copia dell'archivio, oppure fallisce se il repository è guasto.
     * @param[in] a archivio da salvare.
     * @throws PersistenzaException se il repository è guasto.
     */
    @Override
    public void salva(Archivio a) {
        if (guasto) {
            throw new PersistenzaException("Errore di scrittura simulato", null);
        }
        salvato = a.copia();
        salvataggi++;
    }

    /**
     * @brief Attiva o disattiva il guasto simulato.
     * @param[in] guasto true per far fallire i salvataggi successivi.
     */
    public void setGuasto(boolean guasto) {
        this.guasto = guasto;
    }

    /**
     * @brief Restituisce l'archivio salvato per ultimo.
     * @return l'archivio salvato (non una copia).
     */
    public Archivio getSalvato() {
        return salvato;
    }

    /**
     * @brief Restituisce il numero di salvataggi riusciti.
     * @return il numero di salvataggi.
     */
    public int getSalvataggi() {
        return salvataggi;
    }
}
