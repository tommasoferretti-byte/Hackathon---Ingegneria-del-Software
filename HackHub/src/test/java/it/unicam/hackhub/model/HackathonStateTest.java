package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HackathonStateTest extends ModelloTestSupport {

    private static final LocalDateTime DOPO_SCADENZA = LocalDateTime.of(2026, 3, 11, 9, 0);
    private static final LocalDateTime DOPO_FINE = LocalDateTime.of(2026, 3, 15, 9, 0);

    @Test
    void unNuovoHackathonEInIscrizioneENonAccettaSottomissioni() {
        Hackathon h = hackathon();

        assertTrue(h.isInIscrizione());
        assertEquals("IN_ISCRIZIONE", h.getStato().getNome());
        assertFalse(h.isSottomissioneAperta());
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
        assertThrows(HackHubException.class, () -> h.iscriviTeam(beta));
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

    @Test
    void nonSiIniziaSenzaTeamIscrittiNePrimaDellaScadenza() {
        Hackathon vuoto = hackathon();
        Hackathon h = hackathon();
        h.iscriviTeam(new Team("Alfa", "desc", utente("alice")));

        assertThrows(HackHubException.class, h::avanzaStato);
        vaiA(DOPO_SCADENZA);
        assertThrows(HackHubException.class, vuoto::avanzaStato);
        h.avanzaStato();
        assertTrue(h.isInCorso());
    }

    @Test
    void cicloDiVitaCompleto() {
        Hackathon h = hackathon();
        Team alfa = new Team("Alfa", "desc", utente("alice"));
        h.iscriviTeam(alfa);
        vaiA(DOPO_SCADENZA);
        h.avanzaStato();

        assertTrue(h.isSottomissioneAperta());
        assertThrows(HackHubException.class, h::avanzaStato); // data di fine non trascorsa
        vaiA(DOPO_FINE);
        assertFalse(h.isSottomissioneAperta());
        h.avanzaStato();
        assertTrue(h.isInValutazione());
        assertThrows(HackHubException.class, h::avanzaStato); // serve il vincitore
        h.setVincitore(alfa);
        h.avanzaStato();
        assertTrue(h.isConcluso());
        assertFalse(alfa.haIscrizioneAttiva());
        assertThrows(HackHubException.class, h::avanzaStato);
    }

    @Test
    void soloUnHackathonNonIniziatoSiPuoEliminareEAnnullaLeIscrizioni() {
        Hackathon h = hackathon();
        Iscrizione iscrizione = h.iscriviTeam(new Team("Alfa", "desc", utente("alice")));

        assertTrue(h.isEliminabile());
        h.elimina();
        assertEquals(StatoIscrizione.ANNULLATA, iscrizione.getStato());
        assertFalse(iscrizione.getTeam().haIscrizioneAttiva());
    }
}
