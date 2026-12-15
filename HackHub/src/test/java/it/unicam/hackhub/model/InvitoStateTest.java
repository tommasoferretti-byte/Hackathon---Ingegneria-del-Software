package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InvitoStateTest extends ModelloTestSupport {

    private Utente alice;
    private Utente bruno;
    private Team team;

    @BeforeEach
    void prepara() {
        alice = utente("alice");
        bruno = utente("bruno");
        team = new Team("Alfa", "desc", alice);
    }

    @Test
    void unNuovoInvitoEInAttesaEScadeDopoUnaSettimana() {
        Invito invito = new Invito(alice, bruno, team);

        assertTrue(invito.isInAttesa());
        assertEquals("IN_ATTESA", invito.getStato().getNome());
        assertEquals(INIZIO_TEST.plusDays(Invito.GIORNI_VALIDITA), invito.getDataScadenza());
    }

    @Test
    void accettareAggiungeIlDestinatarioAlTeam() {
        Invito invito = new Invito(alice, bruno, team);

        invito.accetta();

        assertEquals("ACCETTATO", invito.getStato().getNome());
        assertSame(team, bruno.getTeam());
        assertEquals(2, team.contaMembri());
        assertThrows(HackHubException.class, invito::rifiuta);
    }

    @Test
    void unInvitoRifiutatoNonPuoEssereAccettato() {
        Invito invito = new Invito(alice, bruno, team);

        invito.rifiuta();

        assertEquals("RIFIUTATO", invito.getStato().getNome());
        assertThrows(HackHubException.class, invito::accetta);
        assertTrue(bruno.isLibero());
    }

    @Test
    void accettareUnInvitoScadutoLoPortaNelloStatoScaduto() {
        Invito invito = new Invito(alice, bruno, team);
        vaiA(INIZIO_TEST.plusDays(Invito.GIORNI_VALIDITA + 1));

        assertTrue(invito.isScaduto());
        assertThrows(HackHubException.class, invito::accetta);
        assertEquals("SCADUTO", invito.getStato().getNome());
        assertFalse(team.isMembro(bruno));
    }
}
