package it.unisa.aule.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * @brief Test delle anagrafiche Aula e Docente (ED-AUL-01, ED-DOC-01, ED-DOC-02).
 */
class AnagraficheTest {

    /** @brief Un'aula valida conserva i valori, senza spazi superflui. */
    @Test
    void aulaValidaConservaIValori() {
        Aula a = new Aula("  P1 ", " Aula P1", "Edificio E ", -1, 1);
        assertEquals("P1", a.getCodice());
        assertEquals("Aula P1", a.getNome());
        assertEquals("Edificio E", a.getEdificio());
        assertEquals(-1, a.getPiano());
        assertEquals(1, a.getCapienza());
    }

    /** @brief Capienza zero o negativa è rifiutata (valore limite). */
    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void capienzaNonPositivaRifiutata(int capienza) {
        ValidazioneException e = assertThrows(ValidazioneException.class,
                () -> new Aula("P1", "Aula", "E", 0, capienza));
        assertEquals("capienza", e.getCampo());
    }

    /** @brief ED-AUL-02: il codice dell'aula deve essere alfanumerico. */
    @Test
    void codiceAulaAlfanumerico() {
        assertEquals("P1", new Aula("P1", "Aula", "E", 0, 10).getCodice());
        assertEquals("Lab3", new Aula("Lab3", "Aula", "E", 0, 10).getCodice());
        assertEquals("codice", assertThrows(ValidazioneException.class,
                () -> new Aula("P 1", "Aula", "E", 0, 10)).getCampo());
        assertThrows(ValidazioneException.class, () -> new Aula("P-1", "Aula", "E", 0, 10));
        assertThrows(ValidazioneException.class, () -> new Aula("P1!", "Aula", "E", 0, 10));
    }

    /** @brief Codice, nome ed edificio vuoti o nulli sono rifiutati e il campo è indicato. */
    @Test
    void campiVuotiDellAulaRifiutati() {
        assertEquals("codice", assertThrows(ValidazioneException.class,
                () -> new Aula("  ", "Aula", "E", 0, 10)).getCampo());
        assertEquals("nome", assertThrows(ValidazioneException.class,
                () -> new Aula("P1", null, "E", 0, 10)).getCampo());
        assertEquals("edificio", assertThrows(ValidazioneException.class,
                () -> new Aula("P1", "Aula", "", 0, 10)).getCampo());
    }

    /** @brief Aule con gli stessi valori sono uguali e hanno lo stesso hash. */
    @Test
    void uguaglianzaAule() {
        Aula a = new Aula("P1", "Aula", "E", 0, 10);
        Aula b = new Aula("P1", "Aula", "E", 0, 10);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new Aula("P1", "Aula", "E", 0, 11));
        assertEquals("P1 - Aula", a.toString());
    }

    /** @brief L'e-mail del docente è memorizzata in minuscolo (ED-DOC-02). */
    @Test
    void emailConvertitaInMinuscolo() {
        Docente d = new Docente(" M.Rossi@UNISA.it ", "Mario", "Rossi");
        assertEquals("m.rossi@unisa.it", d.getEmail());
        assertEquals("Mario", d.getNome());
        assertEquals("Rossi", d.getCognome());
        assertEquals(d, new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
    }

    /** @brief E-mail di formato non valido sono rifiutate. */
    @ParameterizedTest
    @ValueSource(strings = {"rossi", "rossi@", "@unisa.it", "rossi@unisa", "ro ssi@unisa.it", "a@b@c.it"})
    void emailNonValidaRifiutata(String email) {
        assertEquals("email", assertThrows(ValidazioneException.class,
                () -> new Docente(email, "Mario", "Rossi")).getCampo());
    }

    /** @brief Nome e cognome vuoti sono rifiutati. */
    @Test
    void nomeECognomeObbligatori() {
        assertEquals("nome", assertThrows(ValidazioneException.class,
                () -> new Docente("a@b.it", " ", "Rossi")).getCampo());
        assertEquals("cognome", assertThrows(ValidazioneException.class,
                () -> new Docente("a@b.it", "Mario", null)).getCampo());
        assertFalse(new Docente("a@b.it", "Mario", "Rossi").equals("a@b.it"));
    }
}
