package it.unicam.hackhub.controller;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Utente;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountControllerTest extends ControllerTestSupport {

    @Test
    void registrazioneELoginConPasswordCifrata() {
        Utente alice = registra("alice");

        assertTrue(alice.haRuolo(RuoloUtente.UTENTE));
        assertSame(alice, account.login("alice@test.it", PASSWORD));
        assertThrows(HackHubException.class, () -> account.login("alice@test.it", "sbagliata"));
        assertThrows(HackHubException.class, () -> account.login("nessuno@test.it", PASSWORD));
    }

    @Test
    void registrazioneRifiutaDatiNonValidiEDuplicati() {
        registra("alice");

        assertThrows(HackHubException.class, () -> account.registra("A", "B", "alice2", "alice@test.it", PASSWORD));
        assertThrows(HackHubException.class, () -> account.registra("A", "B", "ALICE", "altra@test.it", PASSWORD));
        assertThrows(HackHubException.class, () -> account.registra("A", "B", "zeno", "non-email", PASSWORD));
        assertThrows(HackHubException.class, () -> account.registra("A", "B", "zeno", "zeno@test.it", "corta"));
        assertThrows(HackHubException.class, () -> account.registra("", "B", "zeno", "zeno@test.it", PASSWORD));
    }

    @Test
    void lAdminModificaIRuoliMaNonDiChiFaParteDiUnTeam() {
        Utente alice = registra("alice");
        Utente bruno = registra("bruno");
        teamController.creaTeam(bruno, "Alfa", "desc");

        account.modificaRuolo(admin, alice.getIdUtente(), RuoloUtente.MENTORE);

        assertTrue(alice.haRuolo(RuoloUtente.MENTORE));
        assertThrows(HackHubException.class,
                () -> account.modificaRuolo(admin, bruno.getIdUtente(), RuoloUtente.GIUDICE));
        assertThrows(AccessoNegatoException.class, () -> account.modificaRuolo(null, alice.getIdUtente(), RuoloUtente.UTENTE));
        assertEquals(6, account.getAccount(admin).size());
    }
}
