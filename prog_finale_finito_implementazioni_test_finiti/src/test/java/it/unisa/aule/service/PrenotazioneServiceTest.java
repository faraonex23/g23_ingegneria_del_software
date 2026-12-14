package it.unisa.aule.service;

import static it.unisa.aule.Fixture.AULA_P1;
import static it.unisa.aule.Fixture.AULA_P2;
import static it.unisa.aule.Fixture.BIANCHI;
import static it.unisa.aule.Fixture.LUNEDI;
import static it.unisa.aule.Fixture.ROSSI;
import static it.unisa.aule.Fixture.intervallo;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.aule.model.Archivio;
import it.unisa.aule.model.Intervallo;
import it.unisa.aule.model.Prenotazione;
import it.unisa.aule.model.Serie;
import it.unisa.aule.model.TipoAttivita;
import it.unisa.aule.model.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di PrenotazioneService (UC-10 – UC-13).
 *
 * La serie di riferimento ha quattro occorrenze il lunedì 9-11 (settimane 0-3).
 */
class PrenotazioneServiceTest {

    private static final LocalDate TERMINE = LUNEDI.plusWeeks(3);

    private ArchivioInMemoria repository;
    private ContestoArchivio contesto;
    private PrenotazioneService servizio;

    /** @brief Archivio con due aule e due docenti, senza prenotazioni. */
    @BeforeEach
    void prepara() {
        Archivio iniziale = new Archivio();
        iniziale.inserisciAula(AULA_P1);
        iniziale.inserisciAula(AULA_P2);
        iniziale.inserisciDocente(ROSSI);
        iniziale.inserisciDocente(BIANCHI);
        repository = new ArchivioInMemoria(iniziale);
        contesto = new ContestoArchivio(repository);
        contesto.avvia();
        servizio = new PrenotazioneService(contesto, new VerificaConflitti(), new GeneratoreRicorrenza());
    }

    private static DatiPrenotazione dati(String aula, String docente, Intervallo i) {
        return new DatiPrenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", i);
    }

    private List<Prenotazione> tutte() {
        return servizio.elenco(p -> true, servizio.perDataOra());
    }

    private Prenotazione occorrenza(LocalDate data) {
        return tutte().stream().filter(p -> p.getIntervallo().getData().equals(data)).findFirst().get();
    }

    private void creaSerieDiRiferimento() {
        servizio.creaSerie(dati("P1", ROSSI.getEmail(), intervallo(LUNEDI, 9, 11)), TERMINE);
    }

    /** @brief UC-10: prenotazione singola salvata; l'e-mail del docente è normalizzata. */
    @Test
    void creaSingola() {
        servizio.creaSingola(dati("P1", "M.Rossi@UNISA.it", intervallo(LUNEDI, 9, 11)));
        List<Prenotazione> p = tutte();
        assertEquals(1, p.size());
        assertEquals(ROSSI.getEmail(), p.get(0).getEmailDocente());
        assertFalse(p.get(0).getSerie().isPresent());
        assertEquals(1, repository.getSalvato().prenotazioni().size());
    }

    /** @brief UC-10: aula o docente inesistenti sono rifiutati. */
    @Test
    void creaSingolaRiferimentiInesistenti() {
        assertEquals("aula", assertThrows(ValidazioneException.class,
                () -> servizio.creaSingola(dati("XX", ROSSI.getEmail(), intervallo(LUNEDI, 9, 11)))).getCampo());
        assertEquals("docente", assertThrows(ValidazioneException.class,
                () -> servizio.creaSingola(dati("P1", "ignoto@unisa.it", intervallo(LUNEDI, 9, 11)))).getCampo());
        assertEquals("denominazione", assertThrows(ValidazioneException.class,
                () -> servizio.creaSingola(new DatiPrenotazione("P1", ROSSI.getEmail(),
                        TipoAttivita.ESAME, "", intervallo(LUNEDI, 9, 11)))).getCampo());
        assertTrue(tutte().isEmpty());
    }

    /** @brief UC-10: sovrapposizione di aula o di docente rifiutata; fasce consecutive ammesse. */
    @Test
    void creaSingolaConflitti() {
        servizio.creaSingola(dati("P1", ROSSI.getEmail(), intervallo(LUNEDI, 9, 11)));
        ConflittoException aula = assertThrows(ConflittoException.class,
                () -> servizio.creaSingola(dati("P1", BIANCHI.getEmail(), intervallo(LUNEDI, 10, 12))));
        assertEquals(1, aula.getConflitti().size());
        assertThrows(ConflittoException.class,
                () -> servizio.creaSingola(dati("P2", ROSSI.getEmail(), intervallo(LUNEDI, 8, 10))));
        servizio.creaSingola(dati("P1", BIANCHI.getEmail(), intervallo(LUNEDI, 11, 13)));
        assertEquals(2, tutte().size());
    }

    /** @brief UC-10: un errore di salvataggio non lascia prenotazioni in memoria. */
    @Test
    void creaSingolaConErroreDiSalvataggio() {
        repository.setGuasto(true);
        assertThrows(PersistenzaException.class,
                () -> servizio.creaSingola(dati("P1", ROSSI.getEmail(), intervallo(LUNEDI, 9, 11))));
        assertTrue(tutte().isEmpty());
    }

    /** @brief UC-10 ricorrente: un'occorrenza a settimana, tutte nella stessa serie. */
    @Test
    void creaSerie() {
        creaSerieDiRiferimento();
        List<Prenotazione> p = tutte();
        assertEquals(4, p.size());
        Serie serie = p.get(0).getSerie().get();
        assertEquals(TERMINE, serie.getDataTermine());
        for (int k = 0; k < 4; k++) {
            assertEquals(LUNEDI.plusWeeks(k), p.get(k).getIntervallo().getData());
            assertEquals(serie, p.get(k).getSerie().get());
        }
        assertEquals(4, p.stream().map(Prenotazione::getId).distinct().count());
    }

    /** @brief UC-10 ricorrente: se un'occorrenza è in conflitto nessuna viene salvata. */
    @Test
    void creaSerieTuttoONiente() {
        servizio.creaSingola(dati("P1", BIANCHI.getEmail(), intervallo(LUNEDI.plusWeeks(2), 10, 12)));
        ConflittoException e = assertThrows(ConflittoException.class, this::creaSerieDiRiferimento);
        assertEquals(LUNEDI.plusWeeks(2), e.getConflitti().get(0).getRichiesta().getIntervallo().getData());
        assertEquals(1, tutte().size());
        assertEquals("termine", assertThrows(ValidazioneException.class,
                () -> servizio.creaSerie(dati("P2", ROSSI.getEmail(), intervallo(LUNEDI, 9, 11)),
                        LUNEDI.minusDays(1))).getCampo());
    }

    /** @brief UC-11: la modifica di una singola occorrenza la lascia nella serie. */
    @Test
    void modificaSingolaInSerie() {
        creaSerieDiRiferimento();
        Prenotazione seconda = occorrenza(LUNEDI.plusWeeks(1));
        ModificaPrenotazione m = new ModificaPrenotazione(TipoAttivita.ESAME, "Prova intercorso",
                intervallo(LUNEDI.plusWeeks(1).plusDays(2), 10, 12));
        servizio.modificaSingola(seconda.getId(), m);

        Prenotazione modificata = contesto.archivio().prenotazione(seconda.getId()).get();
        assertEquals(TipoAttivita.ESAME, modificata.getTipo());
        assertEquals("Prova intercorso", modificata.getDenominazione());
        assertEquals(seconda.getSerie(), modificata.getSerie());
        assertEquals("P1", modificata.getCodiceAula());
        assertEquals(4, tutte().size());
        assertEquals(TipoAttivita.LEZIONE, occorrenza(LUNEDI.plusWeeks(2)).getTipo());
    }

    /** @brief UC-11: una fascia che si sovrappone solo a sé stessa non è un conflitto. */
    @Test
    void modificaSingolaSovrappostaASeStessa() {
        servizio.creaSingola(dati("P1", ROSSI.getEmail(), intervallo(LUNEDI, 9, 11)));
        UUID id = tutte().get(0).getId();
        servizio.modificaSingola(id, new ModificaPrenotazione(TipoAttivita.LEZIONE, "X", intervallo(LUNEDI, 10, 12)));
        assertEquals(LocalTime.of(10, 0), tutte().get(0).getIntervallo().getInizio());
        assertEquals(1, tutte().size());
    }

    /** @brief UC-11: data oltre il termine, conflitto o id inesistente lasciano i dati invariati. */
    @Test
    void modificaSingolaRifiutata() {
        creaSerieDiRiferimento();
        servizio.creaSingola(dati("P2", ROSSI.getEmail(), intervallo(LUNEDI.plusDays(1), 9, 11)));
        Prenotazione prima = occorrenza(LUNEDI);

        assertEquals("data", assertThrows(ValidazioneException.class,
                () -> servizio.modificaSingola(prima.getId(), new ModificaPrenotazione(
                        TipoAttivita.LEZIONE, "X", intervallo(TERMINE.plusDays(1), 9, 11)))).getCampo());
        assertDoesNotThrow(() -> servizio.modificaSingola(prima.getId(), new ModificaPrenotazione(
                TipoAttivita.LEZIONE, "X", intervallo(TERMINE, 15, 16))));
        List<Prenotazione> stato = tutte();
        assertThrows(ConflittoException.class, () -> servizio.modificaSingola(prima.getId(),
                new ModificaPrenotazione(TipoAttivita.LEZIONE, "X", intervallo(LUNEDI.plusDays(1), 10, 11))));
        assertThrows(ValidazioneException.class, () -> servizio.modificaSingola(UUID.randomUUID(),
                new ModificaPrenotazione(TipoAttivita.LEZIONE, "X", intervallo(LUNEDI, 9, 11))));
        assertEquals(stato, tutte());
    }

    /** @brief UC-11 "questa e le successive": divisione della serie e taglio oltre il termine. */
    @Test
    void modificaDaQuiDivideLaSerie() {
        creaSerieDiRiferimento();
        Prenotazione prima = occorrenza(LUNEDI);
        Prenotazione seconda = occorrenza(LUNEDI.plusWeeks(1));
        Prenotazione terza = occorrenza(LUNEDI.plusWeeks(2));
        UUID serieOriginale = prima.getSerie().get().getId();

        // Dal lunedì al martedì, 14-16: l'ultima occorrenza (martedì oltre il termine) è rimossa.
        servizio.modificaDaQui(seconda.getId(), new ModificaPrenotazione(TipoAttivita.SEMINARIO, "Seminario",
                intervallo(LUNEDI.plusWeeks(1).plusDays(1), 14, 16)), TERMINE);

        List<Prenotazione> p = tutte();
        assertEquals(3, p.size());
        Prenotazione precedente = contesto.archivio().prenotazione(prima.getId()).get();
        assertEquals(serieOriginale, precedente.getSerie().get().getId());
        assertEquals(LUNEDI, precedente.getSerie().get().getDataTermine());
        assertEquals(TipoAttivita.LEZIONE, precedente.getTipo());

        Prenotazione nuovaSeconda = contesto.archivio().prenotazione(seconda.getId()).get();
        Prenotazione nuovaTerza = contesto.archivio().prenotazione(terza.getId()).get();
        assertEquals(LUNEDI.plusWeeks(1).plusDays(1), nuovaSeconda.getIntervallo().getData());
        assertEquals(LocalTime.of(14, 0), nuovaTerza.getIntervallo().getInizio());
        assertEquals(TipoAttivita.SEMINARIO, nuovaTerza.getTipo());
        assertNotEquals(serieOriginale, nuovaSeconda.getSerie().get().getId());
        assertEquals(nuovaSeconda.getSerie(), nuovaTerza.getSerie());
        assertEquals(TERMINE, nuovaTerza.getSerie().get().getDataTermine());
        assertDoesNotThrow(contesto.archivio()::verificaIntegrita);
    }

    /** @brief UC-11: dalla prima occorrenza la serie non si divide; il termine posticipato aggiunge occorrenze. */
    @Test
    void modificaDaQuiConTerminePosticipato() {
        creaSerieDiRiferimento();
        Prenotazione prima = occorrenza(LUNEDI);
        servizio.modificaDaQui(prima.getId(), new ModificaPrenotazione(TipoAttivita.LEZIONE, "Ingegneria del Software",
                intervallo(LUNEDI, 15, 17)), TERMINE.plusWeeks(2));

        List<Prenotazione> p = tutte();
        assertEquals(6, p.size());
        for (int k = 0; k < 6; k++) {
            assertEquals(LUNEDI.plusWeeks(k), p.get(k).getIntervallo().getData());
            assertEquals(LocalTime.of(15, 0), p.get(k).getIntervallo().getInizio());
            assertEquals(prima.getSerie().get().getId(), p.get(k).getSerie().get().getId());
            assertEquals(TERMINE.plusWeeks(2), p.get(k).getSerie().get().getDataTermine());
        }
        assertDoesNotThrow(contesto.archivio()::verificaIntegrita);
    }

    /** @brief UC-11: le date eliminate in precedenza non ricompaiono. */
    @Test
    void modificaDaQuiNonRipristinaDateEliminate() {
        creaSerieDiRiferimento();
        servizio.eliminaSingola(occorrenza(LUNEDI.plusWeeks(2)).getId());
        Prenotazione seconda = occorrenza(LUNEDI.plusWeeks(1));
        servizio.modificaDaQui(seconda.getId(), new ModificaPrenotazione(TipoAttivita.LEZIONE, "X",
                intervallo(LUNEDI.plusWeeks(1), 9, 11)), TERMINE.plusWeeks(1));
        List<LocalDate> date = tutte().stream().map(p -> p.getIntervallo().getData()).collect(Collectors.toList());
        assertFalse(date.contains(LUNEDI.plusWeeks(2)));
        assertTrue(date.contains(TERMINE.plusWeeks(1)));
        assertEquals(4, date.size());
    }

    /** @brief UC-11: estendendo il termine non ricompare nemmeno l'ultima data eliminata (Design 6.1). */
    @Test
    void modificaDaQuiNonRipristinaUltimaDataEliminata() {
        creaSerieDiRiferimento();
        servizio.eliminaSingola(occorrenza(TERMINE).getId());
        Prenotazione prima = occorrenza(LUNEDI);
        servizio.modificaDaQui(prima.getId(), new ModificaPrenotazione(TipoAttivita.LEZIONE, "X",
                intervallo(LUNEDI, 9, 11)), TERMINE.plusWeeks(2));
        List<LocalDate> date = tutte().stream().map(p -> p.getIntervallo().getData()).collect(Collectors.toList());
        assertFalse(date.contains(TERMINE));
        assertTrue(date.contains(TERMINE.plusWeeks(1)));
        assertTrue(date.contains(TERMINE.plusWeeks(2)));
        assertEquals(5, date.size());
    }

    /** @brief UC-11: modificaDaQui su prenotazione singola, termine errato o conflitto: nulla cambia. */
    @Test
    void modificaDaQuiRifiutata() {
        creaSerieDiRiferimento();
        servizio.creaSingola(dati("P1", BIANCHI.getEmail(), intervallo(LUNEDI.plusWeeks(3), 14, 16)));
        Prenotazione singola = tutte().stream().filter(p -> !p.getSerie().isPresent()).findFirst().get();
        Prenotazione seconda = occorrenza(LUNEDI.plusWeeks(1));
        List<Prenotazione> stato = tutte();
        ModificaPrenotazione pomeriggio = new ModificaPrenotazione(TipoAttivita.LEZIONE, "X",
                intervallo(LUNEDI.plusWeeks(1), 14, 16));

        assertEquals("serie", assertThrows(ValidazioneException.class,
                () -> servizio.modificaDaQui(singola.getId(), pomeriggio, TERMINE)).getCampo());
        assertEquals("termine", assertThrows(ValidazioneException.class,
                () -> servizio.modificaDaQui(seconda.getId(), pomeriggio, LUNEDI)).getCampo());
        ConflittoException e = assertThrows(ConflittoException.class,
                () -> servizio.modificaDaQui(seconda.getId(), pomeriggio, TERMINE));
        assertEquals(singola.getId(), e.getConflitti().get(0).getEsistente().getId());
        assertEquals(stato, tutte());
    }

    /** @brief UC-12: eliminazione di una sola occorrenza. */
    @Test
    void eliminaSingola() {
        creaSerieDiRiferimento();
        UUID id = occorrenza(LUNEDI.plusWeeks(1)).getId();
        servizio.eliminaSingola(id);
        assertFalse(contesto.archivio().prenotazione(id).isPresent());
        assertEquals(3, tutte().size());
        assertThrows(ValidazioneException.class, () -> servizio.eliminaSingola(id));
    }

    /** @brief UC-12: eliminazione delle occorrenze future; il termine delle precedenti è aggiornato. */
    @Test
    void eliminaDaQui() {
        creaSerieDiRiferimento();
        servizio.eliminaDaQui(occorrenza(LUNEDI.plusWeeks(2)).getId());
        List<Prenotazione> p = tutte();
        assertEquals(2, p.size());
        for (Prenotazione rimasta : p) {
            assertEquals(LUNEDI.plusWeeks(1), rimasta.getSerie().get().getDataTermine());
        }
        assertDoesNotThrow(contesto.archivio()::verificaIntegrita);

        servizio.eliminaDaQui(occorrenza(LUNEDI).getId());
        assertTrue(tutte().isEmpty());
    }

    /** @brief UC-12: eliminaDaQui su una prenotazione singola è rifiutata. */
    @Test
    void eliminaDaQuiSuSingola() {
        servizio.creaSingola(dati("P1", ROSSI.getEmail(), intervallo(LUNEDI, 9, 11)));
        assertThrows(ValidazioneException.class, () -> servizio.eliminaDaQui(tutte().get(0).getId()));
        assertEquals(1, tutte().size());
    }

    /** @brief UC-13: filtri per aula e docente, ordinamento per data e ora. */
    @Test
    void elencoFiltratoEOrdinato() {
        servizio.creaSingola(dati("P2", BIANCHI.getEmail(), intervallo(LUNEDI.plusDays(1), 9, 11)));
        servizio.creaSingola(dati("P1", ROSSI.getEmail(), intervallo(LUNEDI.plusDays(1), 8, 9)));
        servizio.creaSingola(dati("P1", BIANCHI.getEmail(), intervallo(LUNEDI, 16, 18)));

        List<Prenotazione> p = tutte();
        assertEquals(LUNEDI, p.get(0).getIntervallo().getData());
        assertEquals(LocalTime.of(8, 0), p.get(1).getIntervallo().getInizio());
        assertEquals("P2", p.get(2).getCodiceAula());

        assertEquals(2, servizio.elenco(servizio.perAula("P1"), servizio.perDataOra()).size());
        List<Prenotazione> bianchi = servizio.elenco(servizio.perDocente("L.BIANCHI@unisa.it"), servizio.perDataOra());
        assertEquals(2, bianchi.size());
        assertEquals(1, servizio.elenco(servizio.perAula("P1").and(servizio.perDocente(ROSSI.getEmail())),
                servizio.perDataOra()).size());
        assertTrue(servizio.elenco(servizio.perAula("ZZ"), servizio.perDataOra()).isEmpty());
    }

    /** @brief UC-13: ordinamento per data e poi per cognome e nome del docente. */
    @Test
    void ordinamentoPerDataEDocente() {
        servizio.creaSingola(dati("P1", ROSSI.getEmail(), intervallo(LUNEDI, 8, 9)));
        servizio.creaSingola(dati("P2", BIANCHI.getEmail(), intervallo(LUNEDI, 16, 17)));
        servizio.creaSingola(dati("P2", ROSSI.getEmail(), intervallo(LUNEDI.minusDays(1), 18, 19)));
        List<Prenotazione> p = servizio.elenco(x -> true, servizio.perDataDocente());
        assertEquals(LUNEDI.minusDays(1), p.get(0).getIntervallo().getData());
        assertEquals(BIANCHI.getEmail(), p.get(1).getEmailDocente());
        assertEquals(ROSSI.getEmail(), p.get(2).getEmailDocente());
    }

    /** @brief Una prenotazione con data già passata è rifiutata e l'archivio non cambia. */
    @Test
    void prenotazioneNelPassatoRifiutata() {
        LocalDate ieri = LocalDate.now().minusDays(1);
        ValidazioneException e = assertThrows(ValidazioneException.class,
                () -> servizio.creaSingola(dati("P1", ROSSI.getEmail(), intervallo(ieri, 9, 11))));
        assertEquals("data", e.getCampo());
        assertThrows(ValidazioneException.class,
                () -> servizio.creaSerie(dati("P1", ROSSI.getEmail(), intervallo(ieri, 9, 11)), LUNEDI));
        assertTrue(contesto.archivio().prenotazioni().isEmpty());
    }

    /** @brief Una prenotazione non può essere spostata nel passato. */
    @Test
    void modificaVersoIlPassatoRifiutata() {
        servizio.creaSingola(dati("P1", ROSSI.getEmail(), intervallo(LUNEDI, 9, 11)));
        Prenotazione p = contesto.archivio().prenotazioni().iterator().next();
        ModificaPrenotazione m = new ModificaPrenotazione(TipoAttivita.LEZIONE, "Ingegneria del Software",
                intervallo(LocalDate.now().minusDays(1), 9, 11));
        assertThrows(ValidazioneException.class, () -> servizio.modificaSingola(p.getId(), m));
        assertEquals(LUNEDI, contesto.archivio().prenotazioni().iterator().next().getIntervallo().getData());
    }
}
