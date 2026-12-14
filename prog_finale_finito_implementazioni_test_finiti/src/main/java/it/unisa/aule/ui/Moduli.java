package it.unisa.aule.ui;

import it.unisa.aule.model.Prenotazione;
import it.unisa.aule.model.TipoAttivita;
import it.unisa.aule.model.ValidazioneException;
import it.unisa.aule.service.Conflitto;
import it.unisa.aule.service.ConflittoException;
import it.unisa.aule.service.PersistenzaException;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.util.StringConverter;

/**
 * @brief Funzioni di supporto per costruire i moduli della GUI e segnalare i campi errati.
 *
 * Classe di utilità del package ui: non istanziabile.
 */
final class Moduli {

    /** Formato delle date mostrate all'utente. */
    static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Formato degli orari mostrati all'utente. */
    static final DateTimeFormatter ORA = DateTimeFormatter.ofPattern("HH:mm");

    /** Foglio di stile dell'applicazione. */
    static final String STILE = Moduli.class.getResource("stile.css").toExternalForm();

    /** Classe CSS dei campi che hanno causato un errore di validazione. */
    private static final String CAMPO_ERRATO = "campo-errato";
    /** Larghezza massima dei messaggi di errore nei moduli, in pixel. */
    private static final double LARGHEZZA_MESSAGGI = 340;
    /** Primo orario selezionabile. */
    private static final LocalTime PRIMA_ORA = LocalTime.of(7, 0);
    /** Ultimo orario selezionabile. */
    private static final LocalTime ULTIMA_ORA = LocalTime.of(22, 0);
    /** Passo, in minuti, dei selettori di orario. */
    private static final int PASSO_MINUTI = 30;

    private Moduli() {
    }

    /**
     * @brief Carica la vista di una sezione da un file FXML del package ui.
     *
     * Il controller è creato dal chiamante (App lo compone con i Service) e viene
     * passato al loader con setController: per questo i file FXML non dichiarano fx:controller.
     * Il loader inietta i campi @FXML e poi invoca il metodo initialize() del controller.
     * @param[in] nomeFile nome del file FXML, ad esempio "Aule.fxml".
     * @param[in] controller controller della vista.
     * @return il nodo radice descritto dal file.
     * @throws IllegalStateException se il file manca o non è valido (errore di programmazione).
     */
    static Parent caricaVista(String nomeFile, Object controller) {
        FXMLLoader loader = new FXMLLoader(Moduli.class.getResource(nomeFile));
        loader.setController(controller);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare la vista " + nomeFile, e);
        }
    }

    /**
     * @brief Crea una griglia a due colonne (etichetta, campo) con spaziatura uniforme.
     * @return la griglia vuota.
     */
    static GridPane griglia() {
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(8);
        g.setPadding(new Insets(12));
        return g;
    }

    /**
     * @brief Aggiunge a una griglia una riga etichetta-campo.
     * @param[in,out] g griglia.
     * @param[in] riga indice della riga.
     * @param[in] etichetta testo dell'etichetta.
     * @param[in] campo controllo da affiancare.
     */
    static void riga(GridPane g, int riga, String etichetta, Node campo) {
        Label l = new Label(etichetta);
        l.setMinWidth(Region.USE_PREF_SIZE);
        g.add(l, 0, riga);
        g.add(campo, 1, riga);
    }

    /**
     * @brief Crea un campo di testo con un valore iniziale e un suggerimento.
     * @param[in] valore testo iniziale, oppure null.
     * @param[in] suggerimento testo mostrato quando il campo è vuoto.
     * @return il campo di testo.
     */
    static TextField campo(String valore, String suggerimento) {
        TextField t = new TextField(valore == null ? "" : valore);
        t.setPromptText(suggerimento);
        return t;
    }

    /**
     * @brief Legge un numero intero da un campo di testo.
     * @param[in] t campo di testo.
     * @param[in] nomeCampo nome del campo, riportato nell'eccezione.
     * @return il numero letto.
     * @throws ValidazioneException se il testo non è un numero intero.
     */
    static int intero(TextField t, String nomeCampo) {
        try {
            return Integer.parseInt(t.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidazioneException(nomeCampo, "Il campo " + nomeCampo + " deve essere un numero intero");
        }
    }

    /**
     * @brief Evidenzia il campo indicato da un'eccezione di validazione e ne mostra il messaggio (IU-ERR-01).
     * @param[in] campi controlli del modulo, indicizzati con il nome usato nelle eccezioni.
     * @param[in] e eccezione da segnalare.
     * @param[out] messaggio etichetta in cui scrivere il messaggio.
     */
    static void evidenzia(Map<String, ? extends Node> campi, ValidazioneException e, Label messaggio) {
        pulisci(campi, messaggio);
        Node campo = campi.get(e.getCampo());
        if (campo != null) {
            campo.getStyleClass().add(CAMPO_ERRATO);
            campo.requestFocus();
        }
        messaggio.setText(e.getMessage());
    }

    /**
     * @brief Toglie le evidenziazioni di errore e svuota il messaggio.
     * @param[in] campi controlli del modulo.
     * @param[out] messaggio etichetta del messaggio di errore.
     */
    static void pulisci(Map<String, ? extends Node> campi, Label messaggio) {
        for (Node campo : campi.values()) {
            campo.getStyleClass().remove(CAMPO_ERRATO);
        }
        messaggio.setText("");
    }

    /**
     * @brief Crea l'etichetta rossa per i messaggi di errore di un modulo.
     * @return l'etichetta vuota.
     */
    static Label etichettaErrore() {
        Label l = new Label();
        l.getStyleClass().add("messaggio-errore");
        l.setWrapText(true);
        l.setMaxWidth(LARGHEZZA_MESSAGGI);
        return l;
    }

    /**
     * @brief Crea un selettore di orario controllato, a passi di mezz'ora dalle 7 alle 22 (IU-INP-02).
     * @param[in] iniziale orario selezionato inizialmente, oppure null.
     * @return il selettore.
     */
    static ComboBox<LocalTime> selettoreOra(LocalTime iniziale) {
        ComboBox<LocalTime> c = new ComboBox<>();
        configuraOra(c, iniziale);
        return c;
    }

    /**
     * @brief Configura un selettore di orario già esistente (ad esempio dichiarato in FXML).
     *
     * Orari a passi di mezz'ora dalle 7 alle 22, mostrati nel formato hh:mm (IU-INP-02).
     * @param[in,out] c selettore da configurare.
     * @param[in] iniziale orario selezionato inizialmente, oppure null.
     */
    static void configuraOra(ComboBox<LocalTime> c, LocalTime iniziale) {
        ObservableList<LocalTime> orari = FXCollections.observableArrayList();
        for (LocalTime t = PRIMA_ORA; !t.isAfter(ULTIMA_ORA); t = t.plusMinutes(PASSO_MINUTI)) {
            orari.add(t);
        }
        if (iniziale != null && !orari.contains(iniziale)) {
            orari.add(iniziale);
            FXCollections.sort(orari);
        }
        c.setItems(orari);
        c.setConverter(new StringConverter<LocalTime>() {
            @Override
            public String toString(LocalTime t) {
                return t == null ? "" : t.format(ORA);
            }

            @Override
            public LocalTime fromString(String s) {
                return s == null || s.isEmpty() ? null : LocalTime.parse(s, ORA);
            }
        });
        c.setValue(iniziale);
        c.setVisibleRowCount(10);
    }

    /**
     * @brief Mostra un modulo in una finestra modale e lo chiude solo quando il salvataggio riesce.
     *
     * Se @p conferma lancia ValidazioneException il campo errato è evidenziato e la finestra
     * resta aperta con i dati inseriti; i conflitti sono descritti nel messaggio; gli errori di
     * persistenza sono mostrati con Dialoghi.mostraErrore.
     * @param[in] titolo titolo della finestra.
     * @param[in] contenuto griglia del modulo, che contiene già l'etichetta @p errore.
     * @param[in] campi controlli del modulo, indicizzati con il nome usato nelle eccezioni.
     * @param[in] errore etichetta in cui mostrare i messaggi di errore.
     * @param[in] conferma operazione eseguita alla pressione di "Salva".
     * @return true se l'operazione è stata eseguita, false se l'utente ha annullato.
     */
    static boolean apriModulo(String titolo, GridPane contenuto, Map<String, ? extends Node> campi,
                              Label errore, Runnable conferma) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle(titolo);
        d.setHeaderText(titolo);
        d.getDialogPane().getStylesheets().add(STILE);
        d.getDialogPane().setContent(contenuto);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Button salva = (Button) d.getDialogPane().lookupButton(ButtonType.OK);
        salva.setText("Salva");
        ((Button) d.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Annulla");
        salva.addEventFilter(ActionEvent.ACTION, evento -> {
            try {
                pulisci(campi, errore);
                conferma.run();
            } catch (ValidazioneException e) {
                evidenzia(campi, e, errore);
                evento.consume();
            } catch (ConflittoException e) {
                errore.setText(descriviConflitti(e));
                evento.consume();
            } catch (PersistenzaException e) {
                Dialoghi.mostraErrore(e.getMessage());
                evento.consume();
            }
        });
        return d.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    /**
     * @brief Descrive i conflitti di una richiesta di prenotazione (IU-ERR-01).
     * @param[in] e eccezione con i conflitti.
     * @return un testo con una riga per conflitto.
     */
    static String descriviConflitti(ConflittoException e) {
        StringBuilder testo = new StringBuilder("Sovrapposizione con prenotazioni esistenti:");
        for (Conflitto c : e.getConflitti()) {
            Prenotazione r = c.getRichiesta();
            Prenotazione x = c.getEsistente();
            boolean stessaAula = r.getCodiceAula().equals(x.getCodiceAula());
            boolean stessoDocente = r.getEmailDocente().equalsIgnoreCase(x.getEmailDocente());
            String motivo = stessaAula && stessoDocente
                    ? "aula " + x.getCodiceAula() + " e docente " + x.getEmailDocente() + " già impegnati"
                    : stessaAula
                    ? "aula " + x.getCodiceAula() + " già occupata"
                    : "docente " + x.getEmailDocente() + " già impegnato";
            testo.append("\n• ").append(r.getIntervallo().getData().format(DATA)).append(": ")
                    .append(motivo).append(" da «").append(x.getDenominazione()).append("» (")
                    .append(x.getIntervallo().getInizio().format(ORA)).append("-")
                    .append(x.getIntervallo().getFine().format(ORA)).append(")");
        }
        return testo.toString();
    }

    /**
     * @brief Imposta il valore mostrato da una colonna di sola lettura (ad esempio dichiarata in FXML).
     * @param[in,out] c colonna.
     * @param[in] valore funzione che estrae il valore dalla riga.
     */
    static <S, V> void valori(TableColumn<S, V> c, Function<S, V> valore) {
        c.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(valore.apply(d.getValue())));
    }

    /**
     * @brief Crea un selettore di data che mostra e accetta il formato gg/mm/aaaa (IU-INP-02).
     * @param[in] iniziale data selezionata inizialmente, oppure null.
     * @return il selettore.
     */
    static DatePicker selettoreData(LocalDate iniziale) {
        DatePicker d = new DatePicker(iniziale);
        d.setPromptText("gg/mm/aaaa");
        d.setPrefWidth(140);
        configuraData(d);
        return d;
    }

    /**
     * @brief Configura un selettore di data già esistente (ad esempio dichiarato in FXML)
     * perché mostri e accetti il formato gg/mm/aaaa (IU-INP-02).
     * @param[in,out] d selettore da configurare.
     */
    static void configuraData(DatePicker d) {
        d.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate data) {
                return data == null ? "" : data.format(DATA);
            }

            @Override
            public LocalDate fromString(String s) {
                return s == null || s.trim().isEmpty() ? null : LocalDate.parse(s.trim(), DATA);
            }
        });
        // Il testo digitato è acquisito anche quando il campo perde il focus, non solo con Invio.
        d.getEditor().focusedProperty().addListener((oss, prima, focus) -> {
            if (!focus) {
                try {
                    leggiData(d, "data");
                } catch (ValidazioneException e) {
                    // il testo resta visibile; l'errore è segnalato quando il modulo viene confermato
                }
            }
        });
    }

    /**
     * @brief Legge la data di un selettore, compresa quella digitata e non ancora confermata.
     * @param[in] d selettore di data.
     * @param[in] nomeCampo nome del campo, riportato nell'eccezione.
     * @return la data, oppure null se il campo è vuoto.
     * @throws ValidazioneException se il testo non è una data nel formato gg/mm/aaaa.
     */
    static LocalDate leggiData(DatePicker d, String nomeCampo) {
        String testo = d.getEditor().getText();
        if (testo == null || testo.trim().isEmpty()) {
            d.setValue(null);
            return null;
        }
        try {
            LocalDate data = d.getConverter().fromString(testo);
            d.setValue(data);
            return data;
        } catch (DateTimeParseException e) {
            throw new ValidazioneException(nomeCampo, "Data non valida: usa il formato gg/mm/aaaa");
        }
    }

    /**
     * @brief Crea un selettore del tipo di attività con nomi leggibili (es. "Seminario").
     * @param[in] iniziale tipo selezionato inizialmente.
     * @return il selettore.
     */
    static ComboBox<TipoAttivita> selettoreTipo(TipoAttivita iniziale) {
        ComboBox<TipoAttivita> c = new ComboBox<>();
        configuraTipo(c, iniziale);
        return c;
    }

    /**
     * @brief Configura un selettore del tipo di attività già esistente (ad esempio dichiarato in FXML).
     * @param[in,out] c selettore da configurare.
     * @param[in] iniziale tipo selezionato inizialmente.
     */
    static void configuraTipo(ComboBox<TipoAttivita> c, TipoAttivita iniziale) {
        c.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
        c.setConverter(new StringConverter<TipoAttivita>() {
            @Override
            public String toString(TipoAttivita t) {
                return nomeTipo(t);
            }

            @Override
            public TipoAttivita fromString(String s) {
                for (TipoAttivita t : TipoAttivita.values()) {
                    if (nomeTipo(t).equals(s)) {
                        return t;
                    }
                }
                return null;
            }
        });
        c.setValue(iniziale);
    }

    /**
     * @brief Restituisce il nome leggibile di un tipo di attività.
     * @param[in] t tipo di attività, oppure null.
     * @return il nome con l'iniziale maiuscola (stringa vuota se @p t è null).
     */
    static String nomeTipo(TipoAttivita t) {
        if (t == null) {
            return "";
        }
        String n = t.name().toLowerCase(Locale.ITALIAN);
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }
}
