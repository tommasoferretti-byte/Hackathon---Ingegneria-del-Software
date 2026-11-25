package it.unicam.hackhub.service;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Utente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SottomissioneServiceTest extends ServiceTestSupport {

    private SottomissioneService sottomissioni;
    private Hackathon hackathon;
    private Utente alice;
    private Utente bruno;

    @BeforeEach
    void preparaHackathonInCorso() {
        sottomissioni = new SottomissioneService();
        hackathon = creaHackathon();
        alice = registra("alice");
        bruno = registra("bruno");
        teamService.creaTeam(alice, "Alfa", "desc");
        teamService.accettaInvito(bruno, teamService.invitaUtente(alice, "bruno"));
        teamService.iscriviTeam(alice, hackathon);
        vaiA(DOPO_SCADENZA_ISCRIZIONI);
        hackathonService.avanzaStato(organizzatore, hackathon);
    }

    @Test
    void unMembroInviaEModificaLaSottomissioneDelTeam() {
        Sottomissione s = sottomissioni.inviaSottomissione(bruno, "EcoTrack", "Monitoraggio", "https://github.com/alfa");
        sottomissioni.modificaSottomissione(alice, "EcoTrack 2", "Monitoraggio con IA", "https://github.com/alfa/v2");

        assertEquals("EcoTrack 2", s.getTitolo());
        assertThrows(HackHubException.class,
                () -> sottomissioni.inviaSottomissione(alice, "Altra", "x", "https://github.com/alfa"));
    }

    @Test
    void datiNonValidiVengonoRifiutati() {
        assertThrows(HackHubException.class, () -> sottomissioni.inviaSottomissione(alice, "", "d", "https://x.it"));
        assertThrows(HackHubException.class, () -> sottomissioni.inviaSottomissione(alice, "t", "d", "github.com/x"));
    }

    @Test
    void dopoLaScadenzaNonSiModifica() {
        sottomissioni.inviaSottomissione(alice, "EcoTrack", "Monitoraggio", "https://github.com/alfa");
        vaiA(DOPO_FINE);

        assertThrows(HackHubException.class,
                () -> sottomissioni.modificaSottomissione(alice, "t", "d", "https://github.com/alfa"));
    }

    @Test
    void soloLoStaffDellHackathonVedeLeSottomissioni() {
        Sottomissione s = sottomissioni.inviaSottomissione(alice, "EcoTrack", "Monitoraggio", "https://github.com/alfa");
        Utente estraneo = registra("estraneo");

        assertEquals(List.of(s), sottomissioni.getSottomissioni(mentore, hackathon));
        assertThrows(AccessoNegatoException.class, () -> sottomissioni.getSottomissioni(estraneo, hackathon));
        assertSame(s, sottomissioni.visualizza(bruno, s));
        assertThrows(AccessoNegatoException.class, () -> sottomissioni.visualizza(estraneo, s));
    }
}
