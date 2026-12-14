package it.unisa.aule.ui;

import it.unisa.aule.model.Aula;
import it.unisa.aule.model.Docente;
import it.unisa.aule.model.Intervallo;
import it.unisa.aule.model.Prenotazione;
import it.unisa.aule.model.Serie;
import it.unisa.aule.model.TipoAttivita;
import it.unisa.aule.model.ValidazioneException;
import it.unisa.aule.service.AulaService;
import it.unisa.aule.service.ConflittoException;
import it.unisa.aule.service.DatiPrenotazione;
import it.unisa.aule.service.DocenteService;
import it.unisa.aule.service.ModificaPrenotazione;
import it.unisa.aule.service.PersistenzaException;
import it.unisa.aule.service.PrenotazioneService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/**
 * @brief Gestisce la sezione Prenotazioni e il modulo di inserimento rapido (UC-10 – UC-13).
 *
 * Usa i servizi di aule e docenti per gli elenchi a discesa filtrabili (IU-INP-01).
 * La vista è descritta in Prenotazioni.fxml; i controlli sono iniettati nei campi annotati con @FXML.
 */
public class PrenotazioniController {

    /** Voci del filtro dell'elenco. */
    private static final String TUTTE = "Tutte le prenotazioni";
    private static final String PER_AULA = "Per aula";
    private static final String PER_DOCENTE = "Per docente";
    /** Voci dell'ordinamento dell'elenco. */
    private static final String ORDINE_DATA_ORA = "Data e ora";
    private static final String ORDINE_DATA_DOCENTE = "Data e docente";

    private final AulaService aulaService;
    private final DocenteService docenteService;
    private final PrenotazioneService prenotazioneService;

    private final Map<String, Node> campiModulo = new LinkedHashMap<>();
    private final Parent vista;

    // Modulo di inserimento rapido (IU-GEN-03), dichiarato in Prenotazioni.fxml
    @FXML
    private SelettoreFiltrabile<Aula> aula;
    @FXML
    private SelettoreFiltrabile<Docente> docente;
    @FXML
    private ComboBox<TipoAttivita> tipo;
    @FXML
    private TextField capienzaMinima;
    @FXML
    private TextField denominazione;
    @FXML
    private DatePicker data;
    @FXML
    private ComboBox<LocalTime> inizio;
    @FXML
    private ComboBox<LocalTime> fine;
    @FXML
    private CheckBox ricorrente;
    @FXML
    private DatePicker termine;
    @FXML
    private Label esito;

    // Elenco (UC-13), dichiarato in Prenotazioni.fxml
    @FXML
    private ComboBox<String> criterio;
    @FXML
    private SelettoreFiltrabile<Aula> filtroAula;
    @FXML
    private SelettoreFiltrabile<Docente> filtroDocente;
    @FXML
    private ComboBox<String> ordine;
    @FXML
    private TableView<Prenotazione> tabella;
    @FXML
    private TableColumn<Prenotazione, String> colonnaData;
    @FXML
    private TableColumn<Prenotazione, String> colonnaOrario;
    @FXML
    private TableColumn<Prenotazione, String> colonnaAula;
    @FXML
    private TableColumn<Prenotazione, String> colonnaDocente;
    @FXML
    private TableColumn<Prenotazione, String> colonnaTipo;
    @FXML
    private TableColumn<Prenotazione, String> colonnaAttivita;
    @FXML
    private TableColumn<Prenotazione, String> colonnaRicorrenza;
    @FXML
    private Label nessunRisultato;
    @FXML
    private Button modifica;
    @FXML
    private Button elimina;

    /** Aule e docenti per codice ed e-mail, per mostrare i nomi nella tabella. */
    private final Map<String, Aula> aulePerCodice = new HashMap<>();
    private final Map<String, Docente> docentiPerEmail = new HashMap<>();

    /**
     * @brief Crea il controller.
     * @param[in] aulaService servizio delle aule, non nullo.
     * @param[in] docenteService servizio dei docenti, non nullo.
     * @param[in] prenotazioneService servizio delle prenotazioni, non nullo.
     */
    public PrenotazioniController(AulaService aulaService, DocenteService docenteService,
                                  PrenotazioneService prenotazioneService) {
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.prenotazioneService = prenotazioneService;
        this.vista = Moduli.caricaVista("Prenotazioni.fxml", this);
    }

    /**
     * @brief Restituisce il contenuto grafico della sezione.
     * @return il nodo radice della sezione Prenotazioni.
     */
    public Node getVista() {
        return vista;
    }

    /**
     * @brief Ricarica gli elenchi di aule e docenti e la tabella delle prenotazioni.
     * @post la sezione riflette l'archivio; l'archivio non è modificato.
     */
    public void aggiorna() {
        List<Aula> aule = aulaService.cerca(a -> true);
        List<Docente> docenti = docenteService.cerca(d -> true);
        aulePerCodice.clear();
        docentiPerEmail.clear();
        aule.forEach(a -> aulePerCodice.put(a.getCodice(), a));
        docenti.forEach(d -> docentiPerEmail.put(d.getEmail(), d));
        aula.setVoci(aule);
        filtroAula.setVoci(aule);
        docente.setVoci(docenti);
        filtroDocente.setVoci(docenti);
        onFiltra();
    }

    /**
     * @brief Crea una prenotazione singola o ricorrente (UC-10).
     * @pre la sezione Prenotazioni è visibile.
     * @post in assenza di conflitti le prenotazioni sono create; con conflitti nulla viene scritto e ne è mostrato il dettaglio.
     */
    public void onPrenota() {
        Moduli.pulisci(campiModulo, esito);
        esito.getStyleClass().remove("messaggio-ok");
        try {
            Aula a = aula.getValore();
            Docente d = docente.getValore();
            DatiPrenotazione dati = new DatiPrenotazione(a == null ? null : a.getCodice(),
                    d == null ? null : d.getEmail(), tipo.getValue(), denominazione.getText(),
                    new Intervallo(Moduli.leggiData(data, "data"), inizio.getValue(), fine.getValue()));
            if (ricorrente.isSelected()) {
                prenotazioneService.creaSerie(dati, Moduli.leggiData(termine, "termine"));
            } else {
                prenotazioneService.creaSingola(dati);
            }
            denominazione.clear();
            esito.getStyleClass().add("messaggio-ok");
            esito.setText("Prenotazione inserita.");
            onFiltra();
        } catch (ValidazioneException e) {
            Moduli.evidenzia(campiModulo, e, esito);
        } catch (ConflittoException e) {
            Dialoghi.mostraErrore(Moduli.descriviConflitti(e) + "\n\nNessuna prenotazione è stata inserita.");
        } catch (PersistenzaException e) {
            Dialoghi.mostraErrore(e.getMessage());
        }
    }

    /**
     * @brief Modifica la prenotazione selezionata, chiedendo l'ambito se è in una serie (UC-11).
     * @pre una prenotazione è selezionata nella tabella.
     * @post in assenza di conflitti la modifica è applicata; altrimenti i dati originali restano invariati.
     */
    public void onModifica() {
        Prenotazione p = tabella.getSelectionModel().getSelectedItem();
        if (p == null) {
            Dialoghi.mostraErrore("Seleziona una prenotazione nella tabella.");
            return;
        }
        Optional<Ambito> ambito = p.getSerie().isPresent() ? Dialoghi.chiediAmbito() : Optional.of(Ambito.SOLA_OCCORRENZA);
        if (!ambito.isPresent()) {
            return;
        }
        boolean successive = ambito.get() == Ambito.QUESTA_E_SUCCESSIVE;

        ComboBox<TipoAttivita> nuovoTipo = Moduli.selettoreTipo(p.getTipo());
        TextField nuovaDenominazione = Moduli.campo(p.getDenominazione(), "Denominazione");
        DatePicker nuovaData = Moduli.selettoreData(p.getIntervallo().getData());
        ComboBox<LocalTime> nuovoInizio = Moduli.selettoreOra(p.getIntervallo().getInizio());
        ComboBox<LocalTime> nuovaFine = Moduli.selettoreOra(p.getIntervallo().getFine());
        DatePicker nuovoTermine = Moduli.selettoreData(p.getSerie().map(Serie::getDataTermine).orElse(null));

        Map<String, Node> campi = new LinkedHashMap<>();
        campi.put("tipo", nuovoTipo);
        campi.put("denominazione", nuovaDenominazione);
        campi.put("data", nuovaData);
        campi.put("inizio", nuovoInizio);
        campi.put("fine", nuovaFine);
        GridPane g = Moduli.griglia();
        Moduli.riga(g, 0, "Aula", new Label(nomeAula(p.getCodiceAula())));
        Moduli.riga(g, 1, "Docente", new Label(nomeDocente(p.getEmailDocente())));
        Moduli.riga(g, 2, "Tipo", nuovoTipo);
        Moduli.riga(g, 3, "Denominazione", nuovaDenominazione);
        Moduli.riga(g, 4, successive ? "Data (occorrenza scelta)" : "Data", nuovaData);
        Moduli.riga(g, 5, "Inizio", nuovoInizio);
        Moduli.riga(g, 6, "Fine", nuovaFine);
        int riga = 7;
        if (successive) {
            campi.put("termine", nuovoTermine);
            Moduli.riga(g, riga++, "Termine della serie", nuovoTermine);
        }
        Label errore = Moduli.etichettaErrore();
        errore.setMaxWidth(460);
        g.add(errore, 0, riga, 2, 1);

        String titolo = successive ? "Modifica di questa e delle successive occorrenze" : "Modifica prenotazione";
        Moduli.apriModulo(titolo, g, campi, errore, () -> {
            ModificaPrenotazione m = new ModificaPrenotazione(nuovoTipo.getValue(), nuovaDenominazione.getText(),
                    new Intervallo(Moduli.leggiData(nuovaData, "data"), nuovoInizio.getValue(), nuovaFine.getValue()));
            if (successive) {
                prenotazioneService.modificaDaQui(p.getId(), m, Moduli.leggiData(nuovoTermine, "termine"));
            } else {
                prenotazioneService.modificaSingola(p.getId(), m);
            }
        });
        onFiltra();
    }

    /**
     * @brief Elimina la prenotazione selezionata dopo conferma o scelta dell'ambito (UC-12).
     * @pre una prenotazione è selezionata nella tabella.
     * @post le occorrenze indicate sono rimosse solo se l'utente conferma.
     */
    public void onElimina() {
        Prenotazione p = tabella.getSelectionModel().getSelectedItem();
        if (p == null) {
            Dialoghi.mostraErrore("Seleziona una prenotazione nella tabella.");
            return;
        }
        try {
            if (p.getSerie().isPresent()) {
                Optional<Ambito> ambito = Dialoghi.chiediAmbito();
                if (!ambito.isPresent()) {
                    return;
                }
                if (ambito.get() == Ambito.SOLA_OCCORRENZA) {
                    prenotazioneService.eliminaSingola(p.getId());
                } else {
                    prenotazioneService.eliminaDaQui(p.getId());
                }
            } else if (Dialoghi.confermaEliminazione("Eliminare la prenotazione «" + p.getDenominazione()
                    + "» del " + p.getIntervallo().getData().format(Moduli.DATA) + "?")) {
                prenotazioneService.eliminaSingola(p.getId());
            }
        } catch (PersistenzaException | ValidazioneException e) {
            Dialoghi.mostraErrore(e.getMessage());
        }
        onFiltra();
    }

    /**
     * @brief Aggiorna la tabella con il filtro e l'ordinamento scelti (UC-13).
     * @pre la sezione Prenotazioni è visibile.
     * @post la tabella mostra le prenotazioni secondo filtro e ordinamento scelti; l'archivio non è modificato.
     */
    public void onFiltra() {
        Predicate<Prenotazione> filtro = p -> true;
        if (PER_AULA.equals(criterio.getValue())) {
            Aula a = filtroAula.getValore();
            filtro = a == null ? p -> false : prenotazioneService.perAula(a.getCodice());
            nessunRisultato.setText(a == null ? "Scegli un'aula" : "Nessuna prenotazione per l'aula " + a);
        } else if (PER_DOCENTE.equals(criterio.getValue())) {
            Docente d = filtroDocente.getValore();
            filtro = d == null ? p -> false : prenotazioneService.perDocente(d.getEmail());
            nessunRisultato.setText(d == null ? "Scegli un docente" : "Nessuna prenotazione per " + d);
        } else {
            nessunRisultato.setText("Nessuna prenotazione");
        }
        Comparator<Prenotazione> criterioOrdine = ORDINE_DATA_DOCENTE.equals(ordine.getValue())
                ? prenotazioneService.perDataDocente() : prenotazioneService.perDataOra();
        tabella.setItems(FXCollections.observableArrayList(prenotazioneService.elenco(filtro, criterioOrdine)));
    }

    /**
     * @brief Restituisce codice e nome di un'aula, per la tabella.
     * @param[in] codice codice dell'aula.
     * @return il testo da mostrare.
     */
    /** Filtra l'elenco delle aule del modulo per capienza minima (IU-INP-01); testo non numerico evidenziato. */
    private void filtraPerCapienza(String testo) {
        capienzaMinima.getStyleClass().remove("campo-errato");
        String t = testo == null ? "" : testo.trim();
        if (t.isEmpty()) {
            aula.setFiltroAggiuntivo(a -> true);
            return;
        }
        try {
            aula.setFiltroAggiuntivo(aulaService.capienzaMinima(Integer.parseInt(t)));
        } catch (NumberFormatException e) {
            capienzaMinima.getStyleClass().add("campo-errato");
            aula.setFiltroAggiuntivo(a -> true);
        }
    }

    private String nomeAula(String codice) {
        Aula a = aulePerCodice.get(codice);
        return a == null ? codice : a.toString();
    }

    /**
     * @brief Restituisce cognome e nome di un docente, per la tabella.
     * @param[in] email e-mail del docente.
     * @return il testo da mostrare.
     */
    private String nomeDocente(String email) {
        Docente d = docentiPerEmail.get(email);
        return d == null ? email : d.getCognome() + " " + d.getNome();
    }

    /**
     * @brief Completa la vista dopo il caricamento di Prenotazioni.fxml.
     *
     * Invocato da FXMLLoader quando i campi @FXML sono già stati iniettati: configura
     * selettori, colonne e collegamenti (binding) tra i controlli.
     */
    @FXML
    private void initialize() {
        campiModulo.put("aula", aula);
        campiModulo.put("docente", docente);
        campiModulo.put("tipo", tipo);
        campiModulo.put("denominazione", denominazione);
        campiModulo.put("data", data);
        campiModulo.put("inizio", inizio);
        campiModulo.put("fine", fine);
        campiModulo.put("termine", termine);

        Moduli.configuraTipo(tipo, TipoAttivita.LEZIONE);
        Moduli.configuraData(data);
        data.setValue(LocalDate.now());
        Moduli.configuraOra(inizio, LocalTime.of(9, 0));
        Moduli.configuraOra(fine, LocalTime.of(11, 0));
        Moduli.configuraData(termine);
        termine.disableProperty().bind(ricorrente.selectedProperty().not());
        capienzaMinima.textProperty().addListener((oss, prima, testo) -> filtraPerCapienza(testo));

        criterio.setItems(FXCollections.observableArrayList(TUTTE, PER_AULA, PER_DOCENTE));
        criterio.setValue(TUTTE);
        ordine.setItems(FXCollections.observableArrayList(ORDINE_DATA_ORA, ORDINE_DATA_DOCENTE));
        ordine.setValue(ORDINE_DATA_ORA);
        filtroAula.visibleProperty().bind(criterio.valueProperty().isEqualTo(PER_AULA));
        filtroAula.managedProperty().bind(filtroAula.visibleProperty());
        filtroDocente.visibleProperty().bind(criterio.valueProperty().isEqualTo(PER_DOCENTE));
        filtroDocente.managedProperty().bind(filtroDocente.visibleProperty());

        Moduli.valori(colonnaData, p -> giorno(p.getIntervallo().getData()));
        Moduli.valori(colonnaOrario, p ->
                p.getIntervallo().getInizio().format(Moduli.ORA) + " - " + p.getIntervallo().getFine().format(Moduli.ORA));
        Moduli.valori(colonnaAula, p -> nomeAula(p.getCodiceAula()));
        Moduli.valori(colonnaDocente, p -> nomeDocente(p.getEmailDocente()));
        Moduli.valori(colonnaTipo, p -> Moduli.nomeTipo(p.getTipo()));
        Moduli.valori(colonnaAttivita, p -> p.getDenominazione());
        Moduli.valori(colonnaRicorrenza, p -> p.getSerie()
                .map(s -> "fino al " + s.getDataTermine().format(Moduli.DATA)).orElse("—"));
        tabella.setRowFactory(t -> {
            TableRow<Prenotazione> r = new TableRow<>();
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

    /**
     * @brief Formatta una data con il giorno della settimana, ad esempio "lun 11/01/2027".
     * @param[in] d data.
     * @return il testo da mostrare.
     */
    private static String giorno(LocalDate d) {
        return d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ITALIAN) + " " + d.format(Moduli.DATA);
    }
}
