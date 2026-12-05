package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HackathonTest extends ModelloTestSupport {

    private static final LocalDateTime DOPO_SCADENZA = LocalDateTime.of(2026, 3, 11, 9, 0);

    @Test
    void unNuovoHackathonEInIscrizione() {
        Hackathon h = hackathon();

        assertTrue(h.isInIscrizione());
        assertEquals(StatoHackathon.IN_ISCRIZIONE, h.getStato());
        assertTrue(h.getIscrizioniConfermate().isEmpty());
    }

    @Test
    void unTeamSiIscriveUnaSolaVoltaEPrimaDellaScadenza() {
        Hackathon h = hackathon();
        Team alfa = new Team("Alfa", "desc", utente("alice"));
        Team beta = new Team("Beta", "desc", utente("bruno"));

        Iscrizione iscrizione = h.iscriviTeam(alfa);

        assertTrue(iscrizione.isConfermata());
        assertTrue(alfa.haIscrizioneAttiva());
        assertThrows(HackHubException.class, () -> h.iscriviTeam(alfa));
        vaiA(DOPO_SCADENZA);
        assertFalse(h.verificaScadenzaIscrizioni());
        assertThrows(HackHubException.class, () -> h.iscriviTeam(beta));
    }

    @Test
    void unTeamNonPartecipaADueHackathonContemporaneamente() {
        Team alfa = new Team("Alfa", "desc", utente("alice"));
        hackathon().iscriviTeam(alfa);

        assertThrows(HackHubException.class, () -> hackathon().iscriviTeam(alfa));
    }

    @Test
    void unTeamTroppoNumerosoNonSiIscrive() {
        Hackathon h = hackathon();
        Team team = new Team("Alfa", "desc", utente("alice"));
        for (String nome : new String[]{"bruno", "carla", "dario"}) {
            team.aggiungiMembro(utente(nome));
        }

        assertFalse(h.verificaDimensioneTeam(team));
        assertThrows(HackHubException.class, () -> h.iscriviTeam(team));
    }
}
