package it.unisa.aule.service;

import it.unisa.aule.model.Archivio;
import it.unisa.aule.model.ValidazioneException;
import java.util.function.Consumer;

/**
 * @brief Possiede l'archivio corrente e applica le modifiche in modo atomico.
 *
 * Ogni modifica è eseguita su una copia, che sostituisce l'archivio corrente
 * solo dopo un salvataggio riuscito (NF-AFF-01).
 * @invariant dopo avvia() l'archivio corrente è coerente e uguale al contenuto del file.
 */
public class ContestoArchivio {

    private final ArchivioRepository repository;
    private Archivio corrente;

    /**
     * @brief Crea il contesto.
     * @param[in] repository repository usato per caricare e salvare, non nullo.
     */
    public ContestoArchivio(ArchivioRepository repository) {
        this.repository = repository;
    }

    /**
     * @brief Carica l'archivio e ne verifica l'integrità.
     *
     * Una ValidazioneException lanciata da Archivio.verificaIntegrita() è convertita in PersistenzaException.
     * @post archivio() restituisce l'archivio caricato (vuoto se il file manca).
     * @throws PersistenzaException se il file è illeggibile, corrotto o incoerente; il file resta intatto.
     */
    public void avvia() {
        Archivio caricato = repository.carica();
        if (caricato == null) {
            throw new PersistenzaException("Il repository non ha restituito un archivio", null);
        }
        try {
            caricato.verificaIntegrita();
        } catch (ValidazioneException e) {
            throw new PersistenzaException("Archivio non coerente: " + e.getMessage(), e);
        }
        corrente = caricato;
    }

    /**
     * @brief Restituisce l'archivio corrente.
     * @return l'archivio corrente.
     * @pre avvia() completata con successo.
     */
    public Archivio archivio() {
        if (corrente == null) {
            throw new IllegalStateException("Archivio non ancora caricato: chiamare avvia()");
        }
        return corrente;
    }

    /**
     * @brief Applica una modifica in modo atomico.
     * @param[in] modifica funzione che modifica la copia dell'archivio.
     * @pre avvia() completata con successo.
     * @post la modifica è salvata e visibile, oppure archivio in memoria e file sono invariati.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void applica(Consumer<Archivio> modifica) {
        Archivio copia = archivio().copia();
        modifica.accept(copia);
        repository.salva(copia);
        corrente = copia;
    }
}
