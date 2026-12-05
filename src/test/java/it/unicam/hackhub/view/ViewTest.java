package it.unicam.hackhub.view;

import it.unicam.hackhub.Piattaforma;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifica che le view mostrino la conferma nei flussi principali e il messaggio d'errore
 * (senza propagare l'eccezione) nei flussi alternativi.
 */
class ViewTest {

    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private Piattaforma hub;

    @BeforeEach
    void prepara() {
        hub = new Piattaforma(new PrintStream(buffer, true, StandardCharsets.UTF_8));
    }

    private String output() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void registrazioneELoginMostranoConfermaOErrore() {
        assertNotNull(hub.account().registra("Alice", "Rossi", "alice", "alice@test.it", "password1"));
        assertNull(hub.account().registra("Alice", "Rossi", "alice", "alice@test.it", "password1"));
        assertNull(hub.account().login("alice@test.it", "sbagliata"));

        assertTrue(output().contains("OK  registrazione completata"));
        assertTrue(output().contains("x   Email o username già registrati"));
        assertTrue(output().contains("x   Credenziali errate"));
    }

    @Test
    void ilLogoutNonConfermatoMantieneLaSessione() {
        Utente alice = hub.account().registra("Alice", "Rossi", "alice", "alice@test.it", "password1");
        hub.account().login("alice@test.it", "password1");

        assertFalse(hub.account().logout(alice, false));
        assertTrue(hub.accountController().isAutenticato(alice));
        assertTrue(hub.account().logout(alice, true));
        assertFalse(hub.accountController().isAutenticato(alice));
        assertTrue(output().contains("sessione mantenuta"));
    }

    @Test
    void laViewDeiTeamMostraGliInvitiRicevuti() {
        Utente alice = hub.account().registra("Alice", "Rossi", "alice", "alice@test.it", "password1");
        Utente bruno = hub.account().registra("Bruno", "Bianchi", "bruno", "bruno@test.it", "password2");
        Team alfa = hub.team().creaTeam(alice, "Alfa", "desc");
        hub.team().invitaUtente(alice, "bruno@test.it");

        assertNotNull(alfa);
        assertEquals(1, hub.team().mostraInviti(bruno).size());
        assertTrue(output().contains("Invito da @alice a @bruno per il team Alfa [IN_ATTESA]"));
        assertNull(hub.team().creaTeam(alice, "Beta", "desc"));
    }

    @Test
    void lAdminVedeGliAccountEAssegnaIRuoli() {
        Utente marco = hub.account().registra("Marco", "Blu", "marco", "marco@test.it", "password1");

        assertNotNull(hub.amministrazione().modificaRuolo(hub.admin(), marco.getIdUtente(),
                RuoloUtente.ORGANIZZATORE));
        hub.amministrazione().mostraAccount(hub.admin());

        assertTrue(output().contains("OK  privilegi aggiornati"));
        assertTrue(output().contains("@marco (Marco Blu, ORGANIZZATORE)"));
    }
}
