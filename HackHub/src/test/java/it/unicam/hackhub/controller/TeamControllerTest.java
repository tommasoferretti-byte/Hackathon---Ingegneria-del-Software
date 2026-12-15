package it.unicam.hackhub.controller;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.StatoTeam;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamControllerTest extends ControllerTestSupport {

    private Utente alice;
    private Utente bruno;

    @BeforeEach
    void preparaUtenti() {
        alice = registra("alice");
        bruno = registra("bruno");
    }

    @Test
    void creaTeamRifiutaNomiDuplicatiUtentiGiaInUnTeamEStaff() {
        Team team = teamController.creaTeam(alice, "Alfa", "desc");

        assertTrue(team.isLeader(alice));
        assertThrows(HackHubException.class, () -> teamController.creaTeam(bruno, "ALFA", "desc"));
        assertThrows(HackHubException.class, () -> teamController.creaTeam(alice, "Beta", "desc"));
        assertThrows(AccessoNegatoException.class, () -> teamController.creaTeam(mentore, "Omega", "desc"));
    }

    @Test
    void accettareUnInvitoRifiutaGliAltriInvitiInAttesa() {
        Utente carla = registra("carla");
        teamController.creaTeam(alice, "Alfa", "desc");
        teamController.creaTeam(carla, "Beta", "desc");
        Invito daAlfa = teamController.invitaUtente(alice, "bruno@test.it");
        Invito daBeta = teamController.invitaUtente(carla, "bruno@test.it");

        assertEquals(2, teamController.getInvitiRicevuti(bruno).size());
        Team team = teamController.accettaInvito(bruno, daAlfa.getIdInvito());

        assertSame(team, bruno.getTeam());
        assertEquals("RIFIUTATO", daBeta.getStato().getNome());
        assertTrue(teamController.getInvitiRicevuti(bruno).isEmpty());
    }

    @Test
    void invitiNonValidi() {
        teamController.creaTeam(alice, "Alfa", "desc");
        Invito invito = teamController.invitaUtente(alice, "bruno@test.it");

        assertThrows(HackHubException.class, () -> teamController.invitaUtente(alice, "nessuno@test.it"));
        assertThrows(HackHubException.class, () -> teamController.invitaUtente(alice, "bruno@test.it"));
        assertThrows(HackHubException.class, () -> teamController.invitaUtente(alice, "mentore@test.it"));
        assertThrows(HackHubException.class, () -> teamController.invitaUtente(bruno, "alice@test.it"));
        assertThrows(HackHubException.class, () -> teamController.accettaInvito(registra("carla"), invito.getIdInvito()));
        assertThrows(HackHubException.class, () -> teamController.accettaInvito(bruno, UUID.randomUUID()));
        teamController.rifiutaInvito(bruno, invito.getIdInvito());
        assertThrows(HackHubException.class, () -> teamController.accettaInvito(bruno, invito.getIdInvito()));
    }

    @Test
    void lasciandoIlTeamVuotoQuestoVieneChiuso() {
        Team team = creaTeam("Alfa", alice, bruno);

        teamController.lasciaTeam(alice);
        assertTrue(team.isLeader(bruno));
        teamController.lasciaTeam(bruno);

        assertEquals(StatoTeam.CHIUSO, team.getStato());
        assertTrue(alice.isLibero() && bruno.isLibero());
        teamController.creaTeam(alice, "Alfa", "nome di nuovo disponibile");
    }

    @Test
    void soloIlLeaderIscriveIlTeamENonSiLasciaDuranteLHackathon() {
        creaTeam("Alfa", alice, bruno);
        Hackathon hackathon = creaHackathon();

        assertThrows(AccessoNegatoException.class, () -> teamController.iscriviTeam(bruno, hackathon.getIdHackathon()));
        teamController.iscriviTeam(alice, hackathon.getIdHackathon());

        assertTrue(hackathon.isIscritto(alice.getTeam()));
        assertThrows(HackHubException.class, () -> teamController.iscriviTeam(alice, hackathon.getIdHackathon()));
        assertThrows(HackHubException.class, () -> teamController.lasciaTeam(bruno));
        assertThrows(HackHubException.class, () -> teamController.iscriviTeam(alice, UUID.randomUUID()));
    }

    @Test
    void ilTeamNonSiIscriveDopoLaScadenza() {
        teamController.creaTeam(alice, "Alfa", "desc");
        Hackathon hackathon = creaHackathon();
        vaiA(DOPO_SCADENZA_ISCRIZIONI);

        assertThrows(HackHubException.class, () -> teamController.iscriviTeam(alice, hackathon.getIdHackathon()));
    }

    @Test
    void soloIlLeaderEliminaIlTeamSeNonEIscrittoAUnHackathonInCorso() {
        Team team = creaTeam("Alfa", alice, bruno);
        Utente carla = registra("carla");
        Invito inAttesa = teamController.invitaUtente(alice, "carla@test.it");

        assertThrows(AccessoNegatoException.class, () -> teamController.eliminaTeam(bruno));
        teamController.eliminaTeam(alice);

        assertEquals(StatoTeam.ELIMINATO, team.getStato());
        assertTrue(alice.isLibero() && bruno.isLibero());
        assertFalse(teamController.getTeam().contains(team));
        assertFalse(inAttesa.isInAttesa());
        assertTrue(carla.isLibero());

        Team beta = teamController.creaTeam(alice, "Beta", "desc");
        teamController.iscriviTeam(alice, creaHackathon().getIdHackathon());
        assertThrows(HackHubException.class, () -> teamController.eliminaTeam(alice));
        assertEquals(StatoTeam.ATTIVO, beta.getStato());
    }
}
