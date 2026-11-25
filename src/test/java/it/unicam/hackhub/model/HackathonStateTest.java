package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifica il ciclo di vita dell'hackathon gestito con il pattern State.
 */
class HackathonStateTest extends ModelloTestSupport {

    private static final LocalDateTime DOPO_SCADENZA = LocalDateTime.of(2026, 3, 12, 9, 0);
    private static final LocalDateTime DOPO_FINE = LocalDateTime.of(2026, 3, 15, 9, 0);

    @Test
    void unNuovoHackathonEInIscrizione() {
        assertEquals("IN_ISCRIZIONE", hackathon().getStato().getNome());
    }

    @Test
    void inIscrizioneSiIscriveUnTeamMaNonSiInvianoSottomissioni() {
        Hackathon h = hackathon();
        Iscrizione iscrizione = h.iscriviTeam(new Team("Alfa", "d", utente("alice"), 5));

        assertEquals(StatoIscrizione.CONFERMATA, iscrizione.getStato());
        assertThrows(HackHubException.class, () -> h.inviaSottomissione(iscrizione, "t", "d", "https://x.it"));
    }

    @Test
    void ilTeamTroppoNumerosoNonSiIscrive() {
        Hackathon h = hackathon();
        Team team = new Team("Alfa", "d", utente("alice"), 5);
        team.aggiungiMembro(utente("b"));
        team.aggiungiMembro(utente("c"));
        team.aggiungiMembro(utente("d"));

        assertThrows(HackHubException.class, () -> h.iscriviTeam(team));
    }

    @Test
    void unTeamNonPartecipaADueHackathonContemporaneamente() {
        Team team = new Team("Alfa", "d", utente("alice"), 5);
        hackathon().iscriviTeam(team);

        assertThrows(HackHubException.class, () -> hackathon().iscriviTeam(team));
    }

    @Test
    void nonSiAvanzaSenzaTeamIscritti() {
        Hackathon h = hackathon();
        vaiA(DOPO_SCADENZA);

        assertThrows(HackHubException.class, h::avanzaStato);
    }

    @Test
    void cicloDiVitaCompleto() {
        Hackathon h = hackathon();
        Iscrizione iscrizione = h.iscriviTeam(new Team("Alfa", "d", utente("alice"), 5));

        assertThrows(HackHubException.class, h::avanzaStato); // iscrizioni ancora aperte
        vaiA(DOPO_SCADENZA);
        assertThrows(HackHubException.class, () -> h.iscriviTeam(new Team("Beta", "d", utente("bob"), 5)));
        h.avanzaStato();
        assertTrue(h.isInCorso());

        h.inviaSottomissione(iscrizione, "Titolo", "Descrizione", "https://github.com/a");
        assertNotNull(iscrizione.getSottomissione());
        assertThrows(HackHubException.class, h::avanzaStato); // data di fine non trascorsa

        vaiA(DOPO_FINE);
        assertThrows(HackHubException.class, () -> h.inviaSottomissione(iscrizione, "t", "d", "https://x.it"));
        h.avanzaStato();
        assertTrue(h.isInValutazione());

        h.avanzaStato();
        assertTrue(h.isConcluso());

        assertThrows(HackHubException.class, h::avanzaStato);
        assertThrows(HackHubException.class, () -> h.aggiungiMentore(utente("altro", RuoloUtente.MENTORE)));
    }
}
