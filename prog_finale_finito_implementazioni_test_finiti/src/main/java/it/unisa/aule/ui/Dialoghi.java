package it.unisa.aule.ui;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;

/**
 * @brief Finestre di dialogo comuni: conferme, scelta dell'ambito, errori.
 *
 * Classe di utilità: non istanziabile.
 */
public final class Dialoghi {

    private static final String TITOLO = "Gestione Prenotazione Aule";

    private Dialoghi() {
    }

    /**
     * @brief Chiede conferma di un'eliminazione (IU-CNF-01, IU-CNF-02).
     * @param[in] messaggio testo da mostrare, con l'eventuale numero di prenotazioni a cascata.
     * @return true se l'utente conferma.
     * @pre messaggio non nullo.
     * @post nessuna modifica ai dati; il risultato indica la scelta dell'utente.
     */
    public static boolean confermaEliminazione(String messaggio) {
        ButtonType elimina = new ButtonType("Elimina", ButtonData.OK_DONE);
        ButtonType annulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
        Alert a = crea(Alert.AlertType.CONFIRMATION, "Conferma eliminazione", messaggio, elimina, annulla);
        // Il pulsante predefinito è Annulla: Invio non cancella dati per errore.
        ((Button) a.getDialogPane().lookupButton(elimina)).setDefaultButton(false);
        ((Button) a.getDialogPane().lookupButton(annulla)).setDefaultButton(true);
        return a.showAndWait().filter(b -> b == elimina).isPresent();
    }

    /**
     * @brief Chiede se agire sulla sola occorrenza o anche sulle successive.
     * @return l'ambito scelto, oppure un Optional vuoto se l'utente annulla.
     * @pre la prenotazione selezionata appartiene a una serie.
     * @post nessuna modifica ai dati.
     */
    public static Optional<Ambito> chiediAmbito() {
        ButtonType sola = new ButtonType("Solo questa occorrenza");
        ButtonType successive = new ButtonType("Questa e le successive");
        ButtonType annulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
        Alert a = crea(Alert.AlertType.CONFIRMATION, "La prenotazione fa parte di una serie settimanale",
                "Su quali occorrenze vuoi agire?", sola, successive, annulla);
        Optional<ButtonType> scelta = a.showAndWait();
        if (scelta.isPresent() && scelta.get() == sola) {
            return Optional.of(Ambito.SOLA_OCCORRENZA);
        }
        if (scelta.isPresent() && scelta.get() == successive) {
            return Optional.of(Ambito.QUESTA_E_SUCCESSIVE);
        }
        return Optional.empty();
    }

    /**
     * @brief Mostra un messaggio di errore (IU-ERR-01).
     * @param[in] messaggio testo dell'errore.
     * @pre messaggio non nullo.
     * @post la finestra di errore è mostrata; nessuna modifica ai dati.
     */
    public static void mostraErrore(String messaggio) {
        crea(Alert.AlertType.ERROR, "Operazione non riuscita", messaggio, ButtonType.OK).showAndWait();
    }

    /**
     * @brief Crea una finestra di dialogo con titolo, intestazione e testo.
     * @param[in] tipo tipo della finestra.
     * @param[in] intestazione testo dell'intestazione.
     * @param[in] messaggio testo del contenuto.
     * @param[in] pulsanti pulsanti da mostrare.
     * @return la finestra, non ancora mostrata.
     */
    private static Alert crea(Alert.AlertType tipo, String intestazione, String messaggio, ButtonType... pulsanti) {
        Alert a = new Alert(tipo, messaggio, pulsanti);
        a.setTitle(TITOLO);
        a.setHeaderText(intestazione);
        // Evita che i messaggi lunghi (es. elenco dei conflitti) vengano troncati.
        a.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return a;
    }
}
