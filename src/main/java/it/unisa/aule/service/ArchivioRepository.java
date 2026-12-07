package it.unisa.aule.service;

import it.unisa.aule.model.Archivio;

/**
 * @brief Contratto di persistenza dell'archivio.
 *
 * È dichiarato nel package service così che la logica non dipenda dal formato del file;
 * nei test può essere sostituito da un'implementazione in memoria.
 */
public interface ArchivioRepository {

    /**
     * @brief Carica l'archivio.
     * @return l'archivio letto, oppure un archivio vuoto se il file non esiste.
     * @throws PersistenzaException se il file esiste ma è illeggibile o corrotto.
     */
    Archivio carica();

    /**
     * @brief Salva l'archivio in modo atomico.
     * @param[in] a archivio da salvare, non nullo.
     * @post il file contiene @p a, oppure è rimasto invariato in caso di errore.
     * @throws PersistenzaException se la scrittura non riesce.
     */
    void salva(Archivio a);
}
