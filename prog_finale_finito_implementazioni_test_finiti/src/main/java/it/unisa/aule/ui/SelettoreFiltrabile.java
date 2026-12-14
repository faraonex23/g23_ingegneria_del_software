package it.unisa.aule.ui;

import java.util.Collection;
import java.util.Locale;
import java.util.function.Predicate;
import javafx.beans.NamedArg;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * @brief Elenco a discesa filtrabile (IU-INP-01).
 *
 * Il testo scritto nel campo di ricerca restringe le voci dell'elenco; se resta
 * una sola voce, viene selezionata automaticamente.
 * È pubblica, con il costruttore annotato @NamedArg, perché i file FXML possano
 * dichiararla come un qualsiasi controllo JavaFX.
 * @param <T> tipo delle voci; il testo mostrato è quello di toString().
 */
public class SelettoreFiltrabile<T> extends HBox {

    private final ObservableList<T> voci = FXCollections.observableArrayList();
    private final FilteredList<T> filtrate = new FilteredList<>(voci, v -> true);
    private final TextField ricerca = new TextField();
    private final ComboBox<T> elenco = new ComboBox<>(filtrate);
    private Predicate<T> aggiuntivo = v -> true;

    /**
     * @brief Crea il selettore.
     * @param[in] suggerimento testo mostrato nel campo di ricerca vuoto.
     */
    public SelettoreFiltrabile(@NamedArg("suggerimento") String suggerimento) {
        super(6);
        ricerca.setPromptText(suggerimento);
        ricerca.setPrefColumnCount(8);
        elenco.setMaxWidth(Double.MAX_VALUE);
        elenco.setPrefWidth(260);
        HBox.setHgrow(elenco, Priority.ALWAYS);
        ricerca.textProperty().addListener((oss, prima, testo) -> filtra(testo));
        getChildren().addAll(ricerca, elenco);
    }

    /**
     * @brief Sostituisce le voci, mantenendo la selezione se la voce esiste ancora.
     * @param[in] nuove nuove voci.
     */
    void setVoci(Collection<T> nuove) {
        T selezionata = elenco.getValue();
        voci.setAll(nuove);
        elenco.setValue(selezionata != null && voci.contains(selezionata) ? selezionata : null);
    }

    /**
     * @brief Restituisce la voce selezionata.
     * @return la voce selezionata, oppure null.
     */
    T getValore() {
        return elenco.getValue();
    }

    /**
     * @brief Seleziona una voce.
     * @param[in] valore voce da selezionare, oppure null.
     */
    void setValore(T valore) {
        ricerca.clear();
        elenco.setValue(valore);
    }

    /**
     * @brief Imposta un filtro aggiuntivo, combinato con il testo digitato (es. capienza minima).
     * @param[in] filtro condizione che le voci mostrate devono soddisfare, non nulla.
     */
    void setFiltroAggiuntivo(Predicate<T> filtro) {
        aggiuntivo = filtro;
        filtra(ricerca.getText());
    }

    /**
     * @brief Restringe le voci a quelle che soddisfano il filtro aggiuntivo e contengono il testo cercato.
     * @param[in] testo testo cercato, senza distinguere maiuscole e minuscole.
     */
    private void filtra(String testo) {
        String cercato = testo == null ? "" : testo.trim().toLowerCase(Locale.ROOT);
        filtrate.setPredicate(v -> aggiuntivo.test(v) && v.toString().toLowerCase(Locale.ROOT).contains(cercato));
        if (filtrate.size() == 1) {
            elenco.setValue(filtrate.get(0));
        } else if (elenco.getValue() != null && !filtrate.contains(elenco.getValue())) {
            elenco.setValue(null);
        }
    }
}
