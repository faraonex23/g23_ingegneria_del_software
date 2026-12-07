package it.unisa.aule.service;

import it.unisa.aule.model.Intervallo;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Calcola le date settimanali di una serie ricorrente.
 */
public class GeneratoreRicorrenza {

    /**
     * @brief Crea il generatore.
     */
    public GeneratoreRicorrenza() {
    }

    /**
     * @brief Genera gli intervalli settimanali dalla prima occorrenza fino al termine.
     * @param[in] primo intervallo della prima occorrenza.
     * @param[in] termine data di termine della serie, inclusa.
     * @return gli intervalli, a distanza di sette giorni, con data non successiva a @p termine.
     * @pre termine non precede primo.getData().
     * @post il primo elemento è @p primo.
     * @throws ValidazioneException se @p termine precede la data iniziale.
     */
    public List<Intervallo> genera(Intervallo primo, LocalDate termine) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
