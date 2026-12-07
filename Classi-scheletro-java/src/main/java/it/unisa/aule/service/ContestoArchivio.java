package it.unisa.aule.service;

import it.unisa.aule.model.Archivio;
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'archivio corrente.
     * @return l'archivio corrente.
     * @pre avvia() completata con successo.
     */
    public Archivio archivio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Applica una modifica in modo atomico.
     * @param[in] modifica funzione che modifica la copia dell'archivio.
     * @pre avvia() completata con successo.
     * @post la modifica è salvata e visibile, oppure archivio in memoria e file sono invariati.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    public void applica(Consumer<Archivio> modifica) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
