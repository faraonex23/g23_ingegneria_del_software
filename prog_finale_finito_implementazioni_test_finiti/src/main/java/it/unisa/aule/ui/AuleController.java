package it.unisa.aule.ui;

import it.unisa.aule.model.Aula;
import it.unisa.aule.model.Intervallo;
import it.unisa.aule.model.ValidazioneException;
import it.unisa.aule.service.AulaService;
import it.unisa.aule.service.PersistenzaException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/**
 * @brief Gestisce la sezione Aule della GUI (UC-02 – UC-05).
 *
 * Contiene la tabella delle aule, i filtri di ricerca (nome, codice, capienza minima,
 * disponibilità in una data e fascia oraria) e i pulsanti di inserimento, modifica ed eliminazione.
 * La vista è descritta in Aule.fxml; i controlli sono iniettati nei campi annotati con @FXML.
 */
public class AuleController {

    private final AulaService aulaService;

    private final Map<String, Node> campiRicerca = new LinkedHashMap<>();
    private final Parent vista;

    // Controlli dichiarati in Aule.fxml
    @FXML
    private TableView<Aula> tabella;
    @FXML
    private TableColumn<Aula, String> colonnaCodice;
    @FXML
    private TableColumn<Aula, String> colonnaNome;
    @FXML
    private TableColumn<Aula, String> colonnaEdificio;
    @FXML
    private TableColumn<Aula, Integer> colonnaPiano;
    @FXML
    private TableColumn<Aula, Integer> colonnaCapienza;
    @FXML
    private TextField filtroNome;
    @FXML
    private TextField filtroCodice;
    @FXML
    private TextField filtroCapienza;
    @FXML
    private DatePicker filtroData;
    @FXML
    private ComboBox<LocalTime> filtroInizio;
    @FXML
    private ComboBox<LocalTime> filtroFine;
    @FXML
    private Label erroreRicerca;
    @FXML
    private Button modifica;
    @FXML
    private Button elimina;

    /**
     * @brief Crea il controller.
     * @param[in] aulaService servizio delle aule, non nullo.
     */
    public AuleController(AulaService aulaService) {
        this.aulaService = aulaService;
        this.vista = Moduli.caricaVista("Aule.fxml", this);
    }

    /**
     * @brief Restituisce il contenuto grafico della sezione.
     * @return il nodo radice della sezione Aule.
     */
    public Node getVista() {
        return vista;
    }

    /**
     * @brief Ricarica la tabella applicando i filtri correnti.
     * @post la tabella riflette l'archivio; l'archivio non è modificato.
     */
    public void aggiorna() {
        onCerca();
    }

    /**
     * @brief Apre il modulo di inserimento e aggiunge l'aula (UC-02).
     * @pre la sezione Aule è visibile.
     * @post se i dati sono validi l'aula è aggiunta e la tabella aggiornata; altrimenti viene mostrato l'errore e l'archivio resta invariato.
     */
    public void onAggiungi() {
        apriModulo(null);
    }

    /**
     * @brief Modifica l'aula selezionata (UC-03).
     * @pre un'aula è selezionata nella tabella.
     * @post se i dati sono validi l'aula è aggiornata; altrimenti l'archivio resta invariato.
     */
    public void onModifica() {
        Aula selezionata = tabella.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            Dialoghi.mostraErrore("Seleziona un'aula nella tabella.");
            return;
        }
        apriModulo(selezionata);
    }

    /**
     * @brief Elimina l'aula selezionata dopo conferma (UC-04).
     * @pre un'aula è selezionata nella tabella.
     * @post l'aula e le sue prenotazioni sono rimosse solo se l'utente conferma.
     */
    public void onElimina() {
        Aula a = tabella.getSelectionModel().getSelectedItem();
        if (a == null) {
            Dialoghi.mostraErrore("Seleziona un'aula nella tabella.");
            return;
        }
        int n = aulaService.contaPrenotazioni(a.getCodice());
        String messaggio = "Eliminare l'aula " + a + "?"
                + (n > 0 ? "\nVerranno eliminate anche " + n + " prenotazioni collegate." : "");
        if (Dialoghi.confermaEliminazione(messaggio)) {
            try {
                aulaService.elimina(a.getCodice());
            } catch (PersistenzaException | ValidazioneException e) {
                Dialoghi.mostraErrore(e.getMessage());
            }
            aggiorna();
        }
    }

    /**
     * @brief Applica i filtri di ricerca alla tabella delle aule (UC-05).
     * @pre la sezione Aule è visibile.
     * @post la tabella mostra solo le aule che soddisfano i filtri; l'archivio non è modificato.
     */
    public void onCerca() {
        try {
            tabella.setItems(FXCollections.observableArrayList(aulaService.cerca(filtroCorrente())));
            Moduli.pulisci(campiRicerca, erroreRicerca);
        } catch (ValidazioneException e) {
            Moduli.evidenzia(campiRicerca, e, erroreRicerca);
        }
    }

    /**
     * @brief Combina i filtri compilati dall'utente; i campi vuoti non filtrano.
     * @return il predicato risultante.
     * @throws ValidazioneException se la capienza non è un numero o la fascia oraria non è valida.
     */
    private Predicate<Aula> filtroCorrente() {
        Predicate<Aula> filtro = a -> true;
        if (!filtroNome.getText().trim().isEmpty()) {
            filtro = filtro.and(aulaService.perNome(filtroNome.getText()));
        }
        if (!filtroCodice.getText().trim().isEmpty()) {
            filtro = filtro.and(aulaService.perCodice(filtroCodice.getText()));
        }
        if (!filtroCapienza.getText().trim().isEmpty()) {
            filtro = filtro.and(aulaService.capienzaMinima(Moduli.intero(filtroCapienza, "capienza")));
        }
        LocalDate giorno = Moduli.leggiData(filtroData, "data");
        if (giorno != null || filtroInizio.getValue() != null || filtroFine.getValue() != null) {
            filtro = filtro.and(aulaService.disponibile(
                    new Intervallo(giorno, filtroInizio.getValue(), filtroFine.getValue())));
        }
        return filtro;
    }

    /**
     * @brief Svuota i filtri e mostra tutte le aule (pulsante "Mostra tutte").
     */
    @FXML
    private void azzeraFiltri() {
        filtroNome.clear();
        filtroCodice.clear();
        filtroCapienza.clear();
        filtroData.setValue(null);
        filtroInizio.setValue(null);
        filtroFine.setValue(null);
        onCerca();
    }

    /**
     * @brief Mostra il modulo di un'aula, nuova o da modificare.
     * @param[in] esistente aula da modificare, oppure null per una nuova aula.
     */
    private void apriModulo(Aula esistente) {
        TextField codice = Moduli.campo(esistente == null ? null : esistente.getCodice(), "es. P1");
        TextField nome = Moduli.campo(esistente == null ? null : esistente.getNome(), "es. Aula P1");
        TextField edificio = Moduli.campo(esistente == null ? null : esistente.getEdificio(), "es. Edificio E");
        TextField piano = Moduli.campo(esistente == null ? "0" : String.valueOf(esistente.getPiano()), "0");
        TextField capienza = Moduli.campo(esistente == null ? null : String.valueOf(esistente.getCapienza()), "posti");
        codice.setDisable(esistente != null); // il codice identifica l'aula e non si modifica

        Map<String, Node> campi = new LinkedHashMap<>();
        campi.put("codice", codice);
        campi.put("nome", nome);
        campi.put("edificio", edificio);
        campi.put("piano", piano);
        campi.put("capienza", capienza);
        GridPane g = Moduli.griglia();
        int riga = 0;
        for (Map.Entry<String, Node> c : campi.entrySet()) {
            String etichetta = Character.toUpperCase(c.getKey().charAt(0)) + c.getKey().substring(1);
            Moduli.riga(g, riga++, etichetta, c.getValue());
        }
        Label errore = Moduli.etichettaErrore();
        g.add(errore, 0, riga, 2, 1);

        Moduli.apriModulo(esistente == null ? "Nuova aula" : "Modifica aula", g, campi, errore, () -> {
            Aula a = new Aula(codice.getText(), nome.getText(), edificio.getText(),
                    Moduli.intero(piano, "piano"), Moduli.intero(capienza, "capienza"));
            if (esistente == null) {
                aulaService.aggiungi(a);
            } else {
                aulaService.modifica(a);
            }
        });
        aggiorna();
    }

    /**
     * @brief Completa la vista dopo il caricamento di Aule.fxml.
     *
     * Invocato da FXMLLoader quando i campi @FXML sono già stati iniettati: configura
     * selettori e colonne, il doppio clic sulle righe e l'abilitazione dei pulsanti.
     */
    @FXML
    private void initialize() {
        campiRicerca.put("capienza", filtroCapienza);
        campiRicerca.put("data", filtroData);
        campiRicerca.put("inizio", filtroInizio);
        campiRicerca.put("fine", filtroFine);
        Moduli.configuraData(filtroData);
        Moduli.configuraOra(filtroInizio, null);
        Moduli.configuraOra(filtroFine, null);

        Moduli.valori(colonnaCodice, a -> a.getCodice());
        Moduli.valori(colonnaNome, a -> a.getNome());
        Moduli.valori(colonnaEdificio, a -> a.getEdificio());
        Moduli.valori(colonnaPiano, a -> a.getPiano());
        Moduli.valori(colonnaCapienza, a -> a.getCapienza());
        tabella.setRowFactory(t -> {
            TableRow<Aula> r = new TableRow<>();
            r.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !r.isEmpty()) {
                    onModifica();
                }
            });
            return r;
        });

        modifica.disableProperty().bind(tabella.getSelectionModel().selectedItemProperty().isNull());
        elimina.disableProperty().bind(tabella.getSelectionModel().selectedItemProperty().isNull());
    }
}
