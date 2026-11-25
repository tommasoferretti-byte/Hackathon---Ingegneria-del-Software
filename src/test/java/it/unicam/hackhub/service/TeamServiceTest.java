package it.unicam.hackhub.service;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamServiceTest extends ServiceTestSupport {

    private Utente alice;
    private Utente bruno;

    @BeforeEach
    void preparaUtenti() {
        alice = registra("alice");
        bruno = registra("bruno");
    }

    @Test
    void creaTeamRifiutaNomiDuplicati() {
        teamService.creaTeam(alice, "Alfa", "desc");

        assertThrows(HackHubException.class, () -> teamService.creaTeam(bruno, "alfa", "desc"));
    }

    @Test
    void loStaffNonCreaTeam() {
        assertThrows(AccessoNegatoException.class, () -> teamService.creaTeam(mentore, "Alfa", "desc"));
    }

    @Test
    void accettareUnInvitoRifiutaGliAltriInvitiInAttesa() {
        Team alfa = teamService.creaTeam(alice, "Alfa", "desc");
        Utente carla = registra("carla");
        teamService.creaTeam(carla, "Beta", "desc");
        Invito daAlfa = teamService.invitaUtente(alice, "bruno");
        Invito daBeta = teamService.invitaUtente(carla, "bruno@test.it");

        teamService.accettaInvito(bruno, daAlfa);

        assertSame(alfa, bruno.getTeam());
        assertFalse(daBeta.isInAttesa());
        assertTrue(teamService.getInvitiRicevuti(bruno).isEmpty());
        assertFalse(alice.getNotifiche().isEmpty());
    }

    @Test
    void nonSiInvitaUnUtenteGiaInUnTeamODueVolte() {
        teamService.creaTeam(alice, "Alfa", "desc");
        teamService.invitaUtente(alice, "bruno");

        assertThrows(HackHubException.class, () -> teamService.invitaUtente(alice, "bruno"));
        assertThrows(HackHubException.class, () -> teamService.invitaUtente(alice, "inesistente"));
        Utente carla = registra("carla");
        teamService.creaTeam(carla, "Beta", "desc");
        assertThrows(HackHubException.class, () -> teamService.invitaUtente(alice, "carla"));
    }

    @Test
    void soloIlDestinatarioRispondeAllInvito() {
        teamService.creaTeam(alice, "Alfa", "desc");
        Invito invito = teamService.invitaUtente(alice, "bruno");

        assertThrows(HackHubException.class, () -> teamService.accettaInvito(alice, invito));
        teamService.rifiutaInvito(bruno, invito);
        assertTrue(bruno.isLibero());
    }

    @Test
    void ilLeaderCedeIlRuoloPrimaDiLasciareIlTeam() {
        Team alfa = teamService.creaTeam(alice, "Alfa", "desc");
        teamService.accettaInvito(bruno, teamService.invitaUtente(alice, "bruno"));

        assertThrows(HackHubException.class, () -> teamService.lasciaTeam(alice));
        teamService.cediRuoloLeader(alice, bruno);
        teamService.lasciaTeam(alice);

        assertTrue(alice.isLibero());
        assertTrue(alfa.isLeader(bruno));
    }

    @Test
    void lUltimoMembroCheLasciaEliminaIlTeam() {
        teamService.creaTeam(alice, "Alfa", "desc");

        teamService.lasciaTeam(alice);

        assertTrue(teamService.getTeam().isEmpty());
    }

    @Test
    void nonSiLasciaIlTeamDuranteLHackathon() {
        teamService.creaTeam(alice, "Alfa", "desc");
        teamService.accettaInvito(bruno, teamService.invitaUtente(alice, "bruno"));
        Hackathon hackathon = creaHackathon();
        teamService.iscriviTeam(alice, hackathon);
        vaiA(DOPO_SCADENZA_ISCRIZIONI);
        hackathonService.avanzaStato(organizzatore, hackathon);

        assertThrows(HackHubException.class, () -> teamService.lasciaTeam(bruno));
    }

    @Test
    void soloIlTeamLeaderIscriveIlTeam() {
        teamService.creaTeam(alice, "Alfa", "desc");
        teamService.accettaInvito(bruno, teamService.invitaUtente(alice, "bruno"));
        Hackathon hackathon = creaHackathon();

        assertThrows(AccessoNegatoException.class, () -> teamService.iscriviTeam(bruno, hackathon));
        teamService.iscriviTeam(alice, hackathon);
        assertEquals(1, hackathon.getIscrizioniConfermate().size());
    }
}
