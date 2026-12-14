package it.unisa.aule.service;

import it.unisa.aule.model.Prenotazione;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @brief Individua le sovrapposizioni di aula o docente (ED-VNC-02, ED-VNC-03).
 *
 * Non conosce ContestoArchivio: riceve le collezioni da confrontare.
 */
public class VerificaConflitti {

    /**
     * @brief Crea il verificatore.
     */
    public VerificaConflitti() {
    }

    /**
     * @brief Trova i conflitti delle nuove prenotazioni.
     *
     * Confronta le nuove con le esistenti (escluse quelle indicate) e tra loro.
     * @param[in] nuove prenotazioni da salvare.
     * @param[in] esistenti prenotazioni già presenti.
     * @param[in] escluse identificativi da ignorare (occorrenze in modifica).
     * @return tutti i conflitti trovati, lista vuota se assenti.
     * @pre i parametri non sono nulli.
     * @post i dati ricevuti non sono modificati.
     */
    public List<Conflitto> trova(List<Prenotazione> nuove, Collection<Prenotazione> esistenti,
                                 Set<UUID> escluse) {
        List<Prenotazione> confrontabili = esistenti.stream()
                .filter(e -> !escluse.contains(e.getId()))
                .collect(Collectors.toList());
        List<Conflitto> conflitti = new ArrayList<>();
        for (int k = 0; k < nuove.size(); k++) {
            Prenotazione nuova = nuove.get(k);
            for (Prenotazione esistente : confrontabili) {
                if (inConflitto(nuova, esistente)) {
                    conflitti.add(new Conflitto(nuova, esistente));
                }
            }
            // Le nuove prenotazioni sono confrontate anche fra loro (Design, par. 6.1).
            for (int j = 0; j < k; j++) {
                if (inConflitto(nuova, nuove.get(j))) {
                    conflitti.add(new Conflitto(nuova, nuove.get(j)));
                }
            }
        }
        return conflitti;
    }

    /**
     * @brief Indica se due prenotazioni sono incompatibili.
     * @param[in] a prima prenotazione.
     * @param[in] b seconda prenotazione.
     * @return true se condividono aula o docente e i loro intervalli si sovrappongono.
     */
    private static boolean inConflitto(Prenotazione a, Prenotazione b) {
        boolean stessaRisorsa = a.getCodiceAula().equals(b.getCodiceAula())
                || a.getEmailDocente().equalsIgnoreCase(b.getEmailDocente());
        return stessaRisorsa && a.getIntervallo().siSovrappone(b.getIntervallo());
    }
}
