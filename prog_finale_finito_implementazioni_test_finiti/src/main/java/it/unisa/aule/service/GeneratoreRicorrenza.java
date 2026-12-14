package it.unisa.aule.service;

import it.unisa.aule.model.Intervallo;
import it.unisa.aule.model.ValidazioneException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief Calcola le date settimanali di una serie ricorrente.
 */
public class GeneratoreRicorrenza {

    /** Distanza in giorni tra due occorrenze consecutive. */
    public static final long GIORNI_SETTIMANA = 7;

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
        Objects.requireNonNull(primo, "primo");
        if (termine == null || termine.isBefore(primo.getData())) {
            throw new ValidazioneException("termine",
                    "La data di termine non può precedere la data della prima occorrenza");
        }
        List<Intervallo> intervalli = new ArrayList<>();
        for (Intervallo i = primo; !i.getData().isAfter(termine); i = i.spostato(GIORNI_SETTIMANA)) {
            intervalli.add(i);
        }
        return intervalli;
    }
}
