package it.unicam.hackhub.service;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Utente;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountServiceTest extends ServiceTestSupport {

    @Test
    void registrazioneCreaUnUtenteConPasswordCifrata() {
        Utente alice = registra("alice");

        assertEquals(RuoloUtente.UTENTE, alice.getRuolo());
        assertNotEquals(PASSWORD, account.cifraPassword("altra"));
        assertSame(alice, account.login("alice@test.it", PASSWORD));
    }

    @Test
    void registrazioneRifiutaDatiNonValidi() {
        assertThrows(HackHubException.class, () -> account.registra("A", "B", "a", "non-una-email", PASSWORD));
        assertThrows(HackHubException.class, () -> account.registra("A", "B", "a", "a@test.it", "corta"));
        assertThrows(HackHubException.class, () -> account.registra("", "B", "a", "a@test.it", PASSWORD));
    }

    @Test
    void emailEUsernameSonoUnivoci() {
        registra("alice");

        assertThrows(HackHubException.class, () -> account.registra("A", "B", "altro", "alice@test.it", PASSWORD));
        assertThrows(HackHubException.class, () -> account.registra("A", "B", "alice", "altro@test.it", PASSWORD));
    }

    @Test
    void loginConCredenzialiErrate() {
        registra("alice");

        assertThrows(HackHubException.class, () -> account.login("alice@test.it", "sbagliata1"));
        assertThrows(HackHubException.class, () -> account.login("nessuno@test.it", PASSWORD));
    }

    @Test
    void aggiornaProfiloControllaLoUsername() {
        Utente alice = registra("alice");
        registra("bruno");

        assertThrows(HackHubException.class, () -> account.aggiornaProfilo(alice, "Alice", "Rossi", "bruno"));
        account.aggiornaProfilo(alice, "Alice", "Rossi", "alice.r");
        assertEquals("alice.r", alice.getUsername());
    }
}
