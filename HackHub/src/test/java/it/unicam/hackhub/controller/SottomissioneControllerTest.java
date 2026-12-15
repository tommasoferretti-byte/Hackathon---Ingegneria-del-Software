package it.unicam.hackhub.controller;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.model.Valutazione;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SottomissioneControllerTest extends ControllerTestSupport {

    private Utente alice;
    private Utente bruno;
    private Team alfa;

    @BeforeEach
    void preparaTeam() {
        alice = registra("alice");
        bruno = registra("bruno");
        alfa = creaTeam("Alfa", alice, bruno);
    }

    @Test
    void siInviaUnaSolaSottomissioneEdSoloConLHackathonInCorso() {
        Hackathon hackathon = creaHackathon();
        teamController.iscriviTeam(alice, hackathon.getIdHackathon());

        assertThrows(HackHubException.class,
                () -> sottomissioneController.inviaSottomissione(bruno, "T", "D", "https://github.com/alfa"));
        vaiA(DOPO_SCADENZA_ISCRIZIONI);
        hackathonController.avanzaStato(organizzatore, hackathon.getIdHackathon());
        Sottomissione sub = sottomissioneController.inviaSottomissione(bruno, "T", "D", "https://github.com/alfa");

        assertSame(alfa, sub.getTeam());
        assertThrows(HackHubException.class,
                () -> sottomissioneController.inviaSottomissione(alice, "T2", "D2", "https://github.com/alfa2"));
    }

    @Test
    void laSottomissioneSiModificaFinoAllaDataDiFine() {
        hackathonInCorso(alfa);

        assertThrows(HackHubException.class,
                () -> sottomissioneController.modificaSottomissione(alice, "T", "D", "https://github.com/alfa"));
        sottomissioneController.inviaSottomissione(bruno, "T", "D", "https://github.com/alfa");
        Sottomissione modificata = sottomissioneController.modificaSottomissione(alice, "T2", "D2", "https://github.com/alfa");
        assertEquals("T2", modificata.getTitolo());
        assertThrows(HackHubException.class,
                () -> sottomissioneController.modificaSottomissione(alice, "T3", "D3", "link-non-valido"));
        vaiA(DOPO_FINE);
        assertThrows(HackHubException.class,
                () -> sottomissioneController.modificaSottomissione(alice, "T4", "D4", "https://github.com/alfa"));
    }

    @Test
    void soloLoStaffVedeLeSottomissioniDellHackathon() {
        Hackathon hackathon = hackathonInCorso(alfa);
        Sottomissione sub = sottomissioneController.inviaSottomissione(bruno, "T", "D", "https://github.com/alfa");

        assertEquals(List.of(sub), sottomissioneController.getSottomissioni(mentore, hackathon.getIdHackathon()));
        assertEquals(List.of(sub), sottomissioneController.getSottomissioni(giudice, hackathon.getIdHackathon()));
        assertThrows(AccessoNegatoException.class,
                () -> sottomissioneController.getSottomissioni(alice, hackathon.getIdHackathon()));
        assertSame(sub, sottomissioneController.visualizza(alice, sub.getIdSottomissione()));
        assertThrows(AccessoNegatoException.class,
                () -> sottomissioneController.visualizza(registra("carla"), sub.getIdSottomissione()));
    }

    @Test
    void ilGiudiceValutaSoloDuranteLaValutazioneConPunteggioDa0A10() {
        Hackathon hackathon = hackathonInCorso(alfa);
        UUID id = sottomissioneController.inviaSottomissione(bruno, "T", "D", "https://github.com/alfa").getIdSottomissione();

        assertThrows(AccessoNegatoException.class, () -> sottomissioneController.valutaSottomissione(giudice, id, "ok", 8));
        vaiA(DOPO_FINE);
        hackathonController.avanzaStato(organizzatore, hackathon.getIdHackathon());
        assertThrows(AccessoNegatoException.class, () -> sottomissioneController.valutaSottomissione(mentore, id, "ok", 8));
        assertThrows(HackHubException.class, () -> sottomissioneController.valutaSottomissione(giudice, id, "ok", 11));
        Valutazione valutazione = sottomissioneController.valutaSottomissione(giudice, id, "Ben fatto", 8);

        assertEquals(8, valutazione.getPunteggio());
        assertTrue(sottomissioni.trovaPerId(id).orElseThrow().isValutata());
    }
}
