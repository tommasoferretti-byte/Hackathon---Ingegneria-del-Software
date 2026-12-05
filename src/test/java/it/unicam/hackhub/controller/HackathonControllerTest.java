package it.unicam.hackhub.controller;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.DatiHackathon;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Pagamento;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.StatoIscrizione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HackathonControllerTest extends ControllerTestSupport {

    @Test
    void creaHackathonInIscrizioneConLoStaff() {
        Hackathon hackathon = creaHackathon();

        assertTrue(hackathon.isInIscrizione());
        assertTrue(hackathon.isGiudice(giudice));
        assertTrue(hackathon.isMentore(mentore));
        assertEquals(List.of(hackathon), hackathonController.getElenco());
        assertSame(hackathon, hackathonController.getDettagli(hackathon.getIdHackathon()));
        assertThrows(HackHubException.class, () -> hackathonController.getDettagli(UUID.randomUUID()));
    }

    @Test
    void creazioneRifiutaUtentiNonAutorizzatiDateIncoerentiEStaffErrato() {
        Utente alice = registra("alice");
        DatiHackathon dateInvertite = new DatiHackathon("H", "R", LocalDateTime.of(2026, 3, 20, 0, 0),
                LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14), "Camerino", 100, 3);
        UUID idGiudice = giudice.getIdUtente();
        List<UUID> idMentori = List.of(mentore.getIdUtente());

        assertThrows(AccessoNegatoException.class,
                () -> hackathonController.creaHackathon(alice, datiHackathon(), idGiudice, idMentori));
        assertThrows(HackHubException.class,
                () -> hackathonController.creaHackathon(organizzatore, dateInvertite, idGiudice, idMentori));
        assertThrows(HackHubException.class,
                () -> hackathonController.creaHackathon(organizzatore, datiHackathon(), idGiudice, List.of()));
        assertThrows(HackHubException.class,
                () -> hackathonController.creaHackathon(organizzatore, datiHackathon(), mentore.getIdUtente(), idMentori));
    }

    @Test
    void aggiungeMentoreSoloLOrganizzatoreDellHackathon() {
        Hackathon hackathon = creaHackathon();
        Utente nuovo = registra("nuovo", RuoloUtente.MENTORE);
        Utente altroOrg = registra("altroOrg", RuoloUtente.ORGANIZZATORE);

        assertThrows(AccessoNegatoException.class,
                () -> hackathonController.aggiungiMentore(altroOrg, hackathon.getIdHackathon(), nuovo.getIdUtente()));
        assertThrows(HackHubException.class,
                () -> hackathonController.aggiungiMentore(organizzatore, hackathon.getIdHackathon(), giudice.getIdUtente()));
        hackathonController.aggiungiMentore(organizzatore, hackathon.getIdHackathon(), nuovo.getIdUtente());

        assertTrue(hackathon.isMentore(nuovo));
    }

    @Test
    void proclamazioneDelVincitoreConErogazioneDelPremio() {
        Utente alice = registra("alice");
        Team alfa = teamController.creaTeam(alice, "Alfa", "desc");
        Hackathon hackathon = hackathonInCorso(alfa);
        UUID id = hackathon.getIdHackathon();
        Sottomissione sub = sottomissioneController.inviaSottomissione(alice, "T", "D", "https://github.com/alfa");

        assertThrows(HackHubException.class, () -> hackathonController.proclamaVincitore(organizzatore, id, alfa.getIdTeam()));
        vaiA(DOPO_FINE);
        hackathonController.avanzaStato(organizzatore, id);
        assertThrows(HackHubException.class, () -> hackathonController.proclamaVincitore(organizzatore, id, alfa.getIdTeam()));
        sottomissioneController.valutaSottomissione(giudice, sub.getIdSottomissione(), "Ottimo", 9);
        assertThrows(AccessoNegatoException.class, () -> hackathonController.proclamaVincitore(alice, id, alfa.getIdTeam()));

        Pagamento pagamento = hackathonController.proclamaVincitore(organizzatore, id, alfa.getIdTeam());

        assertTrue(pagamento.isEseguito());
        assertEquals(1000, pagamento.getImporto());
        assertEquals(17, pagamento.getIuv().length());
        assertSame(alfa, hackathon.getVincitore());
        assertTrue(hackathon.isConcluso());
    }

    @Test
    void eliminaSoloUnHackathonNonIniziatoAnnullandoLeIscrizioni() {
        Utente alice = registra("alice");
        Team alfa = teamController.creaTeam(alice, "Alfa", "desc");
        Hackathon hackathon = creaHackathon();
        teamController.iscriviTeam(alice, hackathon.getIdHackathon());
        Utente altroOrg = registra("altroOrg", RuoloUtente.ORGANIZZATORE);

        assertThrows(AccessoNegatoException.class,
                () -> hackathonController.eliminaHackathon(altroOrg, hackathon.getIdHackathon()));
        hackathonController.eliminaHackathon(organizzatore, hackathon.getIdHackathon());

        assertTrue(hackathonController.getElenco().isEmpty());
        assertEquals(StatoIscrizione.ANNULLATA, alfa.getIscrizioni().get(0).getStato());

        Hackathon iniziato = hackathonInCorso(alfa);
        assertThrows(HackHubException.class,
                () -> hackathonController.eliminaHackathon(organizzatore, iniziato.getIdHackathon()));
    }
}
