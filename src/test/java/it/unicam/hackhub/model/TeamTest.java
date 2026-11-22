package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamTest extends ModelloTestSupport {

    @Test
    void ilFondatoreDiventaMembroETeamLeader() {
        Utente alice = utente("alice");
        Team team = new Team("Alfa", "desc", alice, 3);

        assertTrue(team.isLeader(alice));
        assertSame(team, alice.getTeam());
        assertEquals(1, team.contaMembri());
    }

    @Test
    void unUtentePuoAppartenereAUnSoloTeam() {
        Utente alice = utente("alice");
        new Team("Alfa", "desc", alice, 3);

        assertThrows(HackHubException.class, () -> new Team("Beta", "desc", alice, 3));
    }

    @Test
    void ilTeamCompletoNonAccettaAltriMembri() {
        Team team = new Team("Alfa", "desc", utente("alice"), 2);
        team.aggiungiMembro(utente("bruno"));

        assertEquals(StatoTeam.COMPLETO, team.getStato());
        assertThrows(HackHubException.class, () -> team.aggiungiMembro(utente("carla")));
    }

    @Test
    void lUltimoMembroCheEsceEliminaIlTeam() {
        Utente alice = utente("alice");
        Team team = new Team("Alfa", "desc", alice, 3);

        team.rimuoviMembro(alice);

        assertTrue(alice.isLibero());
        assertEquals(StatoTeam.ELIMINATO, team.getStato());
    }

    @Test
    void laLeadershipSiCedeSoloAUnMembro() {
        Utente alice = utente("alice");
        Utente bruno = utente("bruno");
        Team team = new Team("Alfa", "desc", alice, 3);

        assertThrows(HackHubException.class, () -> team.cediLeadership(bruno));
        team.aggiungiMembro(bruno);
        team.cediLeadership(bruno);
        assertTrue(team.isLeader(bruno));
        assertFalse(team.isLeader(alice));
    }
}
