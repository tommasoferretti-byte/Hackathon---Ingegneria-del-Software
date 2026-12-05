package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamTest extends ModelloTestSupport {

    @Test
    void ilFondatoreDiventaMembroETeamLeader() {
        Utente alice = utente("alice");
        Team team = new Team("Alfa", "desc", alice);

        assertTrue(team.isLeader(alice));
        assertSame(team, alice.getTeam());
        assertFalse(alice.isLibero());
        assertEquals(StatoTeam.ATTIVO, team.getStato());
    }

    @Test
    void unUtentePuoAppartenereAUnSoloTeam() {
        Utente alice = utente("alice");
        new Team("Alfa", "desc", alice);

        assertThrows(HackHubException.class, () -> new Team("Beta", "desc", alice));
    }

    @Test
    void ilTeamCompletoNonAccettaAltriMembri() {
        Team team = new Team("Alfa", "desc", utente("alice"), 2);
        team.aggiungiMembro(utente("bruno"));

        assertEquals(StatoTeam.COMPLETO, team.getStato());
        assertFalse(team.haPostiLiberi());
        assertThrows(HackHubException.class, () -> team.aggiungiMembro(utente("carla")));
    }

    @Test
    void seEsceIlLeaderIlRuoloPassaAlMembroSuccessivo() {
        Utente alice = utente("alice");
        Utente bruno = utente("bruno");
        Team team = new Team("Alfa", "desc", alice);
        team.aggiungiMembro(bruno);

        team.rimuoviMembro(alice);

        assertTrue(team.isLeader(bruno));
        assertTrue(alice.isLibero());
    }

    @Test
    void eliminareIlTeamLiberaTuttiIMembri() {
        Utente alice = utente("alice");
        Utente bruno = utente("bruno");
        Team team = new Team("Alfa", "desc", alice);
        team.aggiungiMembro(bruno);

        team.elimina();

        assertEquals(StatoTeam.ELIMINATO, team.getStato());
        assertTrue(team.isVuoto());
        assertTrue(alice.isLibero() && bruno.isLibero());
        assertNull(team.getLeader());
    }
}
